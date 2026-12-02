CREATE OR REPLACE SQL SECURITY DEFINER VIEW catalogue_titles AS
SELECT
    title.title_id,
    title.name,
    title.title_type,
    classification.minimum_age,
    title.age_classification_id,
    title.duration_minutes,
    title.tvmaze_id
FROM titles AS title
JOIN age_classifications AS classification
    ON title.age_classification_id = classification.age_classification_id;

CREATE USER IF NOT EXISTS 'streamflix_api'@'%' IDENTIFIED BY 'streamflix-api-local';
GRANT SELECT ON streamflix.catalogue_titles TO 'streamflix_api'@'%';
