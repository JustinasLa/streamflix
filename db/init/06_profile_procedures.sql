-- Profiles and preferences.
-- The API reads profiles through the views and changes them only through the procedures.
--
-- Every procedure gets the account id from the API (taken from the login token) and the profile id.
-- A profile that belongs to another account counts as not found, so a user can only touch their own profiles.
--
-- Age classifications are compared by minimum_age, not by id, because the ids are not in age order.

-- The profiles of an account, with the age of their age category.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW account_profiles AS
SELECT
    profile.profile_id,
    profile.account_id,
    profile.display_name,
    profile.age_classification_id,
    classification.minimum_age,
    profile.image_url
FROM profiles AS profile
JOIN age_classifications AS classification
    ON profile.age_classification_id = classification.age_classification_id;

-- The preferences of a profile. A profile without preferences has no row here.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_preference_overview AS
SELECT
    preference.profile_id,
    profile.account_id,
    preference.preferred_title_type,
    preference.minimum_age_classification_id,
    minimum_classification.minimum_age AS minimum_age,
    preference.maximum_age_classification_id,
    maximum_classification.minimum_age AS maximum_age
FROM profile_preferences AS preference
JOIN profiles AS profile
    ON preference.profile_id = profile.profile_id
LEFT JOIN age_classifications AS minimum_classification
    ON preference.minimum_age_classification_id = minimum_classification.age_classification_id
LEFT JOIN age_classifications AS maximum_classification
    ON preference.maximum_age_classification_id = maximum_classification.age_classification_id;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_preferred_genres AS
SELECT preferred_genre.profile_id, profile.account_id, genre.genre_id, genre.name
FROM preference_genres AS preferred_genre
JOIN profiles AS profile
    ON preferred_genre.profile_id = profile.profile_id
JOIN genres AS genre
    ON preferred_genre.genre_id = genre.genre_id;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_guideline_filters AS
SELECT guideline_filter.profile_id, profile.account_id, guideline.viewing_guideline_id, guideline.name
FROM preference_guideline_filters AS guideline_filter
JOIN profiles AS profile
    ON guideline_filter.profile_id = profile.profile_id
JOIN viewing_guidelines AS guideline
    ON guideline_filter.viewing_guideline_id = guideline.viewing_guideline_id;

-- The titles a profile may see, one row per profile and title.
-- 1. The profile's age category always applies, so preferences can never show a title the profile is too young for.
-- 2. The preferences then limit the list further:
--    film or series, minimum and maximum age, at least one preferred genre, none of the filtered viewing guidelines.
--    A preference that is not set (NULL, or no genres) does not limit anything.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_visible_titles AS
SELECT
    profile.profile_id,
    profile.account_id,
    title.title_id,
    title.name,
    title.title_type,
    title_classification.minimum_age,
    title.duration_minutes,
    title.tvmaze_id
FROM profiles AS profile
JOIN age_classifications AS profile_classification
    ON profile.age_classification_id = profile_classification.age_classification_id
CROSS JOIN titles AS title
JOIN age_classifications AS title_classification
    ON title.age_classification_id = title_classification.age_classification_id
LEFT JOIN profile_preferences AS preference
    ON profile.profile_id = preference.profile_id
LEFT JOIN age_classifications AS minimum_classification
    ON preference.minimum_age_classification_id = minimum_classification.age_classification_id
LEFT JOIN age_classifications AS maximum_classification
    ON preference.maximum_age_classification_id = maximum_classification.age_classification_id
WHERE title_classification.minimum_age <= profile_classification.minimum_age
    AND (preference.preferred_title_type IS NULL
        OR title.title_type = preference.preferred_title_type)
    AND (minimum_classification.minimum_age IS NULL
        OR title_classification.minimum_age >= minimum_classification.minimum_age)
    AND (maximum_classification.minimum_age IS NULL
        OR title_classification.minimum_age <= maximum_classification.minimum_age)
    AND (
        -- No preferred genres, or the title has at least one of them.
        NOT EXISTS (
            SELECT *
            FROM preference_genres AS preferred_genre
            WHERE preferred_genre.profile_id = profile.profile_id
        )
        OR EXISTS (
            SELECT *
            FROM preference_genres AS preferred_genre
            JOIN title_genres AS title_genre
                ON preferred_genre.genre_id = title_genre.genre_id
            WHERE preferred_genre.profile_id = profile.profile_id
                AND title_genre.title_id = title.title_id
        )
    )
    AND NOT EXISTS (
        -- The title has none of the viewing guidelines the profile filters out.
        SELECT *
        FROM preference_guideline_filters AS guideline_filter
        JOIN title_viewing_guidelines AS title_guideline
            ON guideline_filter.viewing_guideline_id = title_guideline.viewing_guideline_id
        WHERE guideline_filter.profile_id = profile.profile_id
            AND title_guideline.title_id = title.title_id
    );

