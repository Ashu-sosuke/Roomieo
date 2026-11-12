# Roomieo Entity Relationship Diagram (ERD)

## Schema Overview

Roomieo uses PostgreSQL hosted on Supabase with Row Level Security (RLS) enabled on all public tables. Authentication is handled by Supabase Auth (`auth.users`).

```mermaid
erDiagram
    auth_users ||--|| profiles : "has profile"
    profiles ||--o| preferences : "configures"
    profiles ||--o{ listings : "hosts"
    profiles ||--o{ swipes : "from_user"
    profiles ||--o{ swipes : "to_user"
    profiles ||--o{ matches : "user_a"
    profiles ||--o{ matches : "user_b"
    profiles ||--o{ messages : "sends"
    profiles ||--o{ verifications : "submits"
    profiles ||--o{ reports : "files"
    profiles ||--o{ blocks : "blocks"
    profiles ||--o{ device_tokens : "registers"
    profiles ||--o{ consents : "signs"

    matches ||--o{ messages : "contains"
    listings ||--o{ swipes : "subject of"
    listings ||--o{ matches : "flat context"

    profiles {
        uuid id PK "references auth.users"
        text display_name
        text photo_path
        gender gender
        date birth_date "check >= 18"
        text occupation_type "student|working"
        text college_or_company
        varchar bio "max 300"
        integer budget_min
        integer budget_max
        food_pref food_pref "veg|non_veg|jain|eggetarian"
        smoking_drinking smoking
        smoking_drinking drinking
        sleep_type sleep_type
        integer cleanliness "1 to 5"
        guest_policy guests
        pets_pref pets
        cooking_pref cooking
        active_role active_role "host|seeker"
        boolean girls_only
        verification_status verification_status
        boolean is_active
        timestamptz last_active_at
        timestamptz created_at
        timestamptz updated_at
    }

    preferences {
        uuid user_id PK, FK
        text city
        text_array areas
        text pref_gender "any|female|male"
        integer budget_min
        integer budget_max
        duration_type duration_type
        boolean food_dealbreaker
        boolean smoking_dealbreaker
        boolean drinking_dealbreaker
        boolean girls_only
        timestamptz created_at
        timestamptz updated_at
    }

    listings {
        uuid id PK
        uuid host_id FK
        text city
        text area
        integer rent_total
        integer rent_share
        integer deposit
        date available_from
        duration_type duration_type
        integer duration_months "3|6|12"
        text_array amenities
        boolean bachelors_allowed
        boolean mixed_gender_allowed
        boolean nonveg_cooking_allowed
        guest_policy guest_policy
        text preferred_flatmate_gender
        text_array photo_paths "max 6"
        text description
        boolean is_active
        timestamptz created_at
        timestamptz updated_at
    }

    swipes {
        uuid id PK
        uuid from_user FK
        uuid to_user FK
        uuid listing_id FK
        swipe_direction direction "like|skip"
        timestamptz created_at
    }

    matches {
        uuid id PK
        uuid user_a FK "user_a < user_b"
        uuid user_b FK
        uuid listing_id FK
        match_status status "active|unmatched|blocked"
        timestamptz created_at
        timestamptz updated_at
    }

    messages {
        uuid id PK
        uuid match_id FK
        uuid sender_id FK
        varchar body "max 2000"
        timestamptz created_at
        timestamptz read_at
    }

    verifications {
        uuid id PK
        uuid user_id FK
        verification_type type "college_id|office_email|linkedin"
        text document_path
        text value
        verification_status status "pending|approved|rejected"
        text reason
        uuid reviewed_by FK
        timestamptz reviewed_at
        timestamptz delete_after "decision + 30 days"
        timestamptz created_at
        timestamptz updated_at
    }

    reports {
        uuid id PK
        uuid reporter_id FK
        uuid target_id FK
        uuid match_id FK
        report_reason reason
        text details
        report_status status "open|reviewing|resolved|dismissed"
        timestamptz created_at
    }

    blocks {
        uuid blocker_id PK, FK
        uuid blocked_id PK, FK
        timestamptz created_at
    }

    device_tokens {
        uuid id PK
        uuid user_id FK
        text token
        text platform
        timestamptz updated_at
    }

    consents {
        uuid id PK
        uuid user_id FK
        text type "terms|privacy|age_18"
        text version
        timestamptz accepted_at
    }

    admin_actions {
        uuid id PK
        uuid admin_id FK
        text action
        uuid target_id
        jsonb meta
        timestamptz created_at
    }
```

## Storage Buckets

| Bucket Name | Access | Max Size | Allowed Types | Purpose |
|---|---|---|---|---|
| `avatars` | Public Read / Owner Write | 5 MB | jpeg, png, webp | User profile photos |
| `listing-photos` | Public Read / Owner Write | 5 MB | jpeg, png, webp | Flat photos (max 6 per listing) |
| `verification-docs` | **Private** / Owner Write / Admin Read | 10 MB | jpeg, png, webp, pdf | College ID photos, office badges |

## Integrity Constraints & Security Invariants
1. **Age Gate**: `birth_date <= CURRENT_DATE - INTERVAL '18 years'` enforced directly in Postgres table definition.
2. **Deterministic Match Pairs**: `user_a < user_b` and `UNIQUE(user_a, user_b)` prevent duplicate or inverted match records.
3. **Single Active Listing per Host**: Unique partial index `idx_listings_unique_active_host` guarantees a host has at most one active listing in Phase 1.
4. **Number Privacy**: Phone numbers exist exclusively in `auth.users` and are never queried or stored in application tables.
5. **No Aadhaar**: Aadhaar data is explicitly barred by policy and omitted from the schema.
