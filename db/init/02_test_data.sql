
START TRANSACTION;

INSERT INTO age_classifications (age_classification_id, minimum_age)
VALUES (1, 9), (2, 12), (3, 18), (4, 0), (5, 16);

INSERT INTO genres (genre_id, name)
VALUES (1, 'Drama'), (2, 'Comedy'), (3, 'Science fiction'), (4, 'Documentary'), (5, 'Animation'), (6, 'Thriller');

INSERT INTO viewing_guidelines (viewing_guideline_id, name)
VALUES (1, 'Violence'), (2, 'Fear'), (3, 'Coarse language'), (4, 'Discrimination'), (5, 'Drug and alcohol abuse'), (6, 'Sex');

INSERT INTO qualities (quality_id, name, quality_rank)
VALUES (1, 'SD', 1), (2, 'HD', 2), (3, 'UHD', 3);

INSERT INTO subscription_types (subscription_type_id, name, monthly_price, max_quality_id)
VALUES (1, 'SD', 7.99, 1), (2, 'HD', 11.99, 2), (3, 'UHD', 15.99, 3);

-- Test accounts. Every test account has the password "StreamFlix-test-1"
INSERT INTO accounts
    (account_id, email, password_hash, api_role, verified_at, failed_login_attempts, locked_until, is_active, created_at)
