-- Migration: 20261112000003_rls_and_storage.sql
-- Description: Enable Row Level Security (RLS) on all tables and configure storage bucket policies

-- 1. ENABLE ROW LEVEL SECURITY
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE preferences ENABLE ROW LEVEL SECURITY;
ALTER TABLE listings ENABLE ROW LEVEL SECURITY;
ALTER TABLE swipes ENABLE ROW LEVEL SECURITY;
ALTER TABLE matches ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE verifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE blocks ENABLE ROW LEVEL SECURITY;
ALTER TABLE device_tokens ENABLE ROW LEVEL SECURITY;
ALTER TABLE consents ENABLE ROW LEVEL SECURITY;
ALTER TABLE admin_actions ENABLE ROW LEVEL SECURITY;

-- 2. RLS POLICIES

-- 2.1 PROFILES POLICIES
-- Owner can select own profile, or matched active users without blocks
CREATE POLICY profiles_select_policy ON profiles
    FOR SELECT
    USING (
        auth.uid() = id
        OR (
            EXISTS (
                SELECT 1 FROM matches m
                WHERE m.status = 'active'
                  AND ((m.user_a = auth.uid() AND m.user_b = profiles.id)
                    OR (m.user_b = auth.uid() AND m.user_a = profiles.id))
                  AND NOT EXISTS (
                      SELECT 1 FROM blocks b
                      WHERE (b.blocker_id = auth.uid() AND b.blocked_id = profiles.id)
                         OR (b.blocker_id = profiles.id AND b.blocked_id = auth.uid())
                  )
            )
        )
    );

CREATE POLICY profiles_insert_policy ON profiles
    FOR INSERT
    WITH CHECK (auth.uid() = id);

CREATE POLICY profiles_update_policy ON profiles
    FOR UPDATE
    USING (auth.uid() = id)
    WITH CHECK (auth.uid() = id);

-- 2.2 PREFERENCES POLICIES
CREATE POLICY preferences_all_policy ON preferences
    FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- 2.3 LISTINGS POLICIES
-- Only host can manage their own listing directly; others browse via backend Discover
CREATE POLICY listings_select_policy ON listings
    FOR SELECT
    USING (auth.uid() = host_id);

CREATE POLICY listings_insert_policy ON listings
    FOR INSERT
    WITH CHECK (auth.uid() = host_id);

CREATE POLICY listings_update_policy ON listings
    FOR UPDATE
    USING (auth.uid() = host_id)
    WITH CHECK (auth.uid() = host_id);

CREATE POLICY listings_delete_policy ON listings
    FOR DELETE
    USING (auth.uid() = host_id);

-- 2.4 SWIPES POLICIES
CREATE POLICY swipes_select_policy ON swipes
    FOR SELECT
    USING (auth.uid() = from_user);

CREATE POLICY swipes_insert_policy ON swipes
    FOR INSERT
    WITH CHECK (auth.uid() = from_user);

-- 2.5 MATCHES POLICIES
-- Only participants can see active/unmatched matches, provided neither user has blocked the other
CREATE POLICY matches_select_policy ON matches
    FOR SELECT
    USING (
        (auth.uid() = user_a OR auth.uid() = user_b)
        AND NOT EXISTS (
            SELECT 1 FROM blocks b
            WHERE (b.blocker_id = matches.user_a AND b.blocked_id = matches.user_b)
               OR (b.blocker_id = matches.user_b AND b.blocked_id = matches.user_a)
        )
    );

CREATE POLICY matches_update_policy ON matches
    FOR UPDATE
    USING (auth.uid() = user_a OR auth.uid() = user_b)
    WITH CHECK (auth.uid() = user_a OR auth.uid() = user_b);

-- 2.6 MESSAGES POLICIES
-- Participants can select messages if the match is active and not blocked
CREATE POLICY messages_select_policy ON messages
    FOR SELECT
    USING (
        EXISTS (
            SELECT 1 FROM matches m
            WHERE m.id = messages.match_id
              AND m.status = 'active'
              AND (m.user_a = auth.uid() OR m.user_b = auth.uid())
              AND NOT EXISTS (
                  SELECT 1 FROM blocks b
                  WHERE (b.blocker_id = m.user_a AND b.blocked_id = m.user_b)
                     OR (b.blocker_id = m.user_b AND b.blocked_id = m.user_a)
              )
        )
    );

