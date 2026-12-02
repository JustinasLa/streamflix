-- Catalogue management for content managers.
-- The API reads the catalogue through the views and changes it only through the procedures.

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_seasons AS
SELECT season_id, title_id, season_number
FROM seasons;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_episodes AS
SELECT
    episode.episode_id,
    episode.season_id,
    season.title_id,
    season.season_number,
    episode.episode_number,
    episode.name,
    episode.duration_minutes
FROM episodes AS episode
JOIN seasons AS season
    ON episode.season_id = season.season_id;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_title_genres AS
SELECT title_genre.title_id, genre.genre_id, genre.name
FROM title_genres AS title_genre
JOIN genres AS genre
    ON title_genre.genre_id = genre.genre_id;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_title_viewing_guidelines AS
SELECT title_guideline.title_id, guideline.viewing_guideline_id, guideline.name
FROM title_viewing_guidelines AS title_guideline
JOIN viewing_guidelines AS guideline
    ON title_guideline.viewing_guideline_id = guideline.viewing_guideline_id;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_title_qualities AS
SELECT title_quality.title_id, quality.quality_id, quality.name, quality.quality_rank
FROM title_qualities AS title_quality
JOIN qualities AS quality
    ON title_quality.quality_id = quality.quality_id;

-- Lookup lists, so the app can show the choices a content manager has.
CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_age_classifications AS
SELECT age_classification_id, minimum_age
FROM age_classifications;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_genres AS
SELECT genre_id, name
FROM genres;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_viewing_guidelines AS
SELECT viewing_guideline_id, name
FROM viewing_guidelines;

CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_qualities AS
SELECT quality_id, name, quality_rank
FROM qualities;

DELIMITER //

