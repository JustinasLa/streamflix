-- Internal employees: junior, mid-level and senior.
-- They work directly in MySQL (for example with DBeaver), never through the API.
-- Like the API user, they only get views and procedures, never the tables themselves.
-- Each role builds on the one below it: mid-level has everything junior has, senior everything mid-level has.

-- Junior: basic account status, no password hashes or tokens.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW employee_accounts AS
SELECT
    account_id,
    email,
    is_active,
    verified_at,
    locked_until,
    created_at
FROM accounts;

-- Junior: general profile details.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW employee_profiles AS
SELECT
    profile.profile_id,
    profile.account_id,
    account.email,
    profile.display_name,
    classification.minimum_age
FROM profiles AS profile
JOIN accounts AS account
    ON profile.account_id = account.account_id
JOIN age_classifications AS classification
    ON profile.age_classification_id = classification.age_classification_id;

-- Senior: subscriptions with their type and price.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW employee_subscriptions AS
SELECT
    subscription.subscription_id,
    subscription.account_id,
    account.email,
    subscription_type.name AS subscription_type,
    subscription_type.monthly_price,
    subscription.start_date,
    subscription.end_date
FROM subscriptions AS subscription
JOIN accounts AS account
    ON subscription.account_id = account.account_id
JOIN subscription_types AS subscription_type
    ON subscription.subscription_type_id = subscription_type.subscription_type_id;

-- Senior: payments.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW employee_payments AS
SELECT
    payment.payment_id,
    payment.subscription_id,
    subscription.account_id,
    account.email,
    payment.payment_date,
    payment.amount,
    payment.discount_amount,
    payment.status
FROM payments AS payment
JOIN subscriptions AS subscription
    ON payment.subscription_id = subscription.subscription_id
JOIN accounts AS account
    ON subscription.account_id = account.account_id;

-- Senior: invitations, without the token hash.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW employee_invitations AS
SELECT
    invitation.invitation_id,
    invitation.status,
    invitation.discount_percentage,
    invitation.discount_starts_on,
    invitation.discount_ends_on,
    invitation.created_at,
    invitation.inviter_account_id,
    inviter.email AS inviter_email,
    invitation.invitee_account_id,
    invitee.email AS invitee_email
FROM invitations AS invitation
JOIN accounts AS inviter
    ON invitation.inviter_account_id = inviter.account_id
LEFT JOIN accounts AS invitee
    ON invitation.invitee_account_id = invitee.account_id;

DELIMITER //

-- Mid-level: activate or deactivate an account.
-- Results: OK, ACCOUNT_NOT_FOUND
CREATE PROCEDURE set_account_active(
    IN p_account_id INT,
    IN p_is_active BOOLEAN
)
BEGIN
    DECLARE v_account_count INT;

    SELECT COUNT(*) INTO v_account_count
    FROM accounts
    WHERE account_id = p_account_id;

    IF v_account_count = 0 THEN
        SELECT 'ACCOUNT_NOT_FOUND' AS result;
    ELSE
        UPDATE accounts
        SET is_active = p_is_active
        WHERE account_id = p_account_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Senior: change the status of a payment, for example after a failed payment was paid after all.
-- Results: OK, PAYMENT_NOT_FOUND, INVALID_STATUS
CREATE PROCEDURE set_payment_status(
    IN p_payment_id INT,
    IN p_status VARCHAR(6)
)
BEGIN
    DECLARE v_payment_count INT;

    SELECT COUNT(*) INTO v_payment_count
    FROM payments
    WHERE payment_id = p_payment_id;

    IF v_payment_count = 0 THEN
        SELECT 'PAYMENT_NOT_FOUND' AS result;
    ELSEIF p_status IS NULL OR p_status NOT IN ('PAID', 'OPEN', 'FAILED') THEN
        SELECT 'INVALID_STATUS' AS result;
    ELSE
        UPDATE payments
        SET status = p_status
        WHERE payment_id = p_payment_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Senior: end a running subscription on a given date.
