-- Subscriptions, payments and invitations.
-- The API reads them through the views and changes them only through the procedures.
--
-- Every procedure gets the account id from the API (taken from the login token).
-- Invitation links: the API makes a random token and puts it in the link, the database stores its SHA-256 hash.
--
-- The invitation discount:
--   1. The inviter sends an invitation (send_invitation). It stays PENDING.
--   2. The new user opens the link (accept_invitation). The invitation now has an invitee, but is still PENDING.
--   3. The invitee takes out a paid subscription (start_subscription).
--   4. activate_invitation_discount turns the discount on for both accounts in one transaction:
--      the invitation becomes ACCEPTED, gets its discount period and the open payments of both accounts get the discount.
--   5. Every payment in the discount period gets the discount (add_payment).
-- An account gets this discount only once, as inviter or as invitee.

-- The three subscription types with their price and highest quality.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW subscription_type_overview AS
SELECT
    subscription_type.subscription_type_id,
    subscription_type.name,
    subscription_type.monthly_price,
    quality.name AS max_quality,
    quality.quality_rank AS max_quality_rank
FROM subscription_types AS subscription_type
JOIN qualities AS quality
    ON subscription_type.max_quality_id = quality.quality_id;

-- Every subscription an account has had.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_subscriptions AS
SELECT
    subscription.subscription_id,
    subscription.account_id,
    subscription_type.name AS subscription_type,
    subscription_type.monthly_price,
    subscription.start_date,
    subscription.end_date
FROM subscriptions AS subscription
JOIN subscription_types AS subscription_type
    ON subscription.subscription_type_id = subscription_type.subscription_type_id;

-- What an account may watch right now: the end of its 7-day trial and the highest quality of its running subscription.
-- subscription_type and max_quality_rank are NULL when the account has no running subscription.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_plan AS
SELECT
    account.account_id,
    DATE(account.created_at) + INTERVAL 7 DAY AS trial_ends_on,
    subscription.subscription_id,
    subscription_type.name AS subscription_type,
    quality.quality_rank AS max_quality_rank
FROM accounts AS account
LEFT JOIN subscriptions AS subscription
    ON subscription.account_id = account.account_id
    AND subscription.end_date IS NULL
LEFT JOIN subscription_types AS subscription_type
    ON subscription.subscription_type_id = subscription_type.subscription_type_id
LEFT JOIN qualities AS quality
    ON subscription_type.max_quality_id = quality.quality_id;

-- Payments of an account.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_payments AS
SELECT
    payment.payment_id,
    payment.subscription_id,
    subscription.account_id,
    payment.payment_date,
    payment.amount,
    payment.discount_amount,
    payment.status
FROM payments AS payment
JOIN subscriptions AS subscription
    ON payment.subscription_id = subscription.subscription_id;

-- Invitations an account sent or accepted, without the token hash.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_invitations AS
SELECT
    invitation_id,
    status,
    discount_percentage,
    discount_starts_on,
    discount_ends_on,
    created_at,
    inviter_account_id,
    invitee_account_id
FROM invitations;

DELIMITER //