-- A film needs a duration above 0, a series has no duration of its own.
-- Results: OK, INVALID_TITLE_TYPE, INVALID_DURATION, UNKNOWN_AGE_CLASSIFICATION, TVMAZE_ID_TAKEN
CREATE PROCEDURE add_title(
    IN p_name VARCHAR(200),
    IN p_title_type VARCHAR(6),
    IN p_age_classification_id INT,
    IN p_duration_minutes INT,
    IN p_tvmaze_id INT
)
BEGIN
    DECLARE v_classification_count INT;
    DECLARE v_tvmaze_count INT;

    SELECT COUNT(*) INTO v_classification_count
    FROM age_classifications
    WHERE age_classification_id = p_age_classification_id;

    SELECT COUNT(*) INTO v_tvmaze_count
    FROM titles
    WHERE tvmaze_id = p_tvmaze_id;

    IF p_title_type IS NULL OR p_title_type NOT IN ('FILM', 'SERIES') THEN
        SELECT 'INVALID_TITLE_TYPE' AS result, NULL AS title_id;
    ELSEIF p_title_type = 'FILM' AND (p_duration_minutes IS NULL OR p_duration_minutes <= 0) THEN
        SELECT 'INVALID_DURATION' AS result, NULL AS title_id;
    ELSEIF p_title_type = 'SERIES' AND p_duration_minutes IS NOT NULL THEN
        SELECT 'INVALID_DURATION' AS result, NULL AS title_id;
    ELSEIF v_classification_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result, NULL AS title_id;
    ELSEIF v_tvmaze_count > 0 THEN
        SELECT 'TVMAZE_ID_TAKEN' AS result, NULL AS title_id;
    ELSE
        INSERT INTO titles (name, title_type, age_classification_id, duration_minutes, tvmaze_id)
        VALUES (p_name, p_title_type, p_age_classification_id, p_duration_minutes, p_tvmaze_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS title_id;
    END IF;
END //

-- The title type can't change, because a series has seasons and a film doesn't.
-- Results: OK, TITLE_NOT_FOUND, INVALID_DURATION, UNKNOWN_AGE_CLASSIFICATION, TVMAZE_ID_TAKEN
CREATE PROCEDURE update_title(
    IN p_title_id INT,
    IN p_name VARCHAR(200),
    IN p_age_classification_id INT,
    IN p_duration_minutes INT,
    IN p_tvmaze_id INT
)
BEGIN
    DECLARE v_title_type VARCHAR(6);
    DECLARE v_classification_count INT;
    DECLARE v_tvmaze_count INT;

    SELECT title_type INTO v_title_type
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_classification_count
    FROM age_classifications
    WHERE age_classification_id = p_age_classification_id;

    SELECT COUNT(*) INTO v_tvmaze_count
    FROM titles
    WHERE tvmaze_id = p_tvmaze_id AND title_id <> p_title_id;

    IF v_title_type IS NULL THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_title_type = 'FILM' AND (p_duration_minutes IS NULL OR p_duration_minutes <= 0) THEN
        SELECT 'INVALID_DURATION' AS result;
    ELSEIF v_title_type = 'SERIES' AND p_duration_minutes IS NOT NULL THEN
        SELECT 'INVALID_DURATION' AS result;
    ELSEIF v_classification_count = 0 THEN
        SELECT 'UNKNOWN_AGE_CLASSIFICATION' AS result;
    ELSEIF v_tvmaze_count > 0 THEN
        SELECT 'TVMAZE_ID_TAKEN' AS result;
    ELSE
        UPDATE titles
        SET name = p_name,
            age_classification_id = p_age_classification_id,
            duration_minutes = p_duration_minutes,
            tvmaze_id = p_tvmaze_id
        WHERE title_id = p_title_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- A title that someone has watched stays, so the viewing history is kept.
-- Deleting a title also deletes its seasons, episodes, links and watch list items (ON DELETE CASCADE).
-- Results: OK, TITLE_NOT_FOUND, HAS_VIEWING_HISTORY
CREATE PROCEDURE delete_title(
    IN p_title_id INT
)
BEGIN
    DECLARE v_title_count INT;
    DECLARE v_film_session_count INT;
    DECLARE v_episode_session_count INT;

    SELECT COUNT(*) INTO v_title_count
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_film_session_count
    FROM viewing_sessions
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_episode_session_count
    FROM viewing_sessions AS viewing_session
    JOIN episodes AS episode
        ON viewing_session.episode_id = episode.episode_id
    JOIN seasons AS season
        ON episode.season_id = season.season_id
    WHERE season.title_id = p_title_id;

    IF v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_film_session_count > 0 OR v_episode_session_count > 0 THEN
        SELECT 'HAS_VIEWING_HISTORY' AS result;
    ELSE
        DELETE FROM titles
        WHERE title_id = p_title_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, TITLE_NOT_FOUND, NOT_A_SERIES, SEASON_NUMBER_TAKEN
CREATE PROCEDURE add_season(
    IN p_title_id INT,
    IN p_season_number INT
)
BEGIN
    DECLARE v_title_type VARCHAR(6);
    DECLARE v_season_count INT;

    SELECT title_type INTO v_title_type
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_season_count
    FROM seasons
    WHERE title_id = p_title_id AND season_number = p_season_number;

    IF v_title_type IS NULL THEN
        SELECT 'TITLE_NOT_FOUND' AS result, NULL AS season_id;
    ELSEIF v_title_type <> 'SERIES' THEN
        SELECT 'NOT_A_SERIES' AS result, NULL AS season_id;
    ELSEIF v_season_count > 0 THEN
        SELECT 'SEASON_NUMBER_TAKEN' AS result, NULL AS season_id;
    ELSE
        INSERT INTO seasons (season_number, title_id)
        VALUES (p_season_number, p_title_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS season_id;
    END IF;
END //

-- Results: OK, SEASON_NOT_FOUND, SEASON_NUMBER_TAKEN
CREATE PROCEDURE update_season(
    IN p_season_id INT,
    IN p_season_number INT
)
BEGIN
    DECLARE v_title_id INT;
    DECLARE v_season_count INT;

    SELECT title_id INTO v_title_id
    FROM seasons
    WHERE season_id = p_season_id;

    SELECT COUNT(*) INTO v_season_count
    FROM seasons
    WHERE title_id = v_title_id AND season_number = p_season_number AND season_id <> p_season_id;

    IF v_title_id IS NULL THEN
        SELECT 'SEASON_NOT_FOUND' AS result;
    ELSEIF v_season_count > 0 THEN
        SELECT 'SEASON_NUMBER_TAKEN' AS result;
    ELSE
        UPDATE seasons
        SET season_number = p_season_number
        WHERE season_id = p_season_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, SEASON_NOT_FOUND, HAS_VIEWING_HISTORY
CREATE PROCEDURE delete_season(
    IN p_season_id INT
)
BEGIN
    DECLARE v_season_count INT;
    DECLARE v_session_count INT;

    SELECT COUNT(*) INTO v_season_count
    FROM seasons
    WHERE season_id = p_season_id;

    SELECT COUNT(*) INTO v_session_count
    FROM viewing_sessions AS viewing_session
    JOIN episodes AS episode
        ON viewing_session.episode_id = episode.episode_id
    WHERE episode.season_id = p_season_id;

    IF v_season_count = 0 THEN
        SELECT 'SEASON_NOT_FOUND' AS result;
    ELSEIF v_session_count > 0 THEN
        SELECT 'HAS_VIEWING_HISTORY' AS result;
    ELSE
        DELETE FROM seasons
        WHERE season_id = p_season_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, SEASON_NOT_FOUND, EPISODE_NUMBER_TAKEN
CREATE PROCEDURE add_episode(
    IN p_season_id INT,
    IN p_episode_number INT,
    IN p_name VARCHAR(200),
    IN p_duration_minutes INT
)
BEGIN
    DECLARE v_season_count INT;
    DECLARE v_episode_count INT;

    SELECT COUNT(*) INTO v_season_count
    FROM seasons
    WHERE season_id = p_season_id;

    SELECT COUNT(*) INTO v_episode_count
    FROM episodes
    WHERE season_id = p_season_id AND episode_number = p_episode_number;

    IF v_season_count = 0 THEN
        SELECT 'SEASON_NOT_FOUND' AS result, NULL AS episode_id;
    ELSEIF v_episode_count > 0 THEN
        SELECT 'EPISODE_NUMBER_TAKEN' AS result, NULL AS episode_id;
    ELSE
        INSERT INTO episodes (episode_number, name, duration_minutes, season_id)
        VALUES (p_episode_number, p_name, p_duration_minutes, p_season_id);

        SELECT 'OK' AS result, LAST_INSERT_ID() AS episode_id;
    END IF;
END //

-- Results: OK, EPISODE_NOT_FOUND, EPISODE_NUMBER_TAKEN
CREATE PROCEDURE update_episode(
    IN p_episode_id INT,
    IN p_episode_number INT,
    IN p_name VARCHAR(200),
    IN p_duration_minutes INT
)
BEGIN
    DECLARE v_season_id INT;
    DECLARE v_episode_count INT;

    SELECT season_id INTO v_season_id
    FROM episodes
    WHERE episode_id = p_episode_id;

    SELECT COUNT(*) INTO v_episode_count
    FROM episodes
    WHERE season_id = v_season_id AND episode_number = p_episode_number AND episode_id <> p_episode_id;

    IF v_season_id IS NULL THEN
        SELECT 'EPISODE_NOT_FOUND' AS result;
    ELSEIF v_episode_count > 0 THEN
        SELECT 'EPISODE_NUMBER_TAKEN' AS result;
    ELSE
        UPDATE episodes
        SET episode_number = p_episode_number,
            name = p_name,
            duration_minutes = p_duration_minutes
        WHERE episode_id = p_episode_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, EPISODE_NOT_FOUND, HAS_VIEWING_HISTORY
CREATE PROCEDURE delete_episode(
    IN p_episode_id INT
)
BEGIN
    DECLARE v_episode_count INT;
    DECLARE v_session_count INT;

    SELECT COUNT(*) INTO v_episode_count
    FROM episodes
    WHERE episode_id = p_episode_id;

    SELECT COUNT(*) INTO v_session_count
    FROM viewing_sessions
    WHERE episode_id = p_episode_id;

    IF v_episode_count = 0 THEN
        SELECT 'EPISODE_NOT_FOUND' AS result;
    ELSEIF v_session_count > 0 THEN
        SELECT 'HAS_VIEWING_HISTORY' AS result;
    ELSE
        DELETE FROM episodes
        WHERE episode_id = p_episode_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, TITLE_NOT_FOUND, UNKNOWN_GENRE, ALREADY_LINKED
CREATE PROCEDURE add_title_genre(
    IN p_title_id INT,
    IN p_genre_id INT
)
BEGIN
    DECLARE v_title_count INT;
    DECLARE v_genre_count INT;
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_title_count
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_genre_count
    FROM genres
    WHERE genre_id = p_genre_id;

    SELECT COUNT(*) INTO v_link_count
    FROM title_genres
    WHERE title_id = p_title_id AND genre_id = p_genre_id;

    IF v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_genre_count = 0 THEN
        SELECT 'UNKNOWN_GENRE' AS result;
    ELSEIF v_link_count > 0 THEN
        SELECT 'ALREADY_LINKED' AS result;
    ELSE
        INSERT INTO title_genres (title_id, genre_id)
        VALUES (p_title_id, p_genre_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, NOT_LINKED
CREATE PROCEDURE remove_title_genre(
    IN p_title_id INT,
    IN p_genre_id INT
)
BEGIN
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_link_count
    FROM title_genres
    WHERE title_id = p_title_id AND genre_id = p_genre_id;

    IF v_link_count = 0 THEN
        SELECT 'NOT_LINKED' AS result;
    ELSE
        DELETE FROM title_genres
        WHERE title_id = p_title_id AND genre_id = p_genre_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, TITLE_NOT_FOUND, UNKNOWN_VIEWING_GUIDELINE, ALREADY_LINKED
CREATE PROCEDURE add_title_viewing_guideline(
    IN p_title_id INT,
    IN p_viewing_guideline_id INT
)
BEGIN
    DECLARE v_title_count INT;
    DECLARE v_guideline_count INT;
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_title_count
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_guideline_count
    FROM viewing_guidelines
    WHERE viewing_guideline_id = p_viewing_guideline_id;

    SELECT COUNT(*) INTO v_link_count
    FROM title_viewing_guidelines
    WHERE title_id = p_title_id AND viewing_guideline_id = p_viewing_guideline_id;

    IF v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_guideline_count = 0 THEN
        SELECT 'UNKNOWN_VIEWING_GUIDELINE' AS result;
    ELSEIF v_link_count > 0 THEN
        SELECT 'ALREADY_LINKED' AS result;
    ELSE
        INSERT INTO title_viewing_guidelines (title_id, viewing_guideline_id)
        VALUES (p_title_id, p_viewing_guideline_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, NOT_LINKED
CREATE PROCEDURE remove_title_viewing_guideline(
    IN p_title_id INT,
    IN p_viewing_guideline_id INT
)
BEGIN
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_link_count
    FROM title_viewing_guidelines
    WHERE title_id = p_title_id AND viewing_guideline_id = p_viewing_guideline_id;

    IF v_link_count = 0 THEN
        SELECT 'NOT_LINKED' AS result;
    ELSE
        DELETE FROM title_viewing_guidelines
        WHERE title_id = p_title_id AND viewing_guideline_id = p_viewing_guideline_id;

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, TITLE_NOT_FOUND, UNKNOWN_QUALITY, ALREADY_LINKED
CREATE PROCEDURE add_title_quality(
    IN p_title_id INT,
    IN p_quality_id INT
)
BEGIN
    DECLARE v_title_count INT;
    DECLARE v_quality_count INT;
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_title_count
    FROM titles
    WHERE title_id = p_title_id;

    SELECT COUNT(*) INTO v_quality_count
    FROM qualities
    WHERE quality_id = p_quality_id;

    SELECT COUNT(*) INTO v_link_count
    FROM title_qualities
    WHERE title_id = p_title_id AND quality_id = p_quality_id;

    IF v_title_count = 0 THEN
        SELECT 'TITLE_NOT_FOUND' AS result;
    ELSEIF v_quality_count = 0 THEN
        SELECT 'UNKNOWN_QUALITY' AS result;
    ELSEIF v_link_count > 0 THEN
        SELECT 'ALREADY_LINKED' AS result;
    ELSE
        INSERT INTO title_qualities (title_id, quality_id)
        VALUES (p_title_id, p_quality_id);

        SELECT 'OK' AS result;
    END IF;
END //

-- Results: OK, NOT_LINKED
CREATE PROCEDURE remove_title_quality(
    IN p_title_id INT,
    IN p_quality_id INT
)
BEGIN
    DECLARE v_link_count INT;

    SELECT COUNT(*) INTO v_link_count
    FROM title_qualities
    WHERE title_id = p_title_id AND quality_id = p_quality_id;

    IF v_link_count = 0 THEN
        SELECT 'NOT_LINKED' AS result;
    ELSE
        DELETE FROM title_qualities
        WHERE title_id = p_title_id AND quality_id = p_quality_id;

        SELECT 'OK' AS result;
    END IF;
END //

DELIMITER ;

-- The API user may only use these views and procedures.
GRANT SELECT ON streamflix.catalogue_seasons TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_episodes TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_title_genres TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_title_viewing_guidelines TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_title_qualities TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_age_classifications TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_genres TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_viewing_guidelines TO 'streamflix_api'@'%';
GRANT SELECT ON streamflix.catalogue_qualities TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_title TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.update_title TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_title TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_season TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.update_season TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_season TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_episode TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.update_episode TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.delete_episode TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_title_genre TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_title_genre TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_title_viewing_guideline TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_title_viewing_guideline TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.add_title_quality TO 'streamflix_api'@'%';
GRANT EXECUTE ON PROCEDURE streamflix.remove_title_quality TO 'streamflix_api'@'%';
