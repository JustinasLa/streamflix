-- Accounts and login.
--
-- The API user (streamflix_api)
--
-- How the API uses them:
--   register         -> register_account
--   click email link -> verify_email
--   new email link   -> create_verification_token
--   log in           -> get_login_account, then the API checks the password with BCrypt, then record_successful_login or record_failed_login
--   forgot password  -> request_password_reset
--   new password     -> reset_password
--
-- Passwords: the API hashes them with BCrypt. Database stores the hash.
-- Email links: the API makes a random token and puts it in the link.

-- Account information without the password hash.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_overview AS
SELECT
    account_id,
    email,
    api_role,
    verified_at,
    failed_login_attempts,
    locked_until,
    is_active,
    created_at
FROM accounts;

DELIMITER //

-- Creates a new account and its email verification token in one transaction.
-- Results: OK, EMAIL_TAKEN
CREATE PROCEDURE register_account(
    IN p_email VARCHAR(254),
    IN p_password_hash CHAR(60),
    IN p_token VARCHAR(100)
)
BEGIN
    DECLARE v_email_count INT;
    DECLARE v_account_id INT;

    -- If anything fails, undo the whole registration and pass the error on.
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT COUNT(*) INTO v_email_count
    FROM accounts
    WHERE email = p_email;

    IF v_email_count > 0 THEN
        SELECT 'EMAIL_TAKEN' AS result, NULL AS account_id;
    ELSE
        START TRANSACTION;

        INSERT INTO accounts (email, password_hash)
        VALUES (p_email, p_password_hash);

        SET v_account_id = LAST_INSERT_ID();

        -- The verification link works for 24 hours.
        INSERT INTO account_tokens (token_hash, purpose, expires_at, account_id)
        VALUES (SHA2(p_token, 256), 'VERIFY_EMAIL', NOW() + INTERVAL 24 HOUR, v_account_id);

        COMMIT;

        SELECT 'OK' AS result, v_account_id AS account_id;
    END IF;
END //

