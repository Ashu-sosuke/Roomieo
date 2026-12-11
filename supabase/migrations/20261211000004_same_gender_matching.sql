-- Migration: 20261211000004_same_gender_matching.sql
-- Description: Enforce strict same-gender matching (male->male, female->female) in record_swipe.

CREATE OR REPLACE FUNCTION record_swipe(
    p_from_user UUID,
    p_to_user UUID,
    p_listing_id UUID,
    p_direction swipe_direction
)
RETURNS JSONB AS $$
DECLARE
    v_is_blocked BOOLEAN;
    v_from_gender gender;
    v_to_gender gender;
    v_has_reverse_like BOOLEAN;
    v_user_a UUID;
    v_user_b UUID;
    v_match_id UUID;
BEGIN
    IF p_from_user = p_to_user THEN
        RAISE EXCEPTION 'Cannot swipe self';
    END IF;

    SELECT gender INTO v_from_gender FROM profiles WHERE id = p_from_user;
    SELECT gender INTO v_to_gender FROM profiles WHERE id = p_to_user;

    IF v_from_gender IS NULL OR v_to_gender IS NULL THEN
        RAISE EXCEPTION 'Profile not found';
    END IF;

    -- Enforce strict same-gender matching for male and female users (D-032)
    IF v_from_gender NOT IN ('male', 'female') THEN
        RAISE EXCEPTION 'Matching eligibility pending policy confirmation';
    END IF;

    IF v_from_gender != v_to_gender THEN
        RAISE EXCEPTION 'Same-gender flatmate matching only';
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM blocks
        WHERE (blocker_id = p_from_user AND blocked_id = p_to_user)
           OR (blocker_id = p_to_user AND blocked_id = p_from_user)
    ) INTO v_is_blocked;

    IF v_is_blocked THEN
        RAISE EXCEPTION 'Action not allowed between blocked users';
    END IF;

    INSERT INTO swipes (from_user, to_user, listing_id, direction, created_at)
    VALUES (p_from_user, p_to_user, p_listing_id, p_direction, NOW())
    ON CONFLICT (from_user, to_user, listing_id)
    DO UPDATE SET direction = EXCLUDED.direction;

    IF p_direction = 'skip' THEN
        RETURN jsonb_build_object('matched', FALSE, 'match_id', NULL);
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM swipes
        WHERE from_user = p_to_user
          AND to_user = p_from_user
          AND direction = 'like'
    ) INTO v_has_reverse_like;

    IF v_has_reverse_like THEN
        IF p_from_user < p_to_user THEN
            v_user_a := p_from_user;
            v_user_b := p_to_user;
        ELSE
            v_user_a := p_to_user;
            v_user_b := p_from_user;
        END IF;

        INSERT INTO matches (user_a, user_b, listing_id, status, created_at, updated_at)
        VALUES (v_user_a, v_user_b, p_listing_id, 'active', NOW(), NOW())
        ON CONFLICT (user_a, user_b)
        DO UPDATE SET status = 'active', listing_id = COALESCE(EXCLUDED.listing_id, matches.listing_id), updated_at = NOW()
        RETURNING id INTO v_match_id;

        RETURN jsonb_build_object('matched', TRUE, 'match_id', v_match_id);
    END IF;

    RETURN jsonb_build_object('matched', FALSE, 'match_id', NULL);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
