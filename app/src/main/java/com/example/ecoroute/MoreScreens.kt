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

// Isang linya sa listahan: pangalan sa kaliwa, ">" sa kanan, may linya sa ilalim
@Composable
fun MenuRow(label: String, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = AuthGreen,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AuthGreen,
                modifier = Modifier.size(20.dp)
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
fun MoreScreen(onMyAccountClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "More")
        Spacer(modifier = Modifier.height(8.dp))

        MenuRow(label = "My account", onClick = onMyAccountClick)
        MenuRow(label = "About EcoRoute") { /* TODO: wala pang design */ }
        MenuRow(label = "Terms and Conditions") { /* TODO: wala pang design */ }
        MenuRow(label = "Privacy statements") { /* TODO: wala pang design */ }

        // Dark mode switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dark mode",
                color = AuthGreen,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = UserProfile.darkMode,
                onCheckedChange = { UserProfile.darkMode = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AuthGreen
                )
            )
        }
    }
}

// =============== PAGE 2: My account ===============
@Composable
fun MyAccountScreen(
    onBack: () -> Unit,
    onPersonalDetailsClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showLogout by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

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
                    text = UserProfile.fullName,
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
            MenuRow(label = "Change password", onClick = onChangePasswordClick)
        }

        // Mga button sa baba
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            OutlineGreenButton(text = "Delete account") { showDelete = true }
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
                onDeleteAccount()
            },
            onSecondary = { showDelete = false }
        )
    }
}

// =============== PAGE 3: Personal details ===============
@Composable
fun PersonalDetailsScreen(onBack: () -> Unit) {
    // Kopya ng kasalukuyang impormasyon. Ito ang ine-edit ng user.
    var fullName by remember { mutableStateOf(UserProfile.fullName) }
    var email by remember { mutableStateOf(UserProfile.email) }
    var phone by remember { mutableStateOf(UserProfile.phone) }
    var age by remember { mutableStateOf(UserProfile.age) }

    var showDiscard by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }
    var showMissing by remember { mutableStateOf(false) }

    // May binago ba ang user?
    val hasChanges = fullName != UserProfile.fullName || email != UserProfile.email ||
            phone != UserProfile.phone || age != UserProfile.age

    // Kapag pinindot ang back: kung may binago, magtanong muna
    val handleBack: () -> Unit = {
        if (hasChanges) showDiscard = true else onBack()
    }
    BackHandler(onBack = handleBack)   // para gumana rin ang back button ng phone

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Personal details", onBack = handleBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            AuthTextField(label = "Full name", value = fullName, onValueChange = { fullName = it })
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                label = "Email",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                label = "Phone number",
                value = phone,
                onValueChange = { phone = it },
                keyboardType = KeyboardType.Phone
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Maliit lang ang Age (40% ng lapad)
            Box(modifier = Modifier.fillMaxWidth(0.4f)) {
                AuthTextField(
                    label = "Age",
                    value = age,
                    onValueChange = { age = it.filter { c -> c.isDigit() } },
                    keyboardType = KeyboardType.Number
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            GreenButton(text = "Save changes") {
                if (fullName.isBlank() || email.isBlank()) {
                    showMissing = true
                } else {
                    // I-save ang bagong impormasyon
                    UserProfile.fullName = fullName.trim()
                    UserProfile.email = email.trim()
                    UserProfile.phone = phone.trim()
                    UserProfile.age = age.trim()
                    showSaved = true
                }
            }
        }
    }

    if (showMissing) {
        MissingInfoDialog(onBack = { showMissing = false })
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

// =============== PAGE 4: Change password ===============
@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var showDiscard by remember { mutableStateOf(false) }
    var showUpdated by remember { mutableStateOf(false) }
    // Kapag may laman, lalabas ang error popup na may ganitong title
    var errorTitle by remember { mutableStateOf<String?>(null) }

    val hasChanges = currentPassword.isNotEmpty() || newPassword.isNotEmpty() ||
            confirmPassword.isNotEmpty()

    val handleBack: () -> Unit = {
        if (hasChanges) showDiscard = true else onBack()
    }
    BackHandler(onBack = handleBack)

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Change password", onBack = handleBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            AuthTextField(
                label = "Current password",
                value = currentPassword,
                onValueChange = { currentPassword = it },
                isPassword = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                label = "New password",
                value = newPassword,
                onValueChange = { newPassword = it },
                isPassword = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthTextField(
                label = "Confirm new password",
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                isPassword = true
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            GreenButton(text = "Change password") {
                if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
                    errorTitle = "Missing information"
                } else if (newPassword.length < 6) {
                    errorTitle = "Password is too short"
                } else if (newPassword != confirmPassword) {
                    errorTitle = "Passwords don't match"
                } else {
                    // DITO ilalagay mamaya ang totoong pagpalit ng password (Firebase)
                    showUpdated = true
                }
            }
        }
    }

    errorTitle?.let { title ->
        AuthErrorDialog(title = title) { errorTitle = null }
    }
    if (showUpdated) {
        SuccessDialog(title = "Password updated") {
            showUpdated = false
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