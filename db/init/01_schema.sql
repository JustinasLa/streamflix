
-- Accounts and login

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

-- Catalogue lookups

CREATE TABLE age_classifications (
    age_classification_id INT NOT NULL,
    minimum_age INT NOT NULL,
    PRIMARY KEY (age_classification_id),
    CONSTRAINT uq_minimum_age UNIQUE (minimum_age),
    CONSTRAINT chk_minimum_age CHECK (minimum_age >= 0)
);

CREATE TABLE genres (
    genre_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (genre_id),
    CONSTRAINT uq_genres_name UNIQUE (name)
);

CREATE TABLE viewing_guidelines (
    viewing_guideline_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (viewing_guideline_id),
    CONSTRAINT uq_viewing_guidelines_name UNIQUE (name)
);

CREATE TABLE qualities (
    quality_id INT NOT NULL,
    name VARCHAR(3) NOT NULL,
    quality_rank INT NOT NULL,
    PRIMARY KEY (quality_id),
    CONSTRAINT uq_qualities_name UNIQUE (name),
    CONSTRAINT uq_qualities_quality_rank UNIQUE (quality_rank),
    CONSTRAINT chk_qualities_name CHECK (name IN ('SD', 'HD', 'UHD')),
    CONSTRAINT chk_qualities_quality_rank CHECK (quality_rank > 0)
);

-- Profiles

CREATE TABLE profiles (
    profile_id INT NOT NULL AUTO_INCREMENT,
    display_name VARCHAR(100) NOT NULL,
    account_id INT NOT NULL,
    age_classification_id INT NOT NULL,
    image_url VARCHAR(500) NULL,
    PRIMARY KEY (profile_id),
    CONSTRAINT fk_profiles_account
        FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_profiles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);

-- Catalogue

CREATE TABLE titles (
    title_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    title_type VARCHAR(6) NOT NULL,
    age_classification_id INT NOT NULL,
    duration_minutes INT NULL,
    tvmaze_id INT NULL,
    PRIMARY KEY (title_id),
    CONSTRAINT uq_titles_tvmaze_id UNIQUE (tvmaze_id),
    CONSTRAINT chk_title_type CHECK (title_type IN ('FILM', 'SERIES')),

    -- A film has its own running time,
    -- A series gets its durations from its episodes.
    CONSTRAINT chk_titles_duration CHECK (
        (title_type = 'FILM' AND duration_minutes IS NOT NULL AND duration_minutes > 0)
        OR (title_type = 'SERIES' AND duration_minutes IS NULL)
    ),
    CONSTRAINT fk_titles_age_classification
        FOREIGN KEY (age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);

CREATE TABLE seasons (
    season_id INT NOT NULL AUTO_INCREMENT,
    season_number INT NOT NULL,
    title_id INT NOT NULL,
    PRIMARY KEY (season_id),
    CONSTRAINT uq_seasons_title_season UNIQUE (title_id, season_number),
    CONSTRAINT chk_seasons_season_number CHECK (season_number > 0),
    CONSTRAINT fk_seasons_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id)
        ON DELETE CASCADE
);

CREATE TABLE episodes (
    episode_id INT NOT NULL AUTO_INCREMENT,
    episode_number INT NOT NULL,
    name VARCHAR(200) NOT NULL,
    duration_minutes INT NOT NULL,
    season_id INT NOT NULL,
    PRIMARY KEY (episode_id),
    CONSTRAINT uq_episodes_season_episode UNIQUE (season_id, episode_number),
    CONSTRAINT chk_episodes_episode_number CHECK (episode_number > 0),
    CONSTRAINT chk_episodes_duration CHECK (duration_minutes > 0),
    CONSTRAINT fk_episodes_season
        FOREIGN KEY (season_id) REFERENCES seasons (season_id)
        ON DELETE CASCADE
);

CREATE TABLE title_genres (
    title_id INT NOT NULL,
    genre_id INT NOT NULL,
    PRIMARY KEY (title_id, genre_id),
    CONSTRAINT fk_title_genres_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_title_genres_genre
        FOREIGN KEY (genre_id) REFERENCES genres (genre_id)
        ON DELETE CASCADE
);

