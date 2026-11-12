-- Supabase Seed Data for Roomieo
-- Phase 1: ~30 fake test users across Dehradun, Pune, and Jaipur.
-- All data is completely synthetic and generated for development and testing.

DO $$
DECLARE
    -- Deterministic UUIDs for testing
    u_admin UUID := '00000000-0000-0000-0000-000000000001';
    u_host1 UUID := '00000000-0000-0000-0000-000000000002';
    u_seeker1 UUID := '00000000-0000-0000-0000-000000000003';
    u_seeker2 UUID := '00000000-0000-0000-0000-000000000004';
    u_host2 UUID := '00000000-0000-0000-0000-000000000005';
    u_host_female UUID := '00000000-0000-0000-0000-000000000006';
    u_seeker_female UUID := '00000000-0000-0000-0000-000000000007';
    u_unverified UUID := '00000000-0000-0000-0000-000000000008';
    u_blocked_a UUID := '00000000-0000-0000-0000-000000000009';
    u_blocked_b UUID := '00000000-0000-0000-0000-000000000010';

    l_host1 UUID := '10000000-0000-0000-0000-000000000001';
    l_host2 UUID := '10000000-0000-0000-0000-000000000002';
    l_host_f UUID := '10000000-0000-0000-0000-000000000003';

    m_active UUID := '20000000-0000-0000-0000-000000000001';