-- Takes out a subscription and records its first payment in one transaction.
-- During the 7-day trial the first payment is due on the last day of the trial, after it on the day itself.
-- Results: OK, ACCOUNT_NOT_FOUND, UNKNOWN_SUBSCRIPTION_TYPE, ALREADY_SUBSCRIBED
CREATE PROCEDURE start_subscription(
    IN p_account_id INT,
    IN p_subscription_type_id INT
)
BEGIN
    DECLARE v_account_count INT;
    DECLARE v_type_count INT;
    DECLARE v_running_count INT;
    DECLARE v_trial_ends_on DATE;
    DECLARE v_first_payment_date DATE;
    DECLARE v_monthly_price DECIMAL(5, 2);
    DECLARE v_subscription_id INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
    START TRANSACTION;

    SELECT COUNT(*) INTO v_account_count
    FROM accounts
    WHERE account_id = p_account_id AND is_active = TRUE
    FOR UPDATE;

    SELECT COUNT(*) INTO v_type_count
    FROM subscription_types
    WHERE subscription_type_id = p_subscription_type_id;

    SELECT COUNT(*) INTO v_running_count
    FROM subscriptions
    WHERE account_id = p_account_id AND end_date IS NULL;

    IF v_account_count = 0 THEN
        COMMIT;
        SELECT 'ACCOUNT_NOT_FOUND' AS result, NULL AS subscription_id;
    ELSEIF v_type_count = 0 THEN
        COMMIT;
        SELECT 'UNKNOWN_SUBSCRIPTION_TYPE' AS result, NULL AS subscription_id;
    ELSEIF v_running_count > 0 THEN
        COMMIT;
        SELECT 'ALREADY_SUBSCRIBED' AS result, NULL AS subscription_id;
    ELSE
        SELECT DATE(created_at) + INTERVAL 7 DAY INTO v_trial_ends_on
        FROM accounts
        WHERE account_id = p_account_id;

        SELECT monthly_price INTO v_monthly_price
        FROM subscription_types
        WHERE subscription_type_id = p_subscription_type_id;

        SET v_first_payment_date = CURDATE();

        IF v_trial_ends_on > CURDATE() THEN
            SET v_first_payment_date = v_trial_ends_on;
        END IF;

        INSERT INTO subscriptions (start_date, account_id, subscription_type_id)
        VALUES (CURDATE(), p_account_id, p_subscription_type_id);

        SET v_subscription_id = LAST_INSERT_ID();

        INSERT INTO payments (payment_date, amount, discount_amount, status, subscription_id)
        VALUES (v_first_payment_date, v_monthly_price, 0.00, 'OPEN', v_subscription_id);

        COMMIT;

        SELECT 'OK' AS result, v_subscription_id AS subscription_id;
    END IF;
END //

-- Turns on the invitation discount for the inviter and the invitee in one transaction.
-- The API calls it right after start_subscription with the account that just subscribed.
-- Results: OK, NO_PENDING_INVITATION, NOT_SUBSCRIBED, ALREADY_DISCOUNTED
CREATE PROCEDURE activate_invitation_discount(
    IN p_invitee_account_id INT
)
BEGIN
    DECLARE v_invitation_id INT;
    DECLARE v_inviter_account_id INT;
    DECLARE v_discount_percentage INT;
    DECLARE v_locked_account_id INT;
    DECLARE v_running_count INT;
    DECLARE v_discount_count INT;
    DECLARE v_result VARCHAR(25);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- Only applies to the next transaction, so it does not change the rest of the session.
    SET TRANSACTION ISOLATION LEVEL READ COMMITTED;

    START TRANSACTION;

    SELECT invitation_id, inviter_account_id, discount_percentage
    INTO v_invitation_id, v_inviter_account_id, v_discount_percentage
    FROM invitations
    WHERE invitee_account_id = p_invitee_account_id AND status = 'PENDING'
    FOR UPDATE;

    IF v_invitation_id IS NULL THEN
        SET v_result = 'NO_PENDING_INVITATION';
    ELSE
        -- Lock both accounts, lowest account id first.
        SELECT account_id INTO v_locked_account_id
        FROM accounts
        WHERE account_id = LEAST(v_inviter_account_id, p_invitee_account_id)
        FOR UPDATE;

        SELECT account_id INTO v_locked_account_id
        FROM accounts
        WHERE account_id = GREATEST(v_inviter_account_id, p_invitee_account_id)
        FOR UPDATE;

        SELECT COUNT(*) INTO v_running_count
        FROM subscriptions
        WHERE account_id = p_invitee_account_id AND end_date IS NULL;

        -- An account gets the discount only once, as inviter or as invitee.
        SELECT COUNT(*) INTO v_discount_count
        FROM invitations
        WHERE status = 'ACCEPTED'
            AND (
                inviter_account_id IN (v_inviter_account_id, p_invitee_account_id)
                OR invitee_account_id IN (v_inviter_account_id, p_invitee_account_id)
            );

        IF v_running_count = 0 THEN
            SET v_result = 'NOT_SUBSCRIBED';
        ELSEIF v_discount_count > 0 THEN
            -- One of the two already had the discount, so this invitation can never give one.
            UPDATE invitations
            SET status = 'EXPIRED'
            WHERE invitation_id = v_invitation_id;

            SET v_result = 'ALREADY_DISCOUNTED';
        ELSE
            -- The discount runs for three months, for both accounts.
            UPDATE invitations
            SET status = 'ACCEPTED',
                discount_starts_on = CURDATE(),
                discount_ends_on = CURDATE() + INTERVAL 3 MONTH
            WHERE invitation_id = v_invitation_id;

            -- Open payments of both accounts from today on get the discount right away.
            UPDATE payments
            JOIN subscriptions
                ON payments.subscription_id = subscriptions.subscription_id
            JOIN subscription_types
                ON subscriptions.subscription_type_id = subscription_types.subscription_type_id
            SET payments.discount_amount = ROUND(subscription_types.monthly_price * v_discount_percentage / 100, 2),
                payments.amount = subscription_types.monthly_price - ROUND(subscription_types.monthly_price * v_discount_percentage / 100, 2)
            WHERE subscriptions.account_id IN (v_inviter_account_id, p_invitee_account_id)
                AND payments.status = 'OPEN'
                AND payments.payment_date >= CURDATE();

            SET v_result = 'OK';
        END IF;
    END IF;

    COMMIT;

    SELECT v_result AS result;
