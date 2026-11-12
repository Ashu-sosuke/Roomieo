-- Migration: 20261112000002_functions.sql
-- Description: Roomieo Postgres Functions (record_swipe, delete_account, touch_updated_at)

-- 1. Updated At Trigger Function
CREATE OR REPLACE FUNCTION touch_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Attach triggers to tables with updated_at
CREATE TRIGGER trg_profiles_updated_at BEFORE UPDATE ON profiles FOR EACH ROW EXECUTE FUNCTION touch_updated_at();
CREATE TRIGGER trg_preferences_updated_at BEFORE UPDATE ON preferences FOR EACH ROW EXECUTE FUNCTION touch_updated_at();
CREATE TRIGGER trg_listings_updated_at BEFORE UPDATE ON listings FOR EACH ROW EXECUTE FUNCTION touch_updated_at();
CREATE TRIGGER trg_matches_updated_at BEFORE UPDATE ON matches FOR EACH ROW EXECUTE FUNCTION touch_updated_at();
CREATE TRIGGER trg_verifications_updated_at BEFORE UPDATE ON verifications FOR EACH ROW EXECUTE FUNCTION touch_updated_at();

-- 2. Atomic record_swipe Function
-- Handles idempotent swipe insertion, mutual-like detection, block checks, and atomic match creation.
CREATE OR REPLACE FUNCTION record_swipe(
    p_from_user UUID,
    p_to_user UUID,
    p_listing_id UUID,
    p_direction swipe_direction
)
RETURNS JSONB AS $$
DECLARE
    v_is_blocked BOOLEAN;
    v_has_reverse_like BOOLEAN;
    v_user_a UUID;
    v_user_b UUID;
    v_match_id UUID;
BEGIN
    -- Check not swiping self
    IF p_from_user = p_to_user THEN
        RAISE EXCEPTION 'Cannot swipe self';
    END IF;

    -- Check if either user has blocked the other
    SELECT EXISTS (
        SELECT 1 FROM blocks
        WHERE (blocker_id = p_from_user AND blocked_id = p_to_user)
           OR (blocker_id = p_to_user AND blocked_id = p_from_user)
    ) INTO v_is_blocked;

    IF v_is_blocked THEN
        RAISE EXCEPTION 'Action not allowed between blocked users';
    END IF;

    -- Insert swipe idempotently
    INSERT INTO swipes (from_user, to_user, listing_id, direction, created_at)
    VALUES (p_from_user, p_to_user, p_listing_id, p_direction, NOW())
    ON CONFLICT (from_user, to_user, listing_id)
    DO UPDATE SET direction = EXCLUDED.direction;

    -- If direction is skip, no match possible
    IF p_direction = 'skip' THEN
        RETURN jsonb_build_object(
            'matched', FALSE,
            'match_id', NULL
        );
    END IF;

    -- Check if reverse like exists
    SELECT EXISTS (
        SELECT 1 FROM swipes
        WHERE from_user = p_to_user
          AND to_user = p_from_user
          AND direction = 'like'
    ) INTO v_has_reverse_like;

    IF v_has_reverse_like THEN
        -- Order user IDs for deterministic matches constraint (user_a < user_b)
        IF p_from_user < p_to_user THEN
            v_user_a := p_from_user;
            v_user_b := p_to_user;
        ELSE
            v_user_a := p_to_user;
            v_user_b := p_from_user;
        END IF;

        -- Create or reactivate match atomically
        INSERT INTO matches (user_a, user_b, listing_id, status, created_at, updated_at)
        VALUES (v_user_a, v_user_b, p_listing_id, 'active', NOW(), NOW())
        ON CONFLICT (user_a, user_b)
        DO UPDATE SET status = 'active', listing_id = COALESCE(EXCLUDED.listing_id, matches.listing_id), updated_at = NOW()
        RETURNING id INTO v_match_id;

        RETURN jsonb_build_object(
            'matched', TRUE,
            'match_id', v_match_id
        );
    END IF;

    -- No reverse like yet
    RETURN jsonb_build_object(
        'matched', FALSE,
        'match_id', NULL
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- 3. delete_account Function
CREATE OR REPLACE FUNCTION delete_account(p_user_id UUID)
RETURNS VOID AS $$
BEGIN
    -- Only the user themselves or an admin can delete the account
    IF auth.uid() != p_user_id AND (auth.jwt() -> 'app_metadata' ->> 'role') != 'admin' THEN
        RAISE EXCEPTION 'Not authorized to delete this account';
    END IF;

    -- Cascades delete profiles row which cascades to preferences, listings, swipes, messages, etc.
    DELETE FROM profiles WHERE id = p_user_id;

    -- Deletes auth user if possible
    DELETE FROM auth.users WHERE id = p_user_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
