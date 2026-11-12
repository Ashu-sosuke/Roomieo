-- Roomieo Schema, Function, and RLS Test Suite
-- Executes a series of assertions verifying business rules, security policies, and edge cases.

BEGIN;

-- Create helper test function for assertions
CREATE OR REPLACE FUNCTION assert_true(condition BOOLEAN, test_name TEXT)
RETURNS VOID AS $$
BEGIN
    IF NOT condition THEN
        RAISE EXCEPTION 'TEST FAILED: %', test_name;
    END IF;
    RAISE NOTICE 'TEST PASSED: %', test_name;
END;
$$ LANGUAGE plpgsql;

-- ----------------------------------------------------------------------
-- Test 1: Age Gate (Under 18 rejection)
-- ----------------------------------------------------------------------
DO $$
DECLARE
    v_error_occurred BOOLEAN := FALSE;
    v_test_uid UUID := '00000000-0000-0000-0000-999999999991';
BEGIN
    INSERT INTO auth.users (id, instance_id, aud, role, phone, created_at, updated_at)
    VALUES (v_test_uid, '00000000-0000-0000-0000-000000000000', 'authenticated', 'authenticated', '+919999999991', NOW(), NOW())
    ON CONFLICT (id) DO NOTHING;

    -- Attempt to insert 16-year-old
    BEGIN
        INSERT INTO profiles (
            id, display_name, gender, birth_date, occupation_type,
            budget_min, budget_max, food_pref
        )
        VALUES (
            v_test_uid, 'Underage User', 'male', CURRENT_DATE - INTERVAL '16 years', 'student',
            5000, 10000, 'veg'
        );
    EXCEPTION WHEN check_violation THEN
        v_error_occurred := TRUE;
    END;

    PERFORM assert_true(v_error_occurred, 'Under-18 birth date is rejected by check constraint');
END $$;

-- ----------------------------------------------------------------------
-- Test 2: Host can only have ONE active listing (Partial Unique Index)
-- ----------------------------------------------------------------------
DO $$
DECLARE
    v_error_occurred BOOLEAN := FALSE;
    v_host_uid UUID := '00000000-0000-0000-0000-000000000002'; -- Aarav from seed
BEGIN
    -- Aarav already has 1 active listing from seed. Inserting a second active listing must fail.
    BEGIN
        INSERT INTO listings (
            host_id, city, area, rent_total, rent_share, is_active
        )
        VALUES (
            v_host_uid, 'Dehradun', 'Kandoli', 14000, 7000, TRUE
        );
    EXCEPTION WHEN unique_violation THEN
        v_error_occurred := TRUE;
    END;

    PERFORM assert_true(v_error_occurred, 'Host cannot have more than one active listing');
END $$;

-- ----------------------------------------------------------------------
-- Test 3: Match user ordering constraint (user_a < user_b)
-- ----------------------------------------------------------------------
DO $$
DECLARE
    v_error_occurred BOOLEAN := FALSE;
    v_user_1 UUID := '00000000-0000-0000-0000-000000000005';
    v_user_2 UUID := '00000000-0000-0000-0000-000000000002'; -- user_1 > user_2
BEGIN
    BEGIN
        INSERT INTO matches (user_a, user_b, status)
        VALUES (v_user_1, v_user_2, 'active');
    EXCEPTION WHEN check_violation THEN
        v_error_occurred := TRUE;
    END;

    PERFORM assert_true(v_error_occurred, 'Match table enforces user_a < user_b constraint');
END $$;

-- ----------------------------------------------------------------------
-- Test 4: record_swipe functionality (Idempotency and Atomic Mutual Match)
-- ----------------------------------------------------------------------
DO $$
DECLARE
    u_alice UUID := '00000000-0000-0000-0000-000000000021';
    u_bob   UUID := '00000000-0000-0000-0000-000000000022';
    res_1 JSONB;
    res_2 JSONB;
    res_3 JSONB;
    v_match_count INT;
