-- Migration: 20261112000001_initial_schema.sql
-- Description: Roomieo Phase 1 Enums, Tables, Constraints, and Indexes

-- 1. ENUMS
CREATE TYPE gender AS ENUM ('female', 'male', 'non_binary', 'prefer_not_to_say');
CREATE TYPE food_pref AS ENUM ('veg', 'non_veg', 'jain', 'eggetarian');
CREATE TYPE smoking_drinking AS ENUM ('no', 'occasionally', 'yes');
CREATE TYPE sleep_type AS ENUM ('early_bird', 'night_owl', 'flexible');
CREATE TYPE guest_policy AS ENUM ('never', 'sometimes', 'often');
CREATE TYPE pets_pref AS ENUM ('no', 'ok', 'have');
CREATE TYPE cooking_pref AS ENUM ('rarely', 'sometimes', 'often');
CREATE TYPE active_role AS ENUM ('host', 'seeker');
CREATE TYPE duration_type AS ENUM ('long_term', 'time_limited');
CREATE TYPE verification_type AS ENUM ('college_id', 'office_email', 'linkedin');
CREATE TYPE verification_status AS ENUM ('unverified', 'pending', 'approved', 'rejected');
CREATE TYPE swipe_direction AS ENUM ('like', 'skip');
CREATE TYPE match_status AS ENUM ('active', 'unmatched', 'blocked');
CREATE TYPE report_reason AS ENUM ('fake_profile', 'broker', 'harassment', 'spam', 'inappropriate', 'other');
CREATE TYPE report_status AS ENUM ('open', 'reviewing', 'resolved', 'dismissed');

-- 2. TABLES

-- 2.1 PROFILES
CREATE TABLE profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL,
    photo_path TEXT,
    gender gender NOT NULL,
    birth_date DATE NOT NULL,
    occupation_type TEXT NOT NULL CHECK (occupation_type IN ('student', 'working')),
    college_or_company TEXT,
    bio VARCHAR(300),
    budget_min INTEGER NOT NULL CHECK (budget_min >= 0),
    budget_max INTEGER NOT NULL CHECK (budget_max >= budget_min),
    food_pref food_pref NOT NULL,
    smoking smoking_drinking NOT NULL DEFAULT 'no',
    drinking smoking_drinking NOT NULL DEFAULT 'no',
    sleep_type sleep_type NOT NULL DEFAULT 'flexible',
    cleanliness INTEGER NOT NULL CHECK (cleanliness BETWEEN 1 AND 5) DEFAULT 3,
    guests guest_policy NOT NULL DEFAULT 'sometimes',
    pets pets_pref NOT NULL DEFAULT 'ok',
    cooking cooking_pref NOT NULL DEFAULT 'sometimes',
    active_role active_role NOT NULL DEFAULT 'seeker',
    girls_only BOOLEAN NOT NULL DEFAULT FALSE,
    verification_status verification_status NOT NULL DEFAULT 'unverified',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_active_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT check_age_18 CHECK (birth_date <= CURRENT_DATE - INTERVAL '18 years')
);

