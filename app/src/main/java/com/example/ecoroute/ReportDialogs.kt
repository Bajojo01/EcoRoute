package com.example.ecoroute

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground
import com.example.ecoroute.ui.theme.TextDark
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextAlign

// Buttons
@Composable
fun OutlineGreenButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, AuthGreen),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AuthGreen)
    ) {
        Text(text = text, fontWeight = FontWeight.Bold)
    }
}


// Gagamitin to ng 3 popup
@Composable
fun StatusDialog(
    icon: ImageVector,
    title: String,
    onDismiss: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PageBackground, RoundedCornerShape(16.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(AuthGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                color = AuthGreen,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            buttons()
        }
    }
}


@Composable
fun MissingInfoDialog(onBack: () -> Unit) {
    StatusDialog(Icons.Filled.PriorityHigh, "Missing information", onBack) {
        GreenButton(text = "Back", onClick = onBack)
    }
}


@Composable
fun DiscardDialog(onKeepEditing: () -> Unit, onDiscard: () -> Unit) {
    StatusDialog(Icons.Filled.PriorityHigh, "Discard report?", onKeepEditing) {
        GreenButton(text = "Keep editing", onClick = onKeepEditing)
        OutlineGreenButton(text = "Discard", onClick = onDiscard)
    }
}

// Popup: na-submit na
@Composable
fun SubmittedDialog(onGoToHistory: () -> Unit, onNewReport: () -> Unit) {
    StatusDialog(Icons.Filled.Check, "Report submitted", onNewReport) {
        GreenButton(text = "Go to report history", onClick = onGoToHistory)
        OutlineGreenButton(text = "New report", onClick = onNewReport)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSheet(
    category: String,
    volume: String,
    location: String,
    isSubmitting: Boolean = false,   // true while the report is uploading
    onSubmit: () -> Unit,
    onEdit: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onEdit,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PageBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "Review your report",
                color = AuthGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            ReviewRow(label = "Category", value = category)
            ReviewRow(label = "Estimated volume", value = volume)
            ReviewRow(label = "Location", value = location)

            Spacer(modifier = Modifier.height(24.dp))
            GreenButton(
                text = if (isSubmitting) "Submitting..." else "Submit report",
                onClick = onSubmit
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlineGreenButton(text = "Edit", onClick = onEdit)
        }
    }
}


// Isang linya sa review: label sa kaliwa, value sa kanan
@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Tiyak na lapad ng label, kaya hindi ito madidikitan ng value
        Text(
            text = label,
            color = AuthGreen,
            fontSize = 12.sp,
            modifier = Modifier.width(120.dp)
        )

        // Ang value ang kukuha ng natitirang espasyo, nakalinya sa kanan
        Text(
            text = value,
            color = TextDark,
            fontSize = 12.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}