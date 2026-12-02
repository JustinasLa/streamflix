-- Watch list and viewing sessions.
-- The API reads them through the views and changes them only through the procedures.
--
-- Every procedure gets the account id from the API (taken from the login token) and the profile id.
-- A profile that belongs to another account counts as not found, so a user can only touch their own profiles.
-- A title the profile may not see (profile_visible_titles) counts as not found too.

CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_watch_list AS
SELECT
    item.profile_id,
    profile.account_id,
    title.title_id,
    title.name,
    title.title_type,
    classification.minimum_age,
    item.added_at
FROM watch_list_items AS item
JOIN profiles AS profile
    ON item.profile_id = profile.profile_id
JOIN titles AS title
    ON item.title_id = title.title_id
JOIN age_classifications AS classification
    ON title.age_classification_id = classification.age_classification_id;

-- One row per viewing session. For an episode, title_id and name are those of its series.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW profile_viewing_history AS
SELECT
    session.viewing_session_id,
    session.profile_id,
    profile.account_id,
    title.title_id,
    title.name,
    title.title_type,
    session.episode_id,
    season.season_number,
    episode.episode_number,
    episode.name AS episode_name,
    session.started_at,
    session.watched_seconds,
    session.last_position_seconds,
    session.is_completed,
    session.auto_continued
FROM viewing_sessions AS session
JOIN profiles AS profile
    ON session.profile_id = profile.profile_id
LEFT JOIN episodes AS episode
    ON session.episode_id = episode.episode_id
LEFT JOIN seasons AS season
    ON episode.season_id = season.season_id
JOIN titles AS title
    ON title.title_id = session.title_id OR title.title_id = season.title_id;

DELIMITER //

