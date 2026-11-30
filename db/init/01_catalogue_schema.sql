CREATE TABLE accounts (
    account_id INT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash CHAR(60) NOT NULL,
    api_role VARCHAR(15) NOT NULL DEFAULT 'USER',
    verified_at DATETIME NULL,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (account_id),
    CONSTRAINT uq_accounts_email UNIQUE (email),
    CONSTRAINT chk_accounts_api_role CHECK (api_role IN ('USER', 'CONTENT_MANAGER')),
    CONSTRAINT chk_accounts_failed_login_attempts CHECK (failed_login_attempts BETWEEN 0 AND 3)
);

CREATE TABLE account_tokens (
    account_token_id INT NOT NULL AUTO_INCREMENT,
    token_hash CHAR(64) NOT NULL,
    purpose VARCHAR(14) NOT NULL,
    expires_at DATETIME NOT NULL,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    account_id INT NOT NULL,
    PRIMARY KEY (account_token_id),
    CONSTRAINT uq_account_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT chk_account_tokens_purpose CHECK (purpose IN ('VERIFY_EMAIL', 'RESET_PASSWORD')),
    CONSTRAINT chk_account_tokens_expiry CHECK (expires_at > created_at),
    CONSTRAINT fk_account_tokens_account
        FOREIGN KEY (account_id) REFERENCES accounts (account_id)
        ON DELETE CASCADE
);

CREATE TABLE age_classifications (
    age_classification_id INT NOT NULL,
    minimum_age INT NOT NULL,
    PRIMARY KEY (age_classification_id),
    CONSTRAINT uq_minimum_age UNIQUE (minimum_age),
    CONSTRAINT chk_minimum_age CHECK (minimum_age >= 0)
);

CREATE TABLE profiles (
    profile_id INT NOT NULL AUTO_INCREMENT,
    display_name VARCHAR(100) NOT NULL,
    account_id INT NOT NULL,
    age_classification_id INT NOT NULL,
    PRIMARY KEY (profile_id),
    CONSTRAINT fk_profiles_account
        FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_profiles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);

CREATE TABLE titles (
    title_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    title_type VARCHAR(6) NOT NULL,
    age_classification_id INT NOT NULL,
    PRIMARY KEY (title_id),
    CONSTRAINT chk_title_type CHECK (title_type IN ('FILM', 'SERIES')),
    CONSTRAINT fk_titles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);