BEGIN
    -- 1. Create auth users in auth.users
    -- Admin
    INSERT INTO auth.users (id, instance_id, aud, role, email, encrypted_password, email_confirmed_at, raw_app_meta_data, raw_user_meta_data, created_at, updated_at)
    VALUES (u_admin, '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated', 'admin@roomieo.test', crypt('admin123', gen_salt('bf')), NOW(), '{"provider":"email","providers":["email"],"role":"admin"}', '{"name":"Admin User"}', NOW(), NOW())
    ON CONFLICT (id) DO NOTHING;

    -- Generate ~30 test users
    FOR i IN 2..30 LOOP
        INSERT INTO auth.users (id, instance_id, aud, role, phone, encrypted_password, phone_confirmed_at, raw_app_meta_data, raw_user_meta_data, created_at, updated_at)
        VALUES (
            ('00000000-0000-0000-0000-' || LPAD(i::text, 12, '0'))::UUID,
            '00000000-0000-0000-0000-000000000000',
            'authenticated',
            'authenticated',
            '+919876543' || LPAD(i::text, 3, '0'),
            crypt('testpassword', gen_salt('bf')),
            NOW(),
            '{"provider":"phone","providers":["phone"]}',
            '{}',
            NOW(),
            NOW()
        )
        ON CONFLICT (id) DO NOTHING;
    END LOOP;

    -- 2. Create Profiles
    -- Host 1 (Dehradun, Male, Verified, Veg)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_host1, 'Aarav Sharma', 'male', '2002-05-14', 'student', 'UPES Dehradun', 'Computer science student looking for a chill flatmate in Bidholi.', 5000, 10000, 'veg', 'no', 'no', 'night_owl', 4, 'sometimes', 'ok', 'sometimes', 'host', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Seeker 1 (Dehradun, Male, Verified, Veg - matches Host 1)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_seeker1, 'Rohan Verma', 'male', '2001-08-22', 'student', 'UPES Dehradun', '3rd year design student. Quiet, neat, non-smoker.', 6000, 9000, 'veg', 'no', 'no', 'flexible', 4, 'sometimes', 'ok', 'rarely', 'seeker', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Seeker 2 (Dehradun, Male, Verified, Non-veg)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_seeker2, 'Kabir Mehta', 'male', '2000-11-03', 'working', 'Graphic Era University', 'Software dev working remotely. Love coffee and board games.', 8000, 15000, 'non_veg', 'occasionally', 'occasionally', 'night_owl', 3, 'often', 'have', 'often', 'seeker', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Host 2 (Pune, Male, Verified)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_host2, 'Aditya Joshi', 'male', '1999-03-12', 'working', 'TCS Hinjewadi', 'Looking for a flatmate in Wakad. 2BHK fully furnished.', 10000, 15000, 'eggetarian', 'no', 'occasionally', 'early_bird', 4, 'sometimes', 'no', 'sometimes', 'host', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Host Female (Dehradun, Girls-only, Verified)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_host_female, 'Ananya Roy', 'female', '2002-09-19', 'student', 'DIT University', '2BHK on Rajpur Road. Looking for a friendly female flatmate.', 7000, 12000, 'veg', 'no', 'no', 'early_bird', 5, 'never', 'no', 'sometimes', 'host', TRUE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Seeker Female (Dehradun, Girls-only, Verified)
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_seeker_female, 'Pooja Iyer', 'female', '2001-12-05', 'working', 'Wipro Dehradun', 'Quiet analyst looking for safe girls-only flat near Rajpur.', 6000, 10000, 'veg', 'no', 'no', 'flexible', 4, 'never', 'no', 'rarely', 'seeker', TRUE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Unverified user
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_unverified, 'Vikram Singh', 'male', '2003-01-15', 'student', 'UPES', 'Just joined college, need a room.', 4000, 8000, 'non_veg', 'no', 'no', 'flexible', 3, 'sometimes', 'ok', 'rarely', 'seeker', FALSE, 'unverified')
    ON CONFLICT (id) DO NOTHING;

    -- Blocked pair users
    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_blocked_a, 'Dev Patel', 'male', '2000-04-10', 'working', 'Cognizant Pune', 'Marketing analyst in Viman Nagar.', 8000, 14000, 'non_veg', 'occasionally', 'yes', 'night_owl', 3, 'often', 'ok', 'rarely', 'seeker', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    INSERT INTO profiles (id, display_name, gender, birth_date, occupation_type, college_or_company, bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type, cleanliness, guests, pets, cooking, active_role, girls_only, verification_status)
    VALUES (u_blocked_b, 'Siddharth Rao', 'male', '1998-07-25', 'working', 'Infosys Pune', 'Host in Viman Nagar.', 9000, 16000, 'non_veg', 'no', 'no', 'early_bird', 4, 'sometimes', 'no', 'sometimes', 'host', FALSE, 'approved')
    ON CONFLICT (id) DO NOTHING;

    -- Populate remaining ~20 profiles across cities
    FOR i IN 11..30 LOOP
        INSERT INTO profiles (
            id, display_name, gender, birth_date, occupation_type, college_or_company,
            bio, budget_min, budget_max, food_pref, smoking, drinking, sleep_type,
            cleanliness, guests, pets, cooking, active_role, girls_only, verification_status
        )
        VALUES (
            ('00000000-0000-0000-0000-' || LPAD(i::text, 12, '0'))::UUID,
            CASE WHEN i % 2 = 0 THEN 'Test Host ' || i ELSE 'Test Seeker ' || i END,
            CASE WHEN i % 3 = 0 THEN 'female'::gender WHEN i % 3 = 1 THEN 'male'::gender ELSE 'non_binary'::gender END,
            '2000-01-01'::DATE + (i * 20),
            CASE WHEN i % 2 = 0 THEN 'working' ELSE 'student' END,
            CASE WHEN i % 3 = 0 THEN 'Symbiosis Pune' WHEN i % 3 = 1 THEN 'UPES Dehradun' ELSE 'MNIT Jaipur' END,
            'Synthetic test profile #' || i || ' for Roomieo test suite.',
            5000 + (i * 200),
            10000 + (i * 300),
            CASE WHEN i % 4 = 0 THEN 'veg'::food_pref WHEN i % 4 = 1 THEN 'non_veg'::food_pref WHEN i % 4 = 2 THEN 'jain'::food_pref ELSE 'eggetarian'::food_pref END,
            CASE WHEN i % 3 = 0 THEN 'no'::smoking_drinking ELSE 'occasionally'::smoking_drinking END,
            'no'::smoking_drinking,
            'flexible'::sleep_type,
            3 + (i % 3),
            'sometimes'::guest_policy,
            'ok'::pets_pref,
            'sometimes'::cooking_pref,
            CASE WHEN i % 2 = 0 THEN 'host'::active_role ELSE 'seeker'::active_role END,
            (i % 5 = 0),
            CASE WHEN i % 4 = 0 THEN 'pending'::verification_status WHEN i % 7 = 0 THEN 'unverified'::verification_status ELSE 'approved'::verification_status END
        )
        ON CONFLICT (id) DO NOTHING;
    END LOOP;

    -- 3. Preferences for key users
    INSERT INTO preferences (user_id, city, areas, pref_gender, budget_min, budget_max, duration_type, food_dealbreaker, smoking_dealbreaker, girls_only)
    VALUES
        (u_seeker1, 'Dehradun', ARRAY['Bidholi', 'Kandoli'], 'male', 5000, 10000, 'long_term', TRUE, TRUE, FALSE),
        (u_seeker2, 'Dehradun', ARRAY['Rajpur Road'], 'any', 8000, 15000, 'long_term', FALSE, FALSE, FALSE),
        (u_seeker_female, 'Dehradun', ARRAY['Rajpur Road'], 'female', 6000, 12000, 'long_term', FALSE, FALSE, TRUE),
        (u_blocked_a, 'Pune', ARRAY['Viman Nagar'], 'any', 8000, 14000, 'long_term', FALSE, FALSE, FALSE)
    ON CONFLICT (user_id) DO NOTHING;

    -- 4. Listings
    -- Host 1 Listing (Dehradun)
    INSERT INTO listings (id, host_id, city, area, rent_total, rent_share, deposit, duration_type, duration_months, amenities, bachelors_allowed, mixed_gender_allowed, nonveg_cooking_allowed, preferred_flatmate_gender, description, is_active)
    VALUES (l_host1, u_host1, 'Dehradun', 'Bidholi', 16000, 8000, 8000, 'long_term', NULL, ARRAY['WiFi', 'Geyser', 'Washing Machine', 'Power Backup'], TRUE, FALSE, FALSE, 'male', 'Spacious 2BHK flat 5 mins from UPES Bidholi gate. Peaceful locality.', TRUE)
    ON CONFLICT (id) DO NOTHING;

    -- Host 2 Listing (Pune)
    INSERT INTO listings (id, host_id, city, area, rent_total, rent_share, deposit, duration_type, duration_months, amenities, bachelors_allowed, mixed_gender_allowed, nonveg_cooking_allowed, preferred_flatmate_gender, description, is_active)
    VALUES (l_host2, u_host2, 'Pune', 'Wakad', 24000, 12000, 24000, 'long_term', NULL, ARRAY['WiFi', 'AC', 'Gym', 'Swimming Pool'], TRUE, TRUE, TRUE, 'any', 'Gated society in Wakad near Hinjewadi IT park.', TRUE)
    ON CONFLICT (id) DO NOTHING;

    -- Host Female Listing (Girls-only)
    INSERT INTO listings (id, host_id, city, area, rent_total, rent_share, deposit, duration_type, duration_months, amenities, bachelors_allowed, mixed_gender_allowed, nonveg_cooking_allowed, preferred_flatmate_gender, description, is_active)
    VALUES (l_host_f, u_host_female, 'Dehradun', 'Rajpur Road', 18000, 9000, 9000, 'long_term', NULL, ARRAY['WiFi', 'Security 24/7', 'Kitchen', 'Balcony'], TRUE, FALSE, FALSE, 'female', 'Safe gated apartment on Rajpur road for female students or working women.', TRUE)
    ON CONFLICT (id) DO NOTHING;

    -- 5. Swipes & Mutual Match (Host 1 and Seeker 1)
    INSERT INTO swipes (from_user, to_user, listing_id, direction)
    VALUES
        (u_host1, u_seeker1, l_host1, 'like'),
        (u_seeker1, u_host1, l_host1, 'like')
    ON CONFLICT (from_user, to_user, listing_id) DO NOTHING;

    -- Ordered match pair: u_host1 ('...0002') < u_seeker1 ('...0003')
    INSERT INTO matches (id, user_a, user_b, listing_id, status)
    VALUES (m_active, u_host1, u_seeker1, l_host1, 'active')
    ON CONFLICT (user_a, user_b) DO NOTHING;

    -- Messages between matched pair
    INSERT INTO messages (match_id, sender_id, body, created_at)
    VALUES
        (m_active, u_seeker1, 'Hey Aarav! Saw your flat listing near UPES Bidholi. Is it still available?', NOW() - INTERVAL '2 hours'),
        (m_active, u_host1, 'Hey Rohan, yes it is! What year are you in?', NOW() - INTERVAL '1 hour 45 minutes'),
        (m_active, u_seeker1, '3rd year B.Tech. I study quietly and do not smoke.', NOW() - INTERVAL '1 hour 30 minutes')
    ON CONFLICT (id) DO NOTHING;

    -- 6. Block record between blocked_a and blocked_b
    INSERT INTO blocks (blocker_id, blocked_id)
    VALUES (u_blocked_a, u_blocked_b)
    ON CONFLICT (blocker_id, blocked_id) DO NOTHING;

    -- 7. Report record
    INSERT INTO reports (reporter_id, target_id, reason, details)
    VALUES (u_seeker2, u_unverified, 'spam', 'Sending spam links in profile bio.')
    ON CONFLICT (id) DO NOTHING;

    -- 8. Consents
    INSERT INTO consents (user_id, type, version)
    VALUES
        (u_host1, 'terms', '1.0'),
        (u_host1, 'privacy', '1.0'),
        (u_host1, 'age_18', '1.0'),
        (u_seeker1, 'terms', '1.0'),
        (u_seeker1, 'privacy', '1.0'),
        (u_seeker1, 'age_18', '1.0')
    ON CONFLICT (user_id, type, version) DO NOTHING;

    -- 9. Verification Record
    INSERT INTO verifications (user_id, type, value, status, reviewed_by, reviewed_at, delete_after)
    VALUES
        (u_host1, 'college_id', 'docs/aarav_upes_id.jpg', 'approved', u_admin, NOW(), NOW() + INTERVAL '30 days'),
        (u_seeker1, 'college_id', 'docs/rohan_upes_id.jpg', 'approved', u_admin, NOW(), NOW() + INTERVAL '30 days'),
        (u_unverified, 'college_id', 'docs/vikram_id.jpg', 'pending', NULL, NULL, NULL)
    ON CONFLICT (id) DO NOTHING;

END $$;
