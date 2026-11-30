package com.example.ecoroute

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.example.ecoroute.ui.theme.TextDark

// Isang linya sa listahan: pangalan sa kaliwa, ">" sa kanan, may linya sa ilalim
@Composable
fun MenuRow(
    label: String,
    textColor: Color = AuthGreen,    // green kung walang sinabi
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 18.sp,                 // dati 12.sp
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AuthGreen,
                modifier = Modifier.size(24.dp)   // dati 20.dp
            )
        }
        // Manipis na linya
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AuthGreen.copy(alpha = 0.2f))
        )
    }
}

// =============== PAGE 1: More ===============
@Composable
fun MoreScreen(
    onMyAccountClick: () -> Unit,
    onAboutClick: () -> Unit,
    onTermsClick: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "More")
        Spacer(modifier = Modifier.height(8.dp))
        MenuRow(label = "My Account", textColor = TextDark, onClick = onMyAccountClick)
        MenuRow(label = "About EcoRoute", textColor = TextDark, onClick = onAboutClick)
        MenuRow(label = "Terms and Conditions", textColor = TextDark, onClick = onTermsClick)
        MenuRow(label = "Privacy Statements", textColor = TextDark,onClick = onPrivacyClick)
    }
}

// =============== PAGE 2: My account ===============
@Composable
fun MyAccountScreen(
    onBack: () -> Unit,
    onPersonalDetailsClick: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    var showLogout by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var isDeleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    // load the profile from the database when the page opens
    LaunchedEffect(Unit) { UserProfile.load() }
    // saved on the phone: on = stay logged in after the app is closed
    var rememberMe by remember { mutableStateOf(AppSettings.isRememberMe(context)) }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "My account", onBack = onBack)

        Column(modifier = Modifier.weight(1f)) {
            // Card ng pangalan, email, at number
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .border(1.dp, AuthGreen, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = UserProfile.username,
                    color = AuthGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = UserProfile.email, color = AuthGreen, fontSize = 11.sp)
                Text(
                    text = UserProfile.phone.ifBlank { "No number yet" },
                    color = AuthGreen,
                    fontSize = 11.sp
                )
            }

            MenuRow(label = "Personal details", onClick = onPersonalDetailsClick)
            // remember me switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Remember me",
                    color = AuthGreen,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = rememberMe,
                    onCheckedChange = {
                        rememberMe = it
                        AppSettings.setRememberMe(context, it)   // save the choice
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AuthGreen
                    )
                )
            }
        }

        // Mga button sa baba
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            OutlineGreenButton(text = if (isDeleting) "Deleting..." else "Delete account") {
                if (!isDeleting) showDelete = true
            }
            Spacer(modifier = Modifier.height(8.dp))
            GreenButton(text = "Logout") { showLogout = true }
        }
    }

    if (showLogout) {
        ConfirmDialog(
            title = "Are you sure you want to log out?",
            primaryText = "Log out",
            secondaryText = "Cancel",
            onPrimary = {
                showLogout = false
                onLogout()
            },
            onSecondary = { showLogout = false }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Are you sure you want to delete this account?",
            primaryText = "Delete account",
            secondaryText = "Cancel",
            onPrimary = {
                showDelete = false
                if (!isDeleting) {
                    isDeleting = true
                    scope.launch {
                        val error = UserProfile.deleteAccount()
                        isDeleting = false
                        if (error == null) onDeleteAccount() else deleteError = error
                    }
                }
            },
            onSecondary = { showDelete = false }
        )
    }

    deleteError?.let { message ->
        AuthErrorDialog(title = message) { deleteError = null }
    }
}

// static list for the gender dropdown (the user can also type their own)
private val genderOptions = listOf("Male", "Female", "Non-binary", "Prefer not to say")

// =============== PAGE 3: Personal details ===============
@Composable
fun PersonalDetailsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()

    // copies of the saved info, these are what the user edits (email is locked)
    var username by remember { mutableStateOf(UserProfile.username) }
    var phone by remember { mutableStateOf(UserProfile.phone) }
    var age by remember { mutableStateOf(UserProfile.age) }
    var gender by remember { mutableStateOf(UserProfile.gender) }

    var isSaving by remember { mutableStateOf(false) }           // true while saving
    var showDiscard by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }
    var showMissing by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }  // message from the database

    // refresh from the database when the page opens, then fill the fields
    LaunchedEffect(Unit) {
        UserProfile.load()
        username = UserProfile.username
        phone = UserProfile.phone
        age = UserProfile.age
        gender = UserProfile.gender
    }

    // did the user change anything?
    val hasChanges = username != UserProfile.username || phone != UserProfile.phone ||
            age != UserProfile.age || gender != UserProfile.gender

    // back button: if something changed, ask first
    val handleBack: () -> Unit = {
        if (hasChanges) showDiscard = true else onBack()
    }
    BackHandler(onBack = handleBack)   // also works with the phone's back button

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Personal details", onBack = handleBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            AuthTextField(
                label = "Username",
                value = username,
                onValueChange = { username = it.take(50) }   // database limit is 50
            )
            Spacer(modifier = Modifier.height(12.dp))
            // email is shown but locked (it is tied to the login)
            AuthTextField(
                label = "Email (cannot be changed here)",
                value = UserProfile.email,
                onValueChange = {},
                keyboardType = KeyboardType.Email,
                readOnly = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                label = "Phone number",
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(11) },     // database limit is 20
                keyboardType = KeyboardType.Phone
            )
            Spacer(modifier = Modifier.height(12.dp))
            // small Age box (40% of the width), digits only, max 2 digits (database allows 0-99)
            Box(modifier = Modifier.fillMaxWidth(0.4f)) {
                AuthTextField(
                    label = "Age",
                    value = age,
                    onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) },
                    keyboardType = KeyboardType.Number
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // type your own or tap the arrow to pick
            CategoryField(
                label = "Gender",
                value = gender,
                options = genderOptions,
                onValueChange = { gender = it.take(50) }
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            GreenButton(text = if (isSaving) "Saving..." else "Save changes") {
                // username and phone number are required by the database
                if (username.isBlank() || phone.isBlank()) {
                    showMissing = true
                } else if (phone.length != 11) {
                    saveError = "Phone number must be 11 digits"
                } else if (!isSaving) {
                    // ...existing save code
                } else if (!isSaving) {
                    isSaving = true
                    scope.launch {
                        // writes the changes to user_tbl in supabase
                        val error = UserProfile.save(
                            username.trim(), phone.trim(), age.trim(), gender.trim()
                        )
                        isSaving = false
                        if (error == null) showSaved = true else saveError = error
                    }
                }
            }
        }
    }

    if (showMissing) {
        MissingInfoDialog(onBack = { showMissing = false })
    }
    // shows the database error (for example "Username is already taken")
    saveError?.let { message ->
        AuthErrorDialog(title = message) { saveError = null }
    }
    if (showSaved) {
        SuccessDialog(title = "Changes saved") {
            showSaved = false
            onBack()
        }
    }
    if (showDiscard) {
        ConfirmDialog(
            title = "Discard Changes?",
            primaryText = "Keep editing",
            secondaryText = "Discard",
            onPrimary = { showDiscard = false },
            onSecondary = {
                showDiscard = false
                onBack()
            }
        )
    }
}