-- Results: OK, SUBSCRIPTION_NOT_FOUND, ALREADY_ENDED, INVALID_END_DATE
CREATE PROCEDURE end_subscription(
    IN p_subscription_id INT,
    IN p_end_date DATE
)
BEGIN
    DECLARE v_subscription_count INT;
    DECLARE v_start_date DATE;
    DECLARE v_end_date DATE;

    SELECT COUNT(*) INTO v_subscription_count
    FROM subscriptions
    WHERE subscription_id = p_subscription_id;

    SELECT start_date, end_date INTO v_start_date, v_end_date
    FROM subscriptions
    WHERE subscription_id = p_subscription_id;

    IF v_subscription_count = 0 THEN
        SELECT 'SUBSCRIPTION_NOT_FOUND' AS result;
    ELSEIF v_end_date IS NOT NULL THEN
        SELECT 'ALREADY_ENDED' AS result;
    ELSEIF p_end_date IS NULL OR p_end_date < v_start_date THEN
        SELECT 'INVALID_END_DATE' AS result;
    ELSE
        UPDATE subscriptions
        SET end_date = p_end_date
        WHERE subscription_id = p_subscription_id;

        SELECT 'OK' AS result;
    END IF;
END //

DELIMITER ;

CREATE ROLE IF NOT EXISTS streamflix_junior, streamflix_mid, streamflix_senior;

-- Junior: may only look at account status and profile details.
GRANT SELECT ON streamflix.employee_accounts TO streamflix_junior;
GRANT SELECT ON streamflix.employee_profiles TO streamflix_junior;

-- Mid-level: everything junior has, plus profile settings and (de)activating accounts. No financial data.
GRANT streamflix_junior TO streamflix_mid;
GRANT SELECT ON streamflix.profile_preference_overview TO streamflix_mid;
GRANT SELECT ON streamflix.profile_preferred_genres TO streamflix_mid;
GRANT SELECT ON streamflix.profile_guideline_filters TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.update_profile TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.set_profile_preferences TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.delete_profile_preferences TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.add_preference_genre TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.remove_preference_genre TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.add_preference_guideline_filter TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.remove_preference_guideline_filter TO streamflix_mid;
GRANT EXECUTE ON PROCEDURE streamflix.set_account_active TO streamflix_mid;

-- Senior: everything mid-level has, plus subscriptions, payments, invitations and the full viewing history.
GRANT streamflix_mid TO streamflix_senior;
GRANT SELECT ON streamflix.employee_subscriptions TO streamflix_senior;
GRANT SELECT ON streamflix.employee_payments TO streamflix_senior;
GRANT SELECT ON streamflix.employee_invitations TO streamflix_senior;
GRANT SELECT ON streamflix.profile_viewing_history TO streamflix_senior;
GRANT EXECUTE ON PROCEDURE streamflix.set_payment_status TO streamflix_senior;
GRANT EXECUTE ON PROCEDURE streamflix.end_subscription TO streamflix_senior;

-- One test login per role, for local use only.
CREATE USER IF NOT EXISTS 'junior_employee'@'%' IDENTIFIED BY 'streamflix-junior-local';
CREATE USER IF NOT EXISTS 'mid_employee'@'%' IDENTIFIED BY 'streamflix-mid-local';
CREATE USER IF NOT EXISTS 'senior_employee'@'%' IDENTIFIED BY 'streamflix-senior-local';

GRANT streamflix_junior TO 'junior_employee'@'%';
GRANT streamflix_mid TO 'mid_employee'@'%';
GRANT streamflix_senior TO 'senior_employee'@'%';

-- Turn the role on at login, so the employee does not have to run SET ROLE first.
SET DEFAULT ROLE streamflix_junior TO 'junior_employee'@'%';
SET DEFAULT ROLE streamflix_mid TO 'mid_employee'@'%';
SET DEFAULT ROLE streamflix_senior TO 'senior_employee'@'%';