-- 2.2 PREFERENCES
CREATE TABLE preferences (
    user_id UUID PRIMARY KEY REFERENCES profiles(id) ON DELETE CASCADE,
    city TEXT NOT NULL,
    areas TEXT[] NOT NULL DEFAULT '{}',
    pref_gender TEXT NOT NULL DEFAULT 'any' CHECK (pref_gender IN ('any', 'female', 'male')),
    budget_min INTEGER CHECK (budget_min >= 0),
    budget_max INTEGER CHECK (budget_max >= budget_min),
    duration_type duration_type,
    food_dealbreaker BOOLEAN NOT NULL DEFAULT FALSE,
    smoking_dealbreaker BOOLEAN NOT NULL DEFAULT FALSE,
    drinking_dealbreaker BOOLEAN NOT NULL DEFAULT FALSE,
    girls_only BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2.3 LISTINGS
CREATE TABLE listings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    host_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    city TEXT NOT NULL,
    area TEXT NOT NULL,
    rent_total INTEGER NOT NULL CHECK (rent_total > 0),
    rent_share INTEGER NOT NULL CHECK (rent_share > 0 AND rent_share <= rent_total),
    deposit INTEGER NOT NULL DEFAULT 0 CHECK (deposit >= 0),
    available_from DATE NOT NULL DEFAULT CURRENT_DATE,
    duration_type duration_type NOT NULL DEFAULT 'long_term',
    duration_months INTEGER CHECK (duration_months IN (3, 6, 12)),
    amenities TEXT[] NOT NULL DEFAULT '{}',
    bachelors_allowed BOOLEAN NOT NULL DEFAULT TRUE,
    mixed_gender_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    nonveg_cooking_allowed BOOLEAN NOT NULL DEFAULT TRUE,
    guest_policy guest_policy NOT NULL DEFAULT 'sometimes',
    preferred_flatmate_gender TEXT NOT NULL DEFAULT 'any' CHECK (preferred_flatmate_gender IN ('any', 'female', 'male')),
    photo_paths TEXT[] NOT NULL DEFAULT '{}' CHECK (cardinality(photo_paths) <= 6),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Only one active listing per host in Phase 1
CREATE UNIQUE INDEX idx_listings_unique_active_host ON listings(host_id) WHERE is_active = TRUE;

-- 2.4 SWIPES
CREATE TABLE swipes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    from_user UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    to_user UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    listing_id UUID REFERENCES listings(id) ON DELETE SET NULL,
    direction swipe_direction NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT check_swipe_not_self CHECK (from_user != to_user),
    CONSTRAINT unique_swipe UNIQUE (from_user, to_user, listing_id)
);

-- 2.5 MATCHES
CREATE TABLE matches (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_a UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    user_b UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    listing_id UUID REFERENCES listings(id) ON DELETE SET NULL,
    status match_status NOT NULL DEFAULT 'active',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT check_match_ordered_users CHECK (user_a < user_b),
    CONSTRAINT unique_match_pair UNIQUE (user_a, user_b)
);

-- 2.6 MESSAGES
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    match_id UUID NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
    sender_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    body VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    read_at TIMESTAMPTZ
);

-- 2.7 VERIFICATIONS
CREATE TABLE verifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    type verification_type NOT NULL,
    document_path TEXT,
    value TEXT,
    status verification_status NOT NULL DEFAULT 'pending',
    reason TEXT,
    reviewed_by UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    reviewed_at TIMESTAMPTZ,
    delete_after TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2.8 REPORTS
CREATE TABLE reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    target_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    match_id UUID REFERENCES matches(id) ON DELETE SET NULL,
    reason report_reason NOT NULL,
    details TEXT,
    status report_status NOT NULL DEFAULT 'open',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT check_report_not_self CHECK (reporter_id != target_id)
);

-- 2.9 BLOCKS
CREATE TABLE blocks (
    blocker_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    blocked_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (blocker_id, blocked_id),
    CONSTRAINT check_block_not_self CHECK (blocker_id != blocked_id)
);

-- 2.10 DEVICE TOKENS
CREATE TABLE device_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    token TEXT NOT NULL,
    platform TEXT NOT NULL DEFAULT 'android',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT unique_user_token UNIQUE (user_id, token)
);

-- 2.11 CONSENTS
CREATE TABLE consents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    type TEXT NOT NULL CHECK (type IN ('terms', 'privacy', 'age_18')),
    version TEXT NOT NULL,
    accepted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT unique_user_consent UNIQUE (user_id, type, version)
);

-- 2.12 ADMIN ACTIONS
CREATE TABLE admin_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    action TEXT NOT NULL,
    target_id UUID,
    meta JSONB NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. INDEXES
CREATE INDEX idx_profiles_discover ON profiles(is_active, verification_status, last_active_at DESC);
CREATE INDEX idx_preferences_city ON preferences(city);
CREATE INDEX idx_listings_city_active ON listings(city, is_active);
CREATE INDEX idx_swipes_from_user ON swipes(from_user);
CREATE INDEX idx_swipes_lookup ON swipes(from_user, to_user, direction);
CREATE INDEX idx_matches_user_a ON matches(user_a, status);
CREATE INDEX idx_matches_user_b ON matches(user_b, status);
CREATE INDEX idx_messages_match ON messages(match_id, created_at DESC);
CREATE INDEX idx_verifications_status ON verifications(status, created_at);
CREATE INDEX idx_reports_status ON reports(status, created_at);
