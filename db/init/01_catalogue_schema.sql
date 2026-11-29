CREATE TABLE accounts (
    account_id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    PRIMARY KEY (account_id),
    CONSTRAINT uq_accounts_email UNIQUE (email)
);

CREATE TABLE age_classifications (
    age_classification_id TINYINT NOT NULL,
    minimum_age TINYINT NOT NULL,
    PRIMARY KEY (age_classification_id),
    CONSTRAINT uq_minimum_age UNIQUE (minimum_age),
    CONSTRAINT chk_minimum_age CHECK (minimum_age >= 0)
);

CREATE TABLE profiles (
    profile_id BIGINT NOT NULL AUTO_INCREMENT,
    display_name VARCHAR(100) NOT NULL,
    account_id BIGINT NOT NULL,
    age_classification_id TINYINT NOT NULL,
    PRIMARY KEY (profile_id),
    CONSTRAINT fk_profiles_account
        FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_profiles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);

CREATE TABLE titles (
    title_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    title_type VARCHAR(6) NOT NULL,
    age_classification_id TINYINT NOT NULL,
    PRIMARY KEY (title_id),
    CONSTRAINT chk_title_type CHECK (title_type IN ('FILM', 'SERIES')),
    CONSTRAINT fk_titles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);
