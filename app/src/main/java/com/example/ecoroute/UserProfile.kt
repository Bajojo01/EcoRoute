package com.example.ecoroute

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue


// Papalitan to ng Firebase
object UserProfile {
    var fullName by mutableStateOf("Juan Dela Cruz")
    var email by mutableStateOf("juan@email.com")
    var phone by mutableStateOf("")
    var age by mutableStateOf("")

    // Dark mode switch (gumagalaw lang ang switch, hindi pa nagbabago ang kulay ng app)
    var darkMode by mutableStateOf(false)
}