CREATE TABLE title_viewing_guidelines (
    title_id INT NOT NULL,
    viewing_guideline_id INT NOT NULL,
    PRIMARY KEY (title_id, viewing_guideline_id),
    CONSTRAINT fk_title_viewing_guidelines_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_title_viewing_guidelines_guideline
        FOREIGN KEY (viewing_guideline_id) REFERENCES viewing_guidelines (viewing_guideline_id)
        ON DELETE CASCADE
);

CREATE TABLE title_qualities (
    title_id INT NOT NULL,
    quality_id INT NOT NULL,
    PRIMARY KEY (title_id, quality_id),
    CONSTRAINT fk_title_qualities_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_title_qualities_quality
        FOREIGN KEY (quality_id) REFERENCES qualities (quality_id)
);

-- Preferences

CREATE TABLE profile_preferences (
    profile_id INT NOT NULL,
    preferred_title_type VARCHAR(6) NULL,
    minimum_age_classification_id INT NULL,
    maximum_age_classification_id INT NULL,
    PRIMARY KEY (profile_id),
    CONSTRAINT chk_profile_preferences_title_type CHECK (preferred_title_type IN ('FILM', 'SERIES')),
    CONSTRAINT fk_profile_preferences_profile
        FOREIGN KEY (profile_id) REFERENCES profiles (profile_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_profile_preferences_minimum_age
        FOREIGN KEY (minimum_age_classification_id)
        REFERENCES age_classifications (age_classification_id),
    CONSTRAINT fk_profile_preferences_maximum_age
        FOREIGN KEY (maximum_age_classification_id)
        REFERENCES age_classifications (age_classification_id)
);

CREATE TABLE preference_genres (
    profile_id INT NOT NULL,
    genre_id INT NOT NULL,
    PRIMARY KEY (profile_id, genre_id),
    CONSTRAINT fk_preference_genres_preference
        FOREIGN KEY (profile_id) REFERENCES profile_preferences (profile_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_preference_genres_genre
        FOREIGN KEY (genre_id) REFERENCES genres (genre_id)
        ON DELETE CASCADE
);

CREATE TABLE preference_guideline_filters (
    profile_id INT NOT NULL,
    viewing_guideline_id INT NOT NULL,
    PRIMARY KEY (profile_id, viewing_guideline_id),
    CONSTRAINT fk_preference_guideline_filters_preference
        FOREIGN KEY (profile_id) REFERENCES profile_preferences (profile_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_preference_guideline_filters_guideline
        FOREIGN KEY (viewing_guideline_id) REFERENCES viewing_guidelines (viewing_guideline_id)
        ON DELETE CASCADE
);

-- Viewing behaviour

CREATE TABLE watch_list_items (
    profile_id INT NOT NULL,
    title_id INT NOT NULL,
    added_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (profile_id, title_id),
    CONSTRAINT fk_watch_list_items_profile
        FOREIGN KEY (profile_id) REFERENCES profiles (profile_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_watch_list_items_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id)
        ON DELETE CASCADE
);

CREATE TABLE viewing_sessions (
    viewing_session_id INT NOT NULL AUTO_INCREMENT,
    started_at DATETIME NOT NULL,
    watched_seconds INT NOT NULL DEFAULT 0,
    last_position_seconds INT NOT NULL DEFAULT 0,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    auto_continued BOOLEAN NOT NULL DEFAULT FALSE,
    profile_id INT NOT NULL,
    title_id INT NULL,
    episode_id INT NULL,
    PRIMARY KEY (viewing_session_id),
    CONSTRAINT chk_viewing_sessions_seconds CHECK (watched_seconds >= 0 AND last_position_seconds >= 0),

    -- A session is for a film (title_id) or for an episode (episode_id).
    CONSTRAINT chk_viewing_sessions_film_or_episode CHECK (
        (title_id IS NOT NULL AND episode_id IS NULL)
        OR (title_id IS NULL AND episode_id IS NOT NULL)
    ),
    
    -- Only an episode can continue automatically from the previous one.
    CONSTRAINT chk_viewing_sessions_auto_continued CHECK (auto_continued = FALSE OR episode_id IS NOT NULL),
    CONSTRAINT fk_viewing_sessions_profile
        FOREIGN KEY (profile_id) REFERENCES profiles (profile_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_viewing_sessions_title
        FOREIGN KEY (title_id) REFERENCES titles (title_id),
    CONSTRAINT fk_viewing_sessions_episode
        FOREIGN KEY (episode_id) REFERENCES episodes (episode_id)
);

-- Subscriptions, payments and invitations

CREATE TABLE subscription_types (
    subscription_type_id INT NOT NULL,
    name VARCHAR(3) NOT NULL,
    monthly_price DECIMAL(5, 2) NOT NULL,
    max_quality_id INT NOT NULL,
    PRIMARY KEY (subscription_type_id),
    CONSTRAINT uq_subscription_types_name UNIQUE (name),
    CONSTRAINT chk_subscription_types_name CHECK (name IN ('SD', 'HD', 'UHD')),
    CONSTRAINT chk_subscription_types_price CHECK (monthly_price > 0),
    CONSTRAINT fk_subscription_types_max_quality
        FOREIGN KEY (max_quality_id) REFERENCES qualities (quality_id)
);

CREATE TABLE subscriptions (
    subscription_id INT NOT NULL AUTO_INCREMENT,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    account_id INT NOT NULL,
    subscription_type_id INT NOT NULL,
    PRIMARY KEY (subscription_id),
    CONSTRAINT chk_subscriptions_dates CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT fk_subscriptions_account
        FOREIGN KEY (account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_subscriptions_type
        FOREIGN KEY (subscription_type_id) REFERENCES subscription_types (subscription_type_id)
);

CREATE TABLE payments (
    payment_id INT NOT NULL AUTO_INCREMENT,
    payment_date DATE NOT NULL,
    amount DECIMAL(6, 2) NOT NULL,
    discount_amount DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(6) NOT NULL DEFAULT 'OPEN',
    subscription_id INT NOT NULL,
    PRIMARY KEY (payment_id),
    CONSTRAINT uq_payments_subscription_date UNIQUE (subscription_id, payment_date),
    CONSTRAINT chk_payments_amounts CHECK (amount >= 0 AND discount_amount >= 0),
    CONSTRAINT chk_payments_status CHECK (status IN ('PAID', 'OPEN', 'FAILED')),
    CONSTRAINT fk_payments_subscription
        FOREIGN KEY (subscription_id) REFERENCES subscriptions (subscription_id)
);

CREATE TABLE invitations (
    invitation_id INT NOT NULL AUTO_INCREMENT,
    token_hash CHAR(64) NOT NULL,
    status VARCHAR(8) NOT NULL DEFAULT 'PENDING',
    discount_percentage INT NOT NULL,
    discount_starts_on DATE NULL,
    discount_ends_on DATE NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    inviter_account_id INT NOT NULL,
    invitee_account_id INT NULL,
    PRIMARY KEY (invitation_id),
    CONSTRAINT uq_invitations_token_hash UNIQUE (token_hash),

    -- An account can accept only one invitation, so it gets the discount as invitee only once.
    CONSTRAINT uq_invitations_invitee UNIQUE (invitee_account_id),
    CONSTRAINT chk_invitations_status CHECK (status IN ('PENDING', 'ACCEPTED', 'EXPIRED')),
    CONSTRAINT chk_invitations_discount_percentage CHECK (discount_percentage BETWEEN 1 AND 100),
    CONSTRAINT chk_invitations_not_self CHECK (invitee_account_id IS NULL OR invitee_account_id <> inviter_account_id),
    CONSTRAINT chk_invitations_accepted_has_invitee CHECK (status <> 'ACCEPTED' OR invitee_account_id IS NOT NULL),

    -- The discount period is set as a whole, only for an accepted invitation.
    CONSTRAINT chk_invitations_discount_dates CHECK (
        (discount_starts_on IS NULL AND discount_ends_on IS NULL)
        OR (
            status = 'ACCEPTED'
            AND discount_starts_on IS NOT NULL
            AND discount_ends_on IS NOT NULL
            AND discount_ends_on > discount_starts_on
        )
    ),
    CONSTRAINT fk_invitations_inviter
        FOREIGN KEY (inviter_account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_invitations_invitee
        FOREIGN KEY (invitee_account_id) REFERENCES accounts (account_id)
);
