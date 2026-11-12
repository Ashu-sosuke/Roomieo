from pathlib import Path


def get_migration_sql() -> str:
    migrations_dir = Path(__file__).resolve().parent.parent.parent / "supabase" / "migrations"
    sql_content = ""
    for sql_file in sorted(migrations_dir.glob("*.sql")):
        sql_content += sql_file.read_text(encoding="utf-8") + "\n"
    return sql_content


def get_seed_sql() -> str:
    seed_file = Path(__file__).resolve().parent.parent.parent / "supabase" / "seed.sql"
    return seed_file.read_text(encoding="utf-8")


def get_test_sql() -> str:
    test_file = Path(__file__).resolve().parent.parent.parent / "supabase" / "tests" / "rls_and_functions_test.sql"
    return test_file.read_text(encoding="utf-8")


def test_schema_enums_exist() -> None:
    sql = get_migration_sql()
    required_enums = [
        "gender",
        "food_pref",
        "smoking_drinking",
        "sleep_type",
        "guest_policy",
        "pets_pref",
        "cooking_pref",
        "active_role",
        "duration_type",
        "verification_type",
        "verification_status",
        "swipe_direction",
        "match_status",
        "report_reason",
        "report_status",
    ]
    for enum_name in required_enums:
        assert f"CREATE TYPE {enum_name} AS ENUM" in sql, f"Missing enum: {enum_name}"


def test_schema_tables_exist() -> None:
    sql = get_migration_sql()
    required_tables = [
        "profiles",
        "preferences",
        "listings",
        "swipes",
        "matches",
        "messages",
        "verifications",
        "reports",
        "blocks",
        "device_tokens",
        "consents",
        "admin_actions",
    ]
    for table in required_tables:
        assert f"CREATE TABLE {table}" in sql, f"Missing table: {table}"


def test_schema_constraints_and_indexes() -> None:
    sql = get_migration_sql()
    # Age gate: >= 18
    assert "birth_date <= CURRENT_DATE - INTERVAL '18 years'" in sql
    # Single active listing per host
    assert "idx_listings_unique_active_host ON listings(host_id) WHERE is_active = TRUE" in sql
    # Ordered pair match constraint
    assert "user_a < user_b" in sql
    assert "UNIQUE (user_a, user_b)" in sql
    # No self-swipe
    assert "from_user != to_user" in sql
    # No self-report
    assert "reporter_id != target_id" in sql
    # No self-block
    assert "blocker_id != blocked_id" in sql


def test_rls_enabled_on_all_tables() -> None:
    sql = get_migration_sql()
    tables = [
        "profiles",
        "preferences",
        "listings",
        "swipes",
        "matches",
        "messages",
        "verifications",
        "reports",
        "blocks",
        "device_tokens",
        "consents",
        "admin_actions",
    ]
    for table in tables:
        assert f"ALTER TABLE {table} ENABLE ROW LEVEL SECURITY;" in sql, f"RLS not enabled on: {table}"


def test_storage_bucket_policies() -> None:
    sql = get_migration_sql()
    assert "('avatars', 'avatars', TRUE" in sql
    assert "('listing-photos', 'listing-photos', TRUE" in sql
    assert "('verification-docs', 'verification-docs', FALSE" in sql
    # Private verification docs policy check
    assert "verification_docs_admin_select" in sql


def test_record_swipe_function() -> None:
    sql = get_migration_sql()
    assert "CREATE OR REPLACE FUNCTION record_swipe" in sql
    assert "Cannot swipe self" in sql
    assert "Action not allowed between blocked users" in sql
    assert "ON CONFLICT (from_user, to_user, listing_id)" in sql
    assert "ON CONFLICT (user_a, user_b)" in sql


def test_seed_contains_comprehensive_data() -> None:
    seed_sql = get_seed_sql()
    assert "admin@roomieo.test" in seed_sql
    assert "Aarav Sharma" in seed_sql
    assert "Rohan Verma" in seed_sql
    assert "Ananya Roy" in seed_sql
    assert "Bidholi" in seed_sql
    assert "Rajpur Road" in seed_sql
    assert "Wakad" in seed_sql
    # Verified swipes, matches, messages
    assert "INSERT INTO swipes" in seed_sql
    assert "INSERT INTO matches" in seed_sql
    assert "INSERT INTO messages" in seed_sql
    assert "INSERT INTO blocks" in seed_sql
    assert "INSERT INTO reports" in seed_sql


def test_test_suite_covers_critical_invariants() -> None:
    test_sql = get_test_sql()
    assert "Under-18 birth date is rejected by check constraint" in test_sql
    assert "Host cannot have more than one active listing" in test_sql
    assert "Match table enforces user_a < user_b constraint" in test_sql
    assert "Mutual like creates match atomically" in test_sql
    assert "Duplicate swipe like is idempotent" in test_sql
    assert "Swiping between blocked users is rejected" in test_sql
    assert "Self swipe is rejected by record_swipe" in test_sql
    assert "Outsider cannot read private chat messages under RLS" in test_sql
    assert "Blocked pairs cannot send messages under RLS policy" in test_sql
    assert "verification-docs bucket is private" in test_sql