-- Results: OK, PROFILE_NOT_FOUND, TITLE_NOT_FOUND, ALREADY_ON_WATCH_LIST
CREATE PROCEDURE add_watch_list_item(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_title_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_title_count INT;
    DECLARE v_item_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_title_count
    FROM profile_visible_titles
    WHERE profile_id = p_profile_id AND title_id = p_title_id;

    SELECT COUNT(*) INTO v_item_count
    FROM watch_list_items
    WHERE profile_id = p_profile_id AND title_id = p_title_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_item_count > 0 THEN
        SELECT 'ALREADY_ON_WATCH_LIST' AS result;
    ELSE
        INSERT INTO watch_list_items (profile_id, title_id)
        VALUES (p_profile_id, p_title_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, PROFILE_NOT_FOUND, NOT_ON_WATCH_LIST
CREATE PROCEDURE remove_watch_list_item(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_title_id INT
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_item_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_item_count
    FROM watch_list_items
    WHERE profile_id = p_profile_id AND title_id = p_title_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result;
    ELSEIF v_item_count = 0 THEN
        SELECT 'NOT_ON_WATCH_LIST' AS result;
    ELSE
        DELETE FROM watch_list_items
        WHERE profile_id = p_profile_id AND title_id = p_title_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Starts watching a film (p_title_id) or an episode (p_episode_id), never both.
-- Results: OK, PROFILE_NOT_FOUND, FILM_OR_EPISODE_REQUIRED, TITLE_NOT_FOUND, NOT_A_FILM,
--          EPISODE_NOT_FOUND, AUTO_CONTINUE_ONLY_FOR_EPISODES
CREATE PROCEDURE start_viewing_session(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_title_id INT,
    IN p_episode_id INT,
    IN p_auto_continued BOOLEAN
)
BEGIN
    DECLARE v_profile_count INT;
    DECLARE v_title_count INT;
    DECLARE v_title_type VARCHAR(6);
    DECLARE v_episode_count INT;

    SELECT COUNT(*) INTO v_profile_count
    FROM profiles
    WHERE profile_id = p_profile_id AND account_id = p_account_id;

    SELECT COUNT(*) INTO v_title_count
    FROM profile_visible_titles
    WHERE profile_id = p_profile_id AND title_id = p_title_id;

    SELECT title_type INTO v_title_type
    FROM titles
    WHERE title_id = p_title_id;

    -- The episode must exist and its series must be visible to the profile.
    SELECT COUNT(*) INTO v_episode_count
    FROM episodes AS episode
    JOIN seasons AS season
        ON episode.season_id = season.season_id
    JOIN profile_visible_titles AS visible_title
        ON season.title_id = visible_title.title_id
    WHERE episode.episode_id = p_episode_id
        AND visible_title.profile_id = p_profile_id;

    IF v_profile_count = 0 THEN
        SELECT 'PROFILE_NOT_FOUND' AS result, NULL AS viewing_session_id;
    ELSEIF p_title_id IS NULL AND p_episode_id IS NULL THEN
        SELECT 'FILM_OR_EPISODE_REQUIRED' AS result, NULL AS viewing_session_id;
    ELSEIF p_title_id IS NOT NULL AND p_episode_id IS NOT NULL THEN
        SELECT 'FILM_OR_EPISODE_REQUIRED' AS result, NULL AS viewing_session_id;
    ELSEIF p_title_id IS NOT NULL AND v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result, NULL AS viewing_session_id;
    ELSEIF p_title_id IS NOT NULL AND v_title_type <> 'FILM' THEN
        SELECT 'NOT_A_FILM' AS result, NULL AS viewing_session_id;
    ELSEIF p_episode_id IS NOT NULL AND v_episode_count = 0 THEN
        SELECT 'EPISODE_NOT_FOUND' AS result, NULL AS viewing_session_id;
    ELSEIF p_title_id IS NOT NULL AND p_auto_continued = TRUE THEN
        SELECT 'AUTO_CONTINUE_ONLY_FOR_EPISODES' AS result, NULL AS viewing_session_id;
    ELSE
        INSERT INTO viewing_sessions (started_at, auto_continued, profile_id, title_id, episode_id)
        VALUES (NOW(), p_auto_continued, p_profile_id, p_title_id, p_episode_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS viewing_session_id;
    END IF;
END //

-- Saves how far the profile got, for example when the user stops watching.
-- Results: OK, SESSION_NOT_FOUND, INVALID_SECONDS, POSITION_PAST_END
CREATE PROCEDURE update_viewing_progress(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_viewing_session_id INT,
    IN p_watched_seconds INT,
    IN p_last_position_seconds INT,
    IN p_is_completed BOOLEAN
)
BEGIN
    DECLARE v_session_count INT;
    DECLARE v_film_minutes INT;
    DECLARE v_episode_minutes INT;
    DECLARE v_duration_seconds INT;

    SELECT COUNT(*) INTO v_session_count
    FROM viewing_sessions AS session
    JOIN profiles AS profile
        ON session.profile_id = profile.profile_id
    WHERE session.viewing_session_id = p_viewing_session_id
        AND session.profile_id = p_profile_id
        AND profile.account_id = p_account_id;

    SELECT title.duration_minutes, episode.duration_minutes
    INTO v_film_minutes, v_episode_minutes
    FROM viewing_sessions AS session
    LEFT JOIN titles AS title
        ON session.title_id = title.title_id
    LEFT JOIN episodes AS episode
        ON session.episode_id = episode.episode_id
    WHERE session.viewing_session_id = p_viewing_session_id;

    IF v_film_minutes IS NOT NULL THEN
        SET v_duration_seconds = v_film_minutes * 60;
    ELSE
        SET v_duration_seconds = v_episode_minutes * 60;
    END IF;

    IF v_session_count = 0 THEN
        SELECT 'SESSION_NOT_FOUND' AS result;
    ELSEIF p_watched_seconds < 0 OR p_last_position_seconds < 0 THEN
        SELECT 'INVALID_SECONDS' AS result;
    ELSEIF p_last_position_seconds > v_duration_seconds THEN
        SELECT 'POSITION_PAST_END' AS result;
    ELSE
        UPDATE viewing_sessions
        SET watched_seconds = p_watched_seconds,
            last_position_seconds = p_last_position_seconds,
            is_completed = p_is_completed
        WHERE viewing_session_id = p_viewing_session_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, SESSION_NOT_FOUND
CREATE PROCEDURE delete_viewing_session(
    IN p_account_id INT,
    IN p_profile_id INT,
    IN p_viewing_session_id INT
)
BEGIN
    DECLARE v_session_count INT;

    SELECT COUNT(*) INTO v_session_count
    FROM viewing_sessions AS session
    JOIN profiles AS profile
        ON session.profile_id = profile.profile_id
    WHERE session.viewing_session_id = p_viewing_session_id
        AND session.profile_id = p_profile_id
        AND profile.account_id = p_account_id;

    IF v_session_count = 0 THEN
        SELECT 'SESSION_NOT_FOUND' AS result;
    ELSE
        DELETE FROM viewing_sessions
        WHERE viewing_session_id = p_viewing_session_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Used by the two triggers below, not by the API.
-- A film is fully watched when its session is completed.
-- A series is fully watched when every episode has a completed session for this profile.
CREATE PROCEDURE remove_watched_title_from_watch_list(
    IN p_profile_id INT,
    IN p_title_id INT,
    IN p_episode_id INT
)
BEGIN
    DECLARE v_series_id INT;
    DECLARE v_unwatched_count INT;

    IF p_title_id IS NOT NULL THEN
        DELETE FROM watch_list_items
        WHERE profile_id = p_profile_id AND title_id = p_title_id;
    ELSE
        SELECT season.title_id INTO v_series_id
        FROM episodes AS episode
        JOIN seasons AS season
            ON episode.season_id = season.season_id
        WHERE episode.episode_id = p_episode_id;

        -- Episodes of the series without a completed session for this profile.
        SELECT COUNT(*) INTO v_unwatched_count
        FROM episodes AS episode
        JOIN seasons AS season
            ON episode.season_id = season.season_id
        LEFT JOIN viewing_sessions AS session
            ON session.episode_id = episode.episode_id
            AND session.profile_id = p_profile_id
            AND session.is_completed = TRUE
        WHERE season.title_id = v_series_id
            AND session.viewing_session_id IS NULL;

        IF v_unwatched_count = 0 THEN
            DELETE FROM watch_list_items
            WHERE profile_id = p_profile_id AND title_id = v_series_id;
        END IF;
    END IF;
END //

CREATE TRIGGER viewing_sessions_after_insert
AFTER INSERT ON viewing_sessions
FOR EACH ROW
BEGIN
    IF NEW.is_completed = TRUE THEN
        CALL remove_watched_title_from_watch_list(NEW.profile_id, NEW.title_id, NEW.episode_id);
    END IF;
END //

CREATE TRIGGER viewing_sessions_after_update
AFTER UPDATE ON viewing_sessions
FOR EACH ROW
BEGIN
    IF NEW.is_completed = TRUE AND OLD.is_completed = FALSE THEN
        CALL remove_watched_title_from_watch_list(NEW.profile_id, NEW.title_id, NEW.episode_id);
    END IF;
END //

DELIMITER ;

-- The API user may only use these views and procedures.
-- remove_watched_title_from_watch_list is not granted: only the triggers call it.
GRANT SELECT ON streamflix.profile_watch_list TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.profile_viewing_history TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_watch_list_item TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_watch_list_item TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.start_viewing_session TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.update_viewing_progress TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_viewing_session TO 'streamflix_api'@'%';