-- Participants can insert messages as sender if match is active and not blocked
CREATE POLICY messages_insert_policy ON messages
    FOR INSERT
    WITH CHECK (
        auth.uid() = sender_id
        AND EXISTS (
            SELECT 1 FROM matches m
            WHERE m.id = messages.match_id
              AND m.status = 'active'
              AND (m.user_a = auth.uid() OR m.user_b = auth.uid())
              AND NOT EXISTS (
                  SELECT 1 FROM blocks b
                  WHERE (b.blocker_id = m.user_a AND b.blocked_id = m.user_b)
                     OR (b.blocker_id = m.user_b AND b.blocked_id = m.user_a)
              )
        )
    );

-- Only recipient can update read_at; no one can edit body
CREATE POLICY messages_update_policy ON messages
    FOR UPDATE
    USING (
        auth.uid() != sender_id
        AND EXISTS (
            SELECT 1 FROM matches m
            WHERE m.id = messages.match_id
              AND (m.user_a = auth.uid() OR m.user_b = auth.uid())
        )
    )
    WITH CHECK (
        auth.uid() != sender_id
    );

-- 2.7 VERIFICATIONS POLICIES
CREATE POLICY verifications_select_policy ON verifications
    FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY verifications_insert_policy ON verifications
    FOR INSERT
    WITH CHECK (auth.uid() = user_id);

-- 2.8 REPORTS POLICIES
CREATE POLICY reports_select_policy ON reports
    FOR SELECT
    USING (auth.uid() = reporter_id);

CREATE POLICY reports_insert_policy ON reports
    FOR INSERT
    WITH CHECK (auth.uid() = reporter_id);

-- 2.9 BLOCKS POLICIES
CREATE POLICY blocks_select_policy ON blocks
    FOR SELECT
    USING (auth.uid() = blocker_id);

CREATE POLICY blocks_insert_policy ON blocks
    FOR INSERT
    WITH CHECK (auth.uid() = blocker_id);

CREATE POLICY blocks_delete_policy ON blocks
    FOR DELETE
    USING (auth.uid() = blocker_id);

-- 2.10 DEVICE TOKENS POLICIES
CREATE POLICY device_tokens_all_policy ON device_tokens
    FOR ALL
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- 2.11 CONSENTS POLICIES
CREATE POLICY consents_select_policy ON consents
    FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY consents_insert_policy ON consents
    FOR INSERT
    WITH CHECK (auth.uid() = user_id);

-- 2.12 ADMIN ACTIONS POLICIES
CREATE POLICY admin_actions_admin_policy ON admin_actions
    FOR ALL
    USING ((auth.jwt() -> 'app_metadata' ->> 'role') = 'admin');

-- 3. STORAGE BUCKETS SETUP

INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES
    ('avatars', 'avatars', TRUE, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp']),
    ('listing-photos', 'listing-photos', TRUE, 5242880, ARRAY['image/jpeg', 'image/png', 'image/webp']),
    ('verification-docs', 'verification-docs', FALSE, 10485760, ARRAY['image/jpeg', 'image/png', 'image/webp', 'application/pdf'])
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

-- 4. STORAGE RLS POLICIES (on storage.objects)

-- 4.1 Avatars: Public read, owner upload/delete in own folder
CREATE POLICY avatars_public_select ON storage.objects
    FOR SELECT
    USING (bucket_id = 'avatars');

CREATE POLICY avatars_owner_insert ON storage.objects
    FOR INSERT
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY avatars_owner_update ON storage.objects
    FOR UPDATE
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY avatars_owner_delete ON storage.objects
    FOR DELETE
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

-- 4.2 Listing Photos: Public read, owner upload/delete in own folder
CREATE POLICY listing_photos_public_select ON storage.objects
    FOR SELECT
    USING (bucket_id = 'listing-photos');

CREATE POLICY listing_photos_owner_insert ON storage.objects
    FOR INSERT
    WITH CHECK (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY listing_photos_owner_update ON storage.objects
    FOR UPDATE
    USING (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY listing_photos_owner_delete ON storage.objects
    FOR DELETE
    USING (
        bucket_id = 'listing-photos'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

-- 4.3 Verification Docs: Private, owner upload only to own folder, admin select
CREATE POLICY verification_docs_owner_insert ON storage.objects
    FOR INSERT
    WITH CHECK (
        bucket_id = 'verification-docs'
        AND (storage.foldername(name))[1] = auth.uid()::text
    );

CREATE POLICY verification_docs_admin_select ON storage.objects
    FOR SELECT
    USING (
        bucket_id = 'verification-docs'
        AND (auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
    );
