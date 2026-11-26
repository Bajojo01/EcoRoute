package com.example.ecoroute

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.storage.Storage

// single client shared across the app
val supabase = createSupabaseClient(
    supabaseUrl = "https://nspqrdymzwlerwmkayct.supabase.co",
    supabaseKey = "sb_publishable_R2FsV8KTEhBJ3WAzNN7qLg_OPyADVCi"
) {
    install(Auth)
    install(Storage)   // for uploading report photos
    install(Postgrest) {
        defaultSchema = "eco_route"
    }
}