VALUES
    (1, 'user@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', '2026-08-02 10:05:00', 0, NULL, TRUE, '2026-08-02 10:00:00'),

    (2, 'manager@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'CONTENT_MANAGER', '2026-05-14 09:05:00', 0, NULL, TRUE, '2026-05-14 09:00:00'),

    (3, 'unverified@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NULL, 0, NULL, TRUE, '2026-11-29 18:00:00'),

    (4, 'locked@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', '2026-10-31 12:05:00', 0, NOW() + INTERVAL 1 DAY, TRUE, '2026-10-31 12:00:00'),

    (5, 'deactivated@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', '2026-08-27 15:05:00', 0, NULL, FALSE, '2026-08-27 15:00:00'),

    (6, 'family@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', '2026-10-06 19:05:00', 0, NULL, TRUE, '2026-10-06 19:00:00'),

    (7, 'invited@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', '2026-11-05 20:05:00', 0, NULL, TRUE, '2026-11-05 20:00:00'),

    (8, 'trial@streamflix.test', '$2b$10$FDn6YwB0tzYLSgTS5KY7v.esAMXMoveamKufLWlS6bMMwocS5/FoC',
        'USER', NOW() - INTERVAL 2 DAY, 0, NULL, TRUE, NOW() - INTERVAL 2 DAY);


INSERT INTO account_tokens (account_token_id, token_hash, purpose, expires_at, used_at, created_at, account_id)
VALUES
    (1, '82919d9f3f608a267e8d2d87c494544e0e91c78fbb6bdd11ebff0654c1c5ef47', 'VERIFY_EMAIL',
        NOW() + INTERVAL 1 DAY, NULL, NOW(), 3),

    (2, 'b45cf50e489b21fa774201689f76ad6dc330dd12d3e8c4a447af1e6e0458eef3', 'RESET_PASSWORD',
        NOW() + INTERVAL 1 HOUR, NULL, NOW(), 1),

    (3, '0aaefd860f1fd2376e4be974956f74145f00f22b8129b750841a4e540e442786', 'RESET_PASSWORD',
        '2026-11-02 10:00:00', NULL, '2026-11-01 10:00:00', 1);

-- Profiles: account 6 is a family with an adult, a teenager and a child.
INSERT INTO profiles (profile_id, display_name, account_id, age_classification_id, image_url)
VALUES
    (1, 'Demo profile', 1, 2, NULL),
    (2, 'Alex', 1, 3, 'https://images.streamflix.test/profiles/alex.png'),
    (3, 'Parent', 6, 3, NULL),
    (4, 'Teen', 6, 2, NULL),
    (5, 'Kid', 6, 4, 'https://images.streamflix.test/profiles/kid.png'),
    (6, 'Invited viewer', 7, 3, NULL),
    (7, 'Trial viewer', 8, 3, NULL);

-- Catalogue. Breaking Bad is a real TVmaze show (id 169), so the TVmaze integration has a match.
INSERT INTO titles (title_id, name, title_type, age_classification_id, duration_minutes, tvmaze_id)
VALUES
    (1, 'The Clockwork Garden', 'FILM', 1, 104, NULL),
    (2, 'Midnight Dispatch', 'SERIES', 3, NULL, NULL),
    (3, 'Paper Planets', 'FILM', 4, 88, NULL),
    (4, 'The Long Thaw', 'FILM', 5, 121, NULL),
    (5, 'Kitchen Table', 'SERIES', 2, NULL, NULL),
    (6, 'Deep Field', 'FILM', 4, 95, NULL),
    (7, 'Breaking Bad', 'SERIES', 5, NULL, 169);

INSERT INTO seasons (season_id, season_number, title_id)
VALUES (1, 1, 2), (2, 2, 2), (3, 1, 5), (4, 1, 7);

INSERT INTO episodes (episode_id, episode_number, name, duration_minutes, season_id)
VALUES
    (1, 1, 'The Night Desk', 45, 1),
    (2, 2, 'Static', 47, 1),
    (3, 3, 'Last Call', 44, 1),
    (4, 1, 'Return Address', 46, 2),
    (5, 1, 'Pilot', 24, 3),
    (6, 2, 'Second Helpings', 23, 3),
    (7, 1, 'Pilot', 60, 4),
    (8, 2, 'Cat''s in the Bag...', 60, 4),
    (9, 3, '...and the Bag''s in the River', 60, 4);

INSERT INTO title_genres (title_id, genre_id)
VALUES (1, 3), (1, 1), (2, 6), (2, 1), (3, 5), (3, 2), (4, 6), (5, 2), (6, 4), (7, 1), (7, 6);

-- Paper Planets (3) and Deep Field (6) have no viewing guidelines.
INSERT INTO title_viewing_guidelines (title_id, viewing_guideline_id)
VALUES (1, 2), (2, 1), (2, 3), (4, 1), (4, 2), (5, 3), (7, 1), (7, 3), (7, 5);

-- Not every title supports every quality: The Long Thaw (4) has no SD, Kitchen Table (5) is SD only.
INSERT INTO title_qualities (title_id, quality_id)
VALUES (1, 1), (1, 2), (1, 3), (2, 1), (2, 2), (3, 1), (3, 2), (3, 3), (4, 2), (4, 3), (5, 1), (6, 1), (6, 2), (6, 3), (7, 1), (7, 2);

-- Preferences: profiles 1, 6 and 7 have none.
INSERT INTO profile_preferences (profile_id, preferred_title_type, minimum_age_classification_id, maximum_age_classification_id)
VALUES
    (2, NULL, NULL, NULL),
    (3, 'SERIES', 2, NULL),
    (4, 'FILM', NULL, NULL),
    (5, NULL, NULL, 1);

INSERT INTO preference_genres (profile_id, genre_id)
VALUES (2, 1), (2, 6), (3, 2), (5, 5);

INSERT INTO preference_guideline_filters (profile_id, viewing_guideline_id)
VALUES (4, 2), (5, 1), (5, 2);

-- Watch lists contain only titles that are not fully watched yet.
INSERT INTO watch_list_items (profile_id, title_id, added_at)
VALUES
    (1, 3, '2026-11-25 19:00:00'),
    (1, 5, '2026-11-26 19:00:00'),
    (2, 4, '2026-11-24 21:00:00'),
    (2, 7, '2026-11-28 22:00:00'),
    (3, 6, '2026-11-29 20:00:00');

-- Viewing sessions: a finished film, a film paused halfway, and a series watched episode by episode.
INSERT INTO viewing_sessions
    (viewing_session_id, started_at, watched_seconds, last_position_seconds, is_completed, auto_continued, profile_id, title_id, episode_id)
VALUES
    (1, '2026-11-20 20:00:00', 6240, 6240, TRUE, FALSE, 1, 1, NULL),
    (2, '2026-11-27 21:00:00', 2700, 2700, FALSE, FALSE, 2, 4, NULL),
    (3, '2026-11-28 20:00:00', 2700, 2700, TRUE, FALSE, 2, NULL, 1),
    (4, '2026-11-28 20:45:00', 2820, 2820, TRUE, TRUE, 2, NULL, 2),
    (5, '2026-11-28 21:33:00', 1200, 1200, FALSE, TRUE, 2, NULL, 3),
    (6, '2026-11-23 18:00:00', 1440, 1440, TRUE, FALSE, 3, NULL, 5),
    (7, '2026-11-29 22:00:00', 900, 900, FALSE, FALSE, 6, NULL, 7);

-- Subscriptions: account 1 upgraded from SD to HD.
-- Account 5 still has HD but its payments failed.
-- Accounts 2, 3, 4 and 8 have no subscription (account 8 is in its 7-day trial).
INSERT INTO subscriptions (subscription_id, start_date, end_date, account_id, subscription_type_id)
VALUES
    (1, '2026-08-02', '2026-09-30', 1, 1),
    (2, '2026-10-01', NULL, 1, 2),
    (3, '2026-10-11', NULL, 6, 3),
    (4, '2026-11-10', NULL, 7, 1),
    (5, '2026-09-01', NULL, 5, 2);

-- Payments: accounts 1 and 7 get the 20% invitation discount.
-- Account 5 has two failed payments.
INSERT INTO payments (payment_id, payment_date, amount, discount_amount, status, subscription_id)
VALUES
    (1, '2026-08-02', 7.99, 0.00, 'PAID', 1),
    (2, '2026-09-02', 7.99, 0.00, 'PAID', 1),
    (3, '2026-10-01', 11.99, 0.00, 'PAID', 2),
    (4, '2026-11-01', 11.99, 0.00, 'PAID', 2),
    (5, '2026-12-01', 9.59, 2.40, 'OPEN', 2),
    (6, '2026-10-11', 15.99, 0.00, 'PAID', 3),
    (7, '2026-11-11', 15.99, 0.00, 'PAID', 3),
    (8, '2026-11-10', 6.39, 1.60, 'PAID', 4),
    (9, '2026-09-01', 11.99, 0.00, 'PAID', 5),
    (10, '2026-10-01', 11.99, 0.00, 'FAILED', 5),
    (11, '2026-11-01', 11.99, 0.00, 'FAILED', 5);

-- Invitations.
INSERT INTO invitations
    (invitation_id, token_hash, status, discount_percentage, discount_starts_on, discount_ends_on, created_at, inviter_account_id, invitee_account_id)
VALUES
    (1, '4372115d18b6bf4a79845e960a4db29f540ac8e1238add415dd65ab3d1227848', 'ACCEPTED', 20,
        '2026-11-10', '2027-02-10', '2026-11-04 18:00:00', 1, 7),

    (2, 'ec8400d1b94952530a5814f78b2bad22afa6ef23b83452f6d113c46301e5966c', 'PENDING', 20,
        NULL, NULL, '2026-11-28 12:00:00', 6, NULL),
        
    (3, 'bdb0d55e39820fc2eb01837b68887136ca21a7f5a10e6c55d5d1a5eb528ea0e6', 'EXPIRED', 20,
        NULL, NULL, '2026-10-01 09:00:00', 1, NULL);

COMMIT;