END //

-- Records the monthly payment of a running subscription.
-- Results: OK, SUBSCRIPTION_NOT_FOUND, SUBSCRIPTION_ENDED, ALREADY_RECORDED
CREATE PROCEDURE add_payment(
    IN p_subscription_id INT,
    IN p_payment_date DATE
)
BEGIN
    DECLARE v_subscription_count INT;
    DECLARE v_account_id INT;
    DECLARE v_end_date DATE;
    DECLARE v_monthly_price DECIMAL(5, 2);
    DECLARE v_payment_count INT;
    DECLARE v_discount_percentage INT;
    DECLARE v_discount_amount DECIMAL(6, 2);

    SELECT COUNT(*) INTO v_subscription_count
    FROM subscriptions
    WHERE subscription_id = p_subscription_id;

    SELECT subscription.account_id, subscription.end_date, subscription_type.monthly_price
    INTO v_account_id, v_end_date, v_monthly_price
    FROM subscriptions AS subscription
    JOIN subscription_types AS subscription_type
        ON subscription.subscription_type_id = subscription_type.subscription_type_id
    WHERE subscription.subscription_id = p_subscription_id;

    SELECT COUNT(*) INTO v_payment_count
    FROM payments
    WHERE subscription_id = p_subscription_id AND payment_date = p_payment_date;

    IF v_subscription_count = 0 THEN
        SELECT 'SUBSCRIPTION_NOT_FOUND' AS result, NULL AS payment_id;
    ELSEIF v_end_date IS NOT NULL AND v_end_date < p_payment_date THEN
        SELECT 'SUBSCRIPTION_ENDED' AS result, NULL AS payment_id;
    ELSEIF v_payment_count > 0 THEN
        SELECT 'ALREADY_RECORDED' AS result, NULL AS payment_id;
    ELSE
        -- Stays 0 when the account has no discount on this date.
        SET v_discount_percentage = 0;

        SELECT discount_percentage INTO v_discount_percentage
        FROM invitations
        WHERE status = 'ACCEPTED'
            AND (inviter_account_id = v_account_id OR invitee_account_id = v_account_id)
            AND discount_starts_on <= p_payment_date
            AND discount_ends_on > p_payment_date;

        SET v_discount_amount = ROUND(v_monthly_price * v_discount_percentage / 100, 2);

        INSERT INTO payments (payment_date, amount, discount_amount, status, subscription_id)
        VALUES (p_payment_date, v_monthly_price - v_discount_amount, v_discount_amount, 'OPEN', p_subscription_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS payment_id;
    END IF;
END //

-- Creates an invitation link with a 20% discount.
-- Results: OK, ACCOUNT_NOT_FOUND
CREATE PROCEDURE send_invitation(
    IN p_inviter_account_id INT,
    IN p_token VARCHAR(100)
)
BEGIN
    DECLARE v_account_count INT;

    SELECT COUNT(*) INTO v_account_count
    FROM accounts
    WHERE account_id = p_inviter_account_id AND is_active = TRUE;

    IF v_account_count = 0 THEN
        SELECT 'ACCOUNT_NOT_FOUND' AS result, NULL AS invitation_id;
    ELSE
        INSERT INTO invitations (token_hash, discount_percentage, inviter_account_id)
        VALUES (SHA2(p_token, 256), 20, p_inviter_account_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS invitation_id;
    END IF;
END //

-- Links a new account to the invitation from the link. The discount starts later, with the first paid subscription.
-- An invitation link works for 30 days and only for an account that never had a subscription.
-- Results: OK, INVALID_TOKEN, INVITATION_EXPIRED, INVITATION_USED, OWN_INVITATION, ALREADY_INVITED, NOT_A_NEW_ACCOUNT
CREATE PROCEDURE accept_invitation(
    IN p_token VARCHAR(100),
    IN p_invitee_account_id INT
)
BEGIN
    DECLARE v_invitation_id INT;
    DECLARE v_status VARCHAR(8);
    DECLARE v_created_at DATETIME;
    DECLARE v_inviter_account_id INT;
    DECLARE v_invitee_account_id INT;
    DECLARE v_invited_count INT;
    DECLARE v_subscription_count INT;

    SELECT invitation_id, status, created_at, inviter_account_id, invitee_account_id
    INTO v_invitation_id, v_status, v_created_at, v_inviter_account_id, v_invitee_account_id
    FROM invitations
    WHERE token_hash = SHA2(p_token, 256);

    SELECT COUNT(*) INTO v_invited_count
    FROM invitations
    WHERE invitee_account_id = p_invitee_account_id;

    SELECT COUNT(*) INTO v_subscription_count
    FROM subscriptions
    WHERE account_id = p_invitee_account_id;

    IF v_invitation_id IS NULL THEN
        SELECT 'INVALID_TOKEN' AS result;
    ELSEIF v_status = 'EXPIRED' THEN
        SELECT 'INVITATION_EXPIRED' AS result;
    ELSEIF v_status = 'ACCEPTED' OR v_invitee_account_id IS NOT NULL THEN
        SELECT 'INVITATION_USED' AS result;
    ELSEIF v_created_at < NOW() - INTERVAL 30 DAY THEN
        UPDATE invitations
        SET status = 'EXPIRED'
        WHERE invitation_id = v_invitation_id;

        SELECT 'INVITATION_EXPIRED' AS result;
    ELSEIF v_inviter_account_id = p_invitee_account_id THEN
        SELECT 'OWN_INVITATION' AS result;
    ELSEIF v_invited_count > 0 THEN
        SELECT 'ALREADY_INVITED' AS result;
    ELSEIF v_subscription_count > 0 THEN
        SELECT 'NOT_A_NEW_ACCOUNT' AS result;
    ELSE
        -- "invitee_account_id IS NULL" makes sure two accounts can not both take the same invitation at the same moment.
        UPDATE invitations
        SET invitee_account_id = p_invitee_account_id
        WHERE invitation_id = v_invitation_id AND invitee_account_id IS NULL;

        IF ROW_COUNT() = 0 THEN
            SELECT 'INVITATION_USED' AS result;
        ELSE
            SELECT 'OK' AS result;
        END IF;
    END IF;
END //

DELIMITER ;

-- The API user may only use these views and procedures.
GRANT SELECT ON streamflix.subscription_type_overview TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.account_subscriptions TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.account_plan TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.account_payments TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.account_invitations TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.start_subscription TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.activate_invitation_discount TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_payment TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.send_invitation TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.accept_invitation TO 'streamflix_api'@'%';

-- Senior employees manage payments, so they may also record one by hand.
GRANT EXECUTE ON PROCEDURE streamflix.add_payment TO streamflix_senior;
