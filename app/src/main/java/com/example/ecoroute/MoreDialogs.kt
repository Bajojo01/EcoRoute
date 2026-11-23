package com.example.ecoroute

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.runtime.Composable

// Popup na may check at isang "Done" button (Changes saved, Password updated)
@Composable
fun SuccessDialog(title: String, onDone: () -> Unit) {
    StatusDialog(Icons.Filled.Check, title, onDone) {
        GreenButton(text = "Done", onClick = onDone)
    }
}

// Popup na may tandang padamdam at 2 button.
// Gagamitin sa Discard Changes?, Log out, at Delete account.
// primary = green na button sa taas, secondary = outline na button sa baba
@Composable
fun ConfirmDialog(
    title: String,
    primaryText: String,
    secondaryText: String,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    StatusDialog(Icons.Filled.PriorityHigh, title, onPrimary) {
        GreenButton(text = primaryText, onClick = onPrimary)
        OutlineGreenButton(text = secondaryText, onClick = onSecondary)
    }
}