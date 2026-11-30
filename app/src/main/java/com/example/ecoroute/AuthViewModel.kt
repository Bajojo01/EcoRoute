package com.example.ecoroute

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// row we insert into user_tbl (no password, auth handles it)
@Serializable
data class NewUser(
    @SerialName("auth_id") val authId: String,
    val username: String,
    val email: String,
    @SerialName("phone_number") val phoneNumber: String
)
// FOR LOGIN
class AuthViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var wrongCredentials by mutableStateOf(false)
        private set

    fun clearError() {
        errorMessage = null
        wrongCredentials = false
    }
    fun logIn(
        identifier: String,
        userPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // no "@" means it's a username, so look up the email first
                val loginEmail = if (identifier.contains("@")) {
                    identifier
                } else {
                    supabase.postgrest.rpc(
                        "get_email_by_username",
                        buildJsonObject { put("uname", identifier) }
                    ).decodeAsOrNull<String>()
                        ?: throw Exception("Invalid login credentials")
                }

                supabase.auth.signInWith(Email) {
                    email = loginEmail
                    password = userPassword
                }
                onSuccess()
            } catch (e: Exception) {
                // supabase says "Invalid login credentials" for a wrong password or email,
                // and our username lookup throws the same message for an unknown username
                if (e.message?.contains("invalid login credentials", ignoreCase = true) == true) {
                    wrongCredentials = true
                } else {
                    errorMessage = e.message ?: "Log in failed"
                }
            }
            isLoading = false
        }
    }
//    FOR SIGNUP
    fun signUp(
        username: String,
        userEmail: String,
        userPassword: String,
        phoneNumber: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // check username first so we don't make an orphan auth account
                val takenEmail = try {
                    supabase.postgrest.rpc(
                        "get_email_by_username",
                        buildJsonObject { put("uname", username) }
                    ).decodeAsOrNull<String>()
                } catch (e: Exception) { null }
                if (takenEmail != null) throw Exception("Username is already taken")

                supabase.auth.signUpWith(Email) {
                    email = userEmail
                    password = userPassword
                }

                val authId = supabase.auth.currentUserOrNull()?.id
                    ?: throw Exception("Sign up failed, please try again")

                try {
                    supabase.from("user_tbl").insert(
                        NewUser(authId, username, userEmail, phoneNumber)
                    )
                } catch (e: Exception) {
                    try { supabase.auth.signOut() } catch (_: Exception) {}
                    throw e
                }

                onSuccess()
            } catch (e: Exception) {
                val msg = e.message ?: ""
                errorMessage = when {
                    msg.contains("user_already_exists", ignoreCase = true) ||
                            msg.contains("already registered", ignoreCase = true) ->
                        "This email is already registered. Please log in instead."
                    msg.contains("username is already taken", ignoreCase = true) ||
                            msg.contains("duplicate", ignoreCase = true) ->
                        "Username is already taken"
                    msg.contains("weak_password", ignoreCase = true) ->
                        "Password is too weak. Use at least 6 characters."
                    msg.contains("email_address_invalid", ignoreCase = true) ||
                            msg.contains("invalid email", ignoreCase = true) ->
                        "Please enter a valid email address"
                    msg.contains("rate limit", ignoreCase = true) ->
                        "Too many attempts. Please try again later."
                    msg.contains("Unable to resolve host", ignoreCase = true) ||
                            msg.contains("timeout", ignoreCase = true) ->
                        "No internet connection"
                    else -> "Sign up failed, please try again"
                }
            }
            isLoading = false
        }
    }
}