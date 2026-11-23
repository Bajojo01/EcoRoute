package com.example.ecoroute


import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground

// Listahan ng waste category
private val wasteCategories = listOf(
    "Plastic", "Paper", "Glass", "Metal", "Organic", "Electronic", "Other"
)

@Composable
fun ReportScreen(onGoToHistory: () -> Unit) {

    // Mga tinype / pinili ng user
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var category by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var volume by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Alin sa mga popup ang nakabukas
    var showReview by remember { mutableStateOf(false) }
    var showSubmitted by remember { mutableStateOf(false) }
    var showMissing by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    // Burahin lahat
    fun clearForm() {
        imageUri = null
        category = ""
        location = ""
        volume = ""
        notes = ""
    }

    // Pang-bukas ng gallery
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUri = uri
    }

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Submit report")

        // Form (pwedeng i-scroll)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // img
            Text(text = "Image", color = AuthGreen, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AuthGreen)
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri == null) {
                    Text(text = "PHOTO", color = PageBackground, fontSize = 12.sp)
                } else {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Piniling larawan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            CategoryField(
                label = "Waste category",
                value = category,
                options = wasteCategories,
                onSelect = { category = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            ReportTextField(
                label = "Location",
                value = location,
                onValueChange = { location = it },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Location",
                        tint = AuthGreen
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            ReportTextField(
                label = "Estimated volume",
                value = volume,
                onValueChange = { volume = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            ReportTextField(
                label = "Report notes (optional)",
                value = notes,
                onValueChange = { notes = it },
                singleLine = false,
                modifier = Modifier.height(110.dp)
            )
        }

        // Mga button sa baba ng form
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            GreenButton(text = "Submit report") {
                // Kulang kung may blangko (maliban sa notes)
                val missing = imageUri == null || category.isBlank() ||
                        location.isBlank() || volume.isBlank()
                if (missing) showMissing = true else showReview = true
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlineGreenButton(text = "Discard") { showDiscard = true }
        }
    }

    // popup
    if (showMissing) {
        MissingInfoDialog(onBack = { showMissing = false })
    }

    if (showDiscard) {
        DiscardDialog(
            onKeepEditing = { showDiscard = false },
            onDiscard = {
                clearForm()
                showDiscard = false
            }
        )
    }

    if (showReview) {
        ReviewSheet(
            category = category,
            volume = volume,
            location = location,
            onSubmit = {
                // database
                ReportRepository.addReport(
                    imageUri = imageUri?.toString(),
                    category = category,
                    volume = volume,
                    location = location,
                    notes = notes
                )
                showReview = false
                showSubmitted = true
            },
            onEdit = { showReview = false }
        )
    }

    if (showSubmitted) {
        SubmittedDialog(
            onGoToHistory = {
                clearForm()
                showSubmitted = false
                onGoToHistory()
            },
            onNewReport = {
                clearForm()
                showSubmitted = false
            }
        )
    }
}

// Text field na may label sa taas
@Composable
fun ReportTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuthGreen,
                unfocusedBorderColor = AuthGreen,
                cursorColor = AuthGreen
            )
        )
    }
}

// dropdown
@Composable
fun CategoryField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))

        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,          // hindi tina-type, pinipili lang
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuthGreen,
                    unfocusedBorderColor = AuthGreen,
                    cursorColor = AuthGreen
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
