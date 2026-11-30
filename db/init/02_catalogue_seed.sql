START TRANSACTION;

INSERT INTO age_classifications (age_classification_id, minimum_age)
VALUES (1, 9), (2, 12), (3, 18);

-- Test accounts. Every test account has the password "StreamFlix-test-1"
INSERT INTO accounts
    (account_id, email, password_hash, api_role, verified_at, failed_login_attempts, locked_until, is_active)
VALUES
    (1, 'user@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NOW() - INTERVAL 30 DAY, 0, NULL, TRUE),
    (2, 'manager@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'CONTENT_MANAGER', NOW() - INTERVAL 30 DAY, 0, NULL, TRUE),
    (3, 'unverified@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NULL, 0, NULL, TRUE),
    (4, 'locked@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NOW() - INTERVAL 30 DAY, 0, NOW() + INTERVAL 1 DAY, TRUE),
    (5, 'deactivated@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NOW() - INTERVAL 30 DAY, 0, NULL, FALSE);


INSERT INTO account_tokens (account_token_id, token_hash, purpose, expires_at, used_at, created_at, account_id)
VALUES
    (1, '82919d9f3f608a267e8d2d87c494544e0e91c78fbb6bdd11ebff0654c1c5ef47', 'VERIFY_EMAIL',
        NOW() + INTERVAL 1 DAY, NULL, NOW(), 3),
    (2, 'b45cf50e489b21fa774201689f76ad6dc330dd12d3e8c4a447af1e6e0458eef3', 'RESET_PASSWORD',
        NOW() + INTERVAL 1 HOUR, NULL, NOW(), 1),
    (3, '0aaefd860f1fd2376e4be974956f74145f00f22b8129b750841a4e540e442786', 'RESET_PASSWORD',
        NOW() - INTERVAL 1 DAY, NULL, NOW() - INTERVAL 2 DAY, 1);

INSERT INTO profiles (profile_id, display_name, account_id, age_classification_id)
VALUES (1, 'Demo profile', 1, 2);

INSERT INTO titles (title_id, name, title_type, age_classification_id)
VALUES
    (1, 'The Clockwork Garden', 'FILM', 1),
    (2, 'Midnight Dispatch', 'SERIES', 3);

COMMIT;
