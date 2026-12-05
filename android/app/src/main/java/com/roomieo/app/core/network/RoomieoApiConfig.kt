package com.roomieo.app.core.network

import com.roomieo.app.BuildConfig

data class RoomieoApiConfig(
    val apiBaseUrl: String = BuildConfig.API_BASE_URL.trimEnd('/'),
    val supabaseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/'),
    val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
)