-- Makes a new verification link, for when the first one expired.
-- Results: OK, UNKNOWN_EMAIL, ALREADY_VERIFIED
CREATE PROCEDURE create_verification_token(
    IN p_email VARCHAR(254),
    IN p_token VARCHAR(100)
)
BEGIN
    DECLARE v_account_id INT;
    DECLARE v_verified_at DATETIME;

    SELECT account_id, verified_at INTO v_account_id, v_verified_at
    FROM accounts
    WHERE email = p_email AND is_active = TRUE;

    IF v_account_id IS NULL THEN
        SELECT 'UNKNOWN_EMAIL' AS result;
    ELSEIF v_verified_at IS NOT NULL THEN
        SELECT 'ALREADY_VERIFIED' AS result;
    ELSE
        INSERT INTO account_tokens (token_hash, purpose, expires_at, account_id)
        VALUES (SHA2(p_token, 256), 'VERIFY_EMAIL', NOW() + INTERVAL 24 HOUR, v_account_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Activates an account with the token from the verification link.
-- Results: OK, INVALID_TOKEN, TOKEN_USED, TOKEN_EXPIRED
CREATE PROCEDURE verify_email(
    IN p_token VARCHAR(100)
)
BEGIN
    DECLARE v_token_id INT;
    DECLARE v_account_id INT;
    DECLARE v_expires_at DATETIME;
    DECLARE v_used_at DATETIME;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT account_token_id, account_id, expires_at, used_at
    INTO v_token_id, v_account_id, v_expires_at, v_used_at
    FROM account_tokens
    WHERE token_hash = SHA2(p_token, 256) AND purpose = 'VERIFY_EMAIL';

    IF v_token_id IS NULL THEN
        SELECT 'INVALID_TOKEN' AS result;
    ELSEIF v_used_at IS NOT NULL THEN
        SELECT 'TOKEN_USED' AS result;
    ELSEIF v_expires_at < NOW() THEN
        SELECT 'TOKEN_EXPIRED' AS result;
    ELSE
        START TRANSACTION;

        UPDATE accounts
        SET verified_at = NOW()
        WHERE account_id = v_account_id;

        UPDATE account_tokens
        SET used_at = NOW()
        WHERE account_token_id = v_token_id;

        COMMIT;

        SELECT 'OK' AS result;
    END IF;
END //

-- Gives the API what it needs to check a login.
-- Returns no rows when the email is unknown.
-- The API compares the password with password_hash using BCrypt, then:
--   is_active = FALSE   -> refuse (account deactivated)
--   is_verified = FALSE -> refuse (email not verified yet)
--   is_locked = TRUE    -> refuse (too many wrong passwords, try again later)
CREATE PROCEDURE get_login_account(
    IN p_email VARCHAR(254)
)
BEGIN
    SELECT
        account_id,
        password_hash,
        api_role,
        is_active,
        CASE
            WHEN verified_at IS NOT NULL THEN TRUE
            ELSE FALSE
        END AS is_verified,
        CASE
            WHEN locked_until IS NOT NULL AND locked_until > NOW() THEN TRUE
            ELSE FALSE
        END AS is_locked,
        locked_until
    FROM accounts
    WHERE email = p_email;
END //

-- Call this after a correct password. Clears the wrong-password counter.
-- Results: OK
CREATE PROCEDURE record_successful_login(
    IN p_account_id INT
)
BEGIN
    UPDATE accounts
    SET failed_login_attempts = 0,
        locked_until = NULL
    WHERE account_id = p_account_id;

    SELECT 'OK' AS result;
END //

-- Call this after a wrong password.
-- The third wrong password in a row locks the account for 15 minutes.
-- The counter goes back to 0 when the account is locked,
-- so the user gets 3 new tries after the lock ends.
-- Results: OK (with attempts_left), LOCKED
CREATE PROCEDURE record_failed_login(
    IN p_account_id INT
)
BEGIN
    DECLARE v_attempts INT;

    SELECT failed_login_attempts INTO v_attempts
    FROM accounts
    WHERE account_id = p_account_id;

    SET v_attempts = v_attempts + 1;

    IF v_attempts >= 3 THEN
        UPDATE accounts
        SET failed_login_attempts = 0,
            locked_until = NOW() + INTERVAL 15 MINUTE
        WHERE account_id = p_account_id;

        SELECT 'LOCKED' AS result, 0 AS attempts_left;
    ELSE
        UPDATE accounts
        SET failed_login_attempts = v_attempts
        WHERE account_id = p_account_id;

        SELECT 'OK' AS result, 3 - v_attempts AS attempts_left;
    END IF;
END //

-- Makes a password reset token for the "forgot password" email.
-- The API should always answer the same way, even for UNKNOWN_EMAIL, so nobody can find out which email addresses have an account.
-- Results: OK, UNKNOWN_EMAIL
CREATE PROCEDURE request_password_reset(
    IN p_email VARCHAR(254),
    IN p_token VARCHAR(100)
)
BEGIN
    DECLARE v_account_id INT;

    SELECT account_id INTO v_account_id
    FROM accounts
    WHERE email = p_email AND is_active = TRUE;

    IF v_account_id IS NULL THEN
        SELECT 'UNKNOWN_EMAIL' AS result;
    ELSE
        -- The reset link works for 1 hour.
        INSERT INTO account_tokens (token_hash, purpose, expires_at, account_id)
        VALUES (SHA2(p_token, 256), 'RESET_PASSWORD', NOW() + INTERVAL 1 HOUR, v_account_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Sets a new password with the token from the reset link.
-- It also unlocks the account, and verifies the email (the user just proved they can read mail sent to that address).
-- Results: OK, INVALID_TOKEN, TOKEN_USED, TOKEN_EXPIRED
CREATE PROCEDURE reset_password(
    IN p_token VARCHAR(100),
    IN p_new_password_hash CHAR(60)
)
BEGIN
    DECLARE v_token_id INT;
    DECLARE v_account_id INT;
    DECLARE v_expires_at DATETIME;
    DECLARE v_used_at DATETIME;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SELECT account_token_id, account_id, expires_at, used_at
    INTO v_token_id, v_account_id, v_expires_at, v_used_at
    FROM account_tokens
    WHERE token_hash = SHA2(p_token, 256) AND purpose = 'RESET_PASSWORD';

    IF v_token_id IS NULL THEN
        SELECT 'INVALID_TOKEN' AS result;
    ELSEIF v_used_at IS NOT NULL THEN
        SELECT 'TOKEN_USED' AS result;
    ELSEIF v_expires_at < NOW() THEN
        SELECT 'TOKEN_EXPIRED' AS result;
    ELSE
        START TRANSACTION;

        UPDATE accounts
        SET password_hash = p_new_password_hash,
            failed_login_attempts = 0,
            locked_until = NULL
        WHERE account_id = v_account_id;

        UPDATE accounts
        SET verified_at = NOW()
        WHERE account_id = v_account_id AND verified_at IS NULL;

        UPDATE account_tokens
        SET used_at = NOW()
        WHERE account_token_id = v_token_id;

        COMMIT;

        SELECT 'OK' AS result;
    END IF;
END //

DELIMITER ;

-- The API user may only use this view and these procedures.
GRANT SELECT ON streamflix.account_overview TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.register_account TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.create_verification_token TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.verify_email TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.get_login_account TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.record_successful_login TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.record_failed_login TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.request_password_reset TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.reset_password TO 'streamflix_api'@'%';