DELIMITER //

-- Results: OK, ACCOUNT_NOT_FOUND, UNKNOWN_AGE_CLASSIFICATION
CREATE PROCEDURE add_profile(
    IN p_account_id INT,
    IN p_display_name VARCHAR(100),
    IN p_age_classification_id INT,
    IN p_image_url VARCHAR(500)
)
BEGIN
    DECLARE v_account_count INT;
    DECLARE v_classification_count INT;

    SELECT COUNT(*) INTO v_account_count
    FROM accounts
    WHERE account_id = p_account_id;

    SELECT COUNT(*) INTO v_classification_count
    FROM age_classifications
    WHERE age_classification_id = p_age_classification_id;

    IF v_account_count = 0 THEN
        SELECT 'ACCOUNT_NOT_FOUND' AS result, NULL AS profile_id;
    ELSEIF v_classification_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result, NULL AS profile_id;
    ELSE
        INSERT INTO profiles (display_name, account_id, age_classification_id, image_url)
        VALUES (p_display_name, p_account_id, p_age_classification_id, p_image_url);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS profile_id;
    END IF;
END //

-- Results: OK, PROFILE_NOT_FOUND, UNKNOWN_AGE_CLASSIFICATION
CREATE PROCEDURE update_profile(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_display_name VARCHAR(100),
    IN p_age_classification_id INT,
    IN p_image_url VARCHAR(500)
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_classification_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_classification_count
    FROM age_classifications
    WHERE age_classification_id = p_age_classification_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_classification_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result;
    ELSE
        UPDATE profiles
        SET display_name = p_display_name,
            age_classification_id = p_age_classification_id,
            image_url = p_image_url
        WHERE profile_id = p_profile_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Deleting a profile also deletes its preferences, watch list and viewing history (ON DELETE CASCADE).
-- Results: OK, PROFILE_NOT_FOUND
CREATE PROCEDURE delete_profile(
    IN p_account_id INT,
    IN p_profile_id INT
)
BEGIN
    DECLARE v_profile_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSE
        DELETE FROM profiles
        WHERE profile_id = p_profile_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Saves the preferences of a profile. Adds the row the first time, changes it after that.
-- Every value may be NULL, which means "no preference".
-- Results: OK, PROFILE_NOT_FOUND, INVALID_TITLE_TYPE, UNKNOWN_AGE_CLASSIFICATION, INVALID_AGE_RANGE
CREATE PROCEDURE set_profile_preferences(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_preferred_title_type VARCHAR(6),
    IN p_minimum_age_classification_id INT,
    IN p_maximum_age_classification_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_preference_count INT;
    DECLARE v_minimum_count INT;
    DECLARE v_maximum_count INT;
    DECLARE v_minimum_age INT;
    DECLARE v_maximum_age INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_preference_count
    FROM profile_preferences
    WHERE profile_id = p_profile_id;

    SELECT COUNT(*) INTO v_minimum_count
    FROM age_classifications
    WHERE age_classification_id = p_minimum_age_classification_id;

    SELECT COUNT(*) INTO v_maximum_count
    FROM age_classifications
    WHERE age_classification_id = p_maximum_age_classification_id;

    SELECT minimum_age INTO v_minimum_age
    FROM age_classifications
    WHERE age_classification_id = p_minimum_age_classification_id;

    SELECT minimum_age INTO v_maximum_age
    FROM age_classifications
    WHERE age_classification_id = p_maximum_age_classification_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF p_preferred_title_type IS NOT NULL AND p_preferred_title_type NOT IN ('FILM', 'SERIES') THEN
        SELECT 'INVALID_TITLE_TYPE' AS result;
    ELSEIF p_minimum_age_classification_id IS NOT NULL AND v_minimum_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result;
    ELSEIF p_maximum_age_classification_id IS NOT NULL AND v_maximum_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result;
    ELSEIF v_minimum_age IS NOT NULL AND v_maximum_age IS NOT NULL AND v_minimum_age > v_maximum_age THEN
        SELECT 'INVALID_AGE_RANGE' AS result;
    ELSEIF v_preference_count = 0 THEN
        INSERT INTO profile_preferences
            (profile_id, preferred_title_type, minimum_age_classification_id, maximum_age_classification_id)
        VALUES
            (p_profile_id, p_preferred_title_type, p_minimum_age_classification_id, p_maximum_age_classification_id);

        SELECT 'OK' AS result;
    ELSE
        UPDATE profile_preferences
        SET preferred_title_type = p_preferred_title_type,
            minimum_age_classification_id = p_minimum_age_classification_id,
            maximum_age_classification_id = p_maximum_age_classification_id
        WHERE profile_id = p_profile_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Removes all preferences of a profile, including its preferred genres and guideline filters (ON DELETE CASCADE).
-- Results: OK, PROFILE_NOT_FOUND, NO_PREFERENCES
CREATE PROCEDURE delete_profile_preferences(
    IN p_account_id INT,
    IN p_profile_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_preference_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_preference_count
    FROM profile_preferences
    WHERE profile_id = p_profile_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_preference_count = 0 THEN
        SELECT 'NO_PREFERENCES' AS result;
    ELSE
        DELETE FROM profile_preferences
        WHERE profile_id = p_profile_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- A preferred genre belongs to the preferences row, so an empty row is added first if the profile has none.
-- Results: OK, PROFILE_NOT_FOUND, UNKNOWN_GENRE, ALREADY_LINKED
CREATE PROCEDURE add_preference_genre(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_genre_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_genre_count INT;
    DECLARE v_link_count INT;
    DECLARE v_preference_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_genre_count
    FROM genres
    WHERE genre_id = p_genre_id;

    SELECT COUNT(*) INTO v_link_count
    FROM preference_genres
    WHERE profile_id = p_profile_id AND genre_id = p_genre_id;

    SELECT COUNT(*) INTO v_preference_count
    FROM profile_preferences
    WHERE profile_id = p_profile_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_genre_count = 0 THEN
        SELECT 'UNKNOWN_GENRE' AS result;
    ELSEIF v_link_count > 0 THEN
        SELECT 'ALREADY_LINKED' AS result;
    ELSE
        IF v_preference_count = 0 THEN
            INSERT INTO profile_preferences (profile_id)
            VALUES (p_profile_id);
        END IF;

        INSERT INTO preference_genres (profile_id, genre_id)
        VALUES (p_profile_id, p_genre_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, PROFILE_NOT_FOUND, NOT_LINKED
CREATE PROCEDURE remove_preference_genre(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_genre_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_link_count
    FROM preference_genres
    WHERE profile_id = p_profile_id AND genre_id = p_genre_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_link_count = 0 THEN
        SELECT 'NOT_LINKED' AS result;
    ELSE
        DELETE FROM preference_genres
        WHERE profile_id = p_profile_id AND genre_id = p_genre_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- A guideline filter belongs to the preferences row, so an empty row is added first if the profile has none.
-- Results: OK, PROFILE_NOT_FOUND, UNKNOWN_VIEWING_GUIDELINE, ALREADY_LINKED
CREATE PROCEDURE add_preference_guideline_filter(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_viewing_guideline_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_guideline_count INT;
    DECLARE v_link_count INT;
    DECLARE v_preference_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_guideline_count
    FROM viewing_guidelines
    WHERE viewing_guideline_id = p_viewing_guideline_id;

    SELECT COUNT(*) INTO v_link_count
    FROM preference_guideline_filters
    WHERE profile_id = p_profile_id AND viewing_guideline_id = p_viewing_guideline_id;

    SELECT COUNT(*) INTO v_preference_count
    FROM profile_preferences
    WHERE profile_id = p_profile_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_guideline_count = 0 THEN
        SELECT 'UNKNOWN_VIEWING_GUIDELINE' AS result;
    ELSEIF v_link_count > 0 THEN
        SELECT 'ALREADY_LINKED' AS result;
    ELSE
        IF v_preference_count = 0 THEN
            INSERT INTO profile_preferences (profile_id)
            VALUES (p_profile_id);
        END IF;

        INSERT INTO preference_guideline_filters (profile_id, viewing_guideline_id)
        VALUES (p_profile_id, p_viewing_guideline_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, PROFILE_NOT_FOUND, NOT_LINKED
CREATE PROCEDURE remove_preference_guideline_filter(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_viewing_guideline_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_link_count
    FROM preference_guideline_filters
    WHERE profile_id = p_profile_id AND viewing_guideline_id = p_viewing_guideline_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_link_count = 0 THEN
        SELECT 'NOT_LINKED' AS result;
    ELSE
        DELETE FROM preference_guideline_filters
        WHERE profile_id = p_profile_id AND viewing_guideline_id = p_viewing_guideline_id;

        SELECT 'OK' AS result;
    END IF;
END //

DELIMITER ;

-- The API user may only use these views and procedures.
GRANT SELECT ON streamflix.account_profiles TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.profile_preference_overview TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.profile_preferred_genres TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.profile_guideline_filters TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.profile_visible_titles TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_profile TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.update_profile TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_profile TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.set_profile_preferences TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_profile_preferences TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_preference_genre TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_preference_genre TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_preference_guideline_filter TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_preference_guideline_filter TO 'streamflix_api'@'%';