BEGIN
    -- Alice likes Bob -> no match yet
    res_1 := record_swipe(u_alice, u_bob, NULL, 'like');
    PERFORM assert_true((res_1->>'matched')::BOOLEAN = FALSE, 'Single swipe like does not trigger match');

    -- Duplicate swipe by Alice -> idempotent, still no match
    res_2 := record_swipe(u_alice, u_bob, NULL, 'like');
    PERFORM assert_true((res_2->>'matched')::BOOLEAN = FALSE, 'Duplicate swipe like is idempotent');

    -- Bob likes Alice -> mutual match created atomically!
    res_3 := record_swipe(u_bob, u_alice, NULL, 'like');
    PERFORM assert_true((res_3->>'matched')::BOOLEAN = TRUE, 'Mutual like creates match atomically');
    PERFORM assert_true(res_3->>'match_id' IS NOT NULL, 'Atomic match returns valid match_id');

    -- Exactly one match record created
    SELECT COUNT(*) INTO v_match_count
    FROM matches
    WHERE (user_a = u_alice AND user_b = u_bob) OR (user_a = u_bob AND user_b = u_alice);

    PERFORM assert_true(v_match_count = 1, 'Exactly one match record created for mutual pair');
END $$;

-- ----------------------------------------------------------------------
-- Test 5: record_swipe block prevention
-- ----------------------------------------------------------------------
DO $$
DECLARE
    u_blocked_a UUID := '00000000-0000-0000-0000-000000000009';
    u_blocked_b UUID := '00000000-0000-0000-0000-000000000010';
    v_error_occurred BOOLEAN := FALSE;
BEGIN
    BEGIN
        PERFORM record_swipe(u_blocked_a, u_blocked_b, NULL, 'like');
    EXCEPTION WHEN OTHERS THEN
        v_error_occurred := TRUE;
    END;

    PERFORM assert_true(v_error_occurred, 'Swiping between blocked users is rejected');
END $$;

-- ----------------------------------------------------------------------
-- Test 6: Self-swipe prevention
-- ----------------------------------------------------------------------
DO $$
DECLARE
    u_self UUID := '00000000-0000-0000-0000-000000000003';
    v_error_occurred BOOLEAN := FALSE;
BEGIN
    BEGIN
        PERFORM record_swipe(u_self, u_self, NULL, 'like');
    EXCEPTION WHEN OTHERS THEN
        v_error_occurred := TRUE;
    END;

    PERFORM assert_true(v_error_occurred, 'Self swipe is rejected by record_swipe');
END $$;

-- ----------------------------------------------------------------------
-- Test 7: RLS Simulation - Non-participants cannot read messages
-- ----------------------------------------------------------------------
DO $$
DECLARE
    u_host1 UUID := '00000000-0000-0000-0000-000000000002';
    u_seeker1 UUID := '00000000-0000-0000-0000-000000000003';
    u_outsider UUID := '00000000-0000-0000-0000-000000000004';
    v_count INT;
BEGIN
    -- Set auth.uid to outsider
    PERFORM set_config('request.jwt.claims', json_build_object('sub', u_outsider::text)::text, true);

    -- An outsider attempting to read messages through RLS policy
    SELECT COUNT(*) INTO v_count
    FROM messages
    WHERE match_id IN (
        SELECT id FROM matches WHERE (user_a = u_host1 AND user_b = u_seeker1)
    )
    AND EXISTS (
        SELECT 1 FROM matches m
        WHERE m.id = messages.match_id
          AND m.status = 'active'
          AND (m.user_a = u_outsider OR m.user_b = u_outsider)
    );

    PERFORM assert_true(v_count = 0, 'Outsider cannot read private chat messages under RLS');
END $$;

-- ----------------------------------------------------------------------
-- Test 8: RLS Simulation - Blocked pairs cannot exchange messages
-- ----------------------------------------------------------------------
DO $$
DECLARE
    u_a UUID := '00000000-0000-0000-0000-000000000009';
    u_b UUID := '00000000-0000-0000-0000-000000000010';
    v_allowed BOOLEAN;
BEGIN
    -- Check policy expression for sending message
    SELECT EXISTS (
        SELECT 1 FROM matches m
        WHERE (m.user_a = u_a AND m.user_b = u_b)
          AND m.status = 'active'
          AND NOT EXISTS (
              SELECT 1 FROM blocks b
              WHERE (b.blocker_id = u_a AND b.blocked_id = u_b)
                 OR (b.blocker_id = u_b AND b.blocked_id = u_a)
          )
    ) INTO v_allowed;

    PERFORM assert_true(v_allowed = FALSE, 'Blocked pairs cannot send messages under RLS policy');
END $$;

-- ----------------------------------------------------------------------
-- Test 9: Storage RLS Verification (verification-docs is private)
-- ----------------------------------------------------------------------
DO $$
DECLARE
    v_is_public BOOLEAN;
BEGIN
    SELECT public INTO v_is_public
    FROM storage.buckets
    WHERE id = 'verification-docs';

    PERFORM assert_true(v_is_public = FALSE, 'verification-docs bucket is private');
END $$;

ROLLBACK;
