package com.example.ecoroute

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest

// a row we read from user_tbl
@Serializable
data class UserRow(
    val username: String,
    val email: String,
    @SerialName("phone_number") val phoneNumber: String,
    val age: Int? = null,
    val gender: String? = null
)

// the fields we update (email is left out on purpose, it's tied to the login)
@Serializable
data class UserUpdate(
    val username: String,
    @SerialName("phone_number") val phoneNumber: String,
    val age: Int?,
    val gender: String?
)

// the logged-in user's info, shown in My account and Personal details
object UserProfile {
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var age by mutableStateOf("")
    var gender by mutableStateOf("")

    // loads this user's row from user_tbl
    suspend fun load() {
        try {
            val authId = supabase.auth.currentUserOrNull()?.id ?: return
            val row = supabase.from("user_tbl")
                .select { filter { eq("auth_id", authId) } }
                .decodeSingle<UserRow>()
            username = row.username
            email = row.email
            phone = row.phoneNumber
            age = row.age?.toString() ?: ""
            gender = row.gender ?: ""
        } catch (e: Exception) {
            Log.e("EcoRoute", "Load profile failed", e)
        }
    }

    // saves the edited fields. returns null if it worked, or an error message to show
    suspend fun save(
        newUsername: String,
        newPhone: String,
        newAge: String,
        newGender: String
    ): String? {
        return try {
            val authId = supabase.auth.currentUserOrNull()?.id ?: return "Not logged in"

            // select() makes supabase send the updated row back,
            // so an empty result means nothing was actually saved
            val updated = supabase.from("user_tbl").update(
                UserUpdate(
                    username = newUsername,
                    phoneNumber = newPhone,
                    age = newAge.toIntOrNull(),          // empty age = null
                    gender = newGender.ifBlank { null }  // empty gender = null
                )
            ) {
                select()
                filter { eq("auth_id", authId) }
            }.decodeList<UserRow>()

            if (updated.isEmpty()) return "Save failed"

            // keep the screens in sync with the database
            username = newUsername
            phone = newPhone
            age = newAge
            gender = newGender
            null
        } catch (e: Exception) {
            Log.e("EcoRoute", "Save profile failed", e)
            // username is unique, so a duplicate means someone already has it
            if (e.message?.contains("duplicate", ignoreCase = true) == true) {
                "Username is already taken"
            } else {
                e.message ?: "Save failed"
            }
        }
    }
//    delete acc
    suspend fun deleteAccount(): String? {
        return try {
            supabase.auth.currentUserOrNull() ?: return "Not logged in"
            supabase.postgrest.rpc("delete_my_account")
            try { supabase.auth.signOut() } catch (e: Exception) {
                Log.w("EcoRoute", "Sign out after delete failed", e)
            }
            null
        } catch (e: Exception) {
            Log.e("EcoRoute", "Delete account failed", e)
            "Could not delete account, try again"
        }
    }
    // called on logout so the next user doesn't see this info
    fun clear() {
        username = ""
        email = ""
        phone = ""
        age = ""
        gender = ""
    }
}