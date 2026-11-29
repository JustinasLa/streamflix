START TRANSACTION;

INSERT INTO age_classifications (age_classification_id, minimum_age)
VALUES (1, 9), (2, 12), (3, 18);

INSERT INTO accounts (account_id, email)
VALUES (1, 'catalogue@example.test');

INSERT INTO profiles (profile_id, display_name, account_id, age_classification_id)
VALUES (1, 'Demo profile', 1, 2);

INSERT INTO titles (title_id, name, title_type, age_classification_id)
VALUES
    (1, 'The Clockwork Garden', 'FILM', 1),
    (2, 'Midnight Dispatch', 'SERIES', 3);

COMMIT;
