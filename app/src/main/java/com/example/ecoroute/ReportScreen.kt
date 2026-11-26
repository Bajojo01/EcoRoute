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
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.IconButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

// static list shown in the dropdown
private val wasteCategories = listOf(
    "Plastic", "Paper", "Glass", "Metal", "Organic", "Electronic",
    "Hazardous", "Construction debris", "Mixed waste", "Other"
)

@Composable
fun ReportScreen(onSubmitted: (Int) -> Unit) {

    val context = LocalContext.current

    // rememberSaveable keeps the photo if the screen rotates while the camera is open
    var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) } // file the camera saves into
    var category by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }   // set by the map
    var longitude by remember { mutableStateOf<Double?>(null) }  // set by the map
    var volume by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var showMap by remember { mutableStateOf(false) }
    var hasLocationPermission by remember { mutableStateOf(false) }

    // Alin sa mga popup ang nakabukas
    var showReview by remember { mutableStateOf(false) }
    var showMissing by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }       // true while uploading
    var showSubmitFailed by remember { mutableStateOf(false) }

    // Burahin lahat
    fun clearForm() {
        imageUri = null
        category = ""
        location = ""
        latitude = null
        longitude = null
        volume = ""
        notes = ""
    }

    // opens the phone's camera app and saves the photo into cameraUri
    // there is no gallery picker anymore, so only a fresh photo can be used
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        // success is false if the user backed out of the camera
        if (success) imageUri = cameraUri
    }
    // asks for location permission, then opens the map whatever the answer is
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermission = results.values.any { it }
        showMap = true   // if denied, the user can still move the map by hand
    }

    // opens the map right away if permission is already given, otherwise asks first
    fun openMap() {
        val alreadyGranted =
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        if (alreadyGranted) {
            hasLocationPermission = true
            showMap = true
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // makes an empty temp file for the photo, then launches the camera
    fun openCamera() {
        val photoFolder = File(context.cacheDir, "reportPhotos").apply { mkdirs() }
        val photoFile = File.createTempFile("report_", ".jpg", photoFolder)
        // FileProvider lets the camera app write into our private file
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", photoFile
        )
        cameraUri = uri
        cameraLauncher.launch(uri)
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
                    .clickable { openCamera() },
                    contentAlignment = Alignment.Center
                ) {
                if (imageUri == null) {
                    Text(text = "Tap to take a photo", color = PageBackground, fontSize = 12.sp)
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
                onValueChange = { category = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Box {
                ReportTextField(
                    label = "Location",
                    value = location,
                    onValueChange = {},          // can't be typed, only set by the map
                    readOnly = true,
                    placeholder = "Tap to pick on the map",
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Location",
                            tint = AuthGreen
                        )
                    }
                )
                // invisible layer on top, so tapping anywhere on the field opens the map
                Box(modifier = Modifier.matchParentSize().clickable { openMap() })
            }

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
                        location.isBlank() || volume.isBlank() ||
                        latitude == null || longitude == null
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
            isSubmitting = isSubmitting,
            onSubmit = {
                val photo = imageUri
                if (photo != null && !isSubmitting) {
                    isSubmitting = true
                    scope.launch {
                        // saves the report and returns its id (null if it failed)
                        val newReportId = ReportRepository.submitReport(
                            context = context,
                            photoUri = photo,
                            category = category,
                            volume = volume,
                            location = location,
                            notes = notes,
                            latitude = latitude ?: 0.0,
                            longitude = longitude ?: 0.0
                        )
                        isSubmitting = false
                        showReview = false
                        if (newReportId != null) {
                            clearForm()                // empty the form
                            onSubmitted(newReportId)   // go to history and open this report
                        } else {
                            showSubmitFailed = true
                        }
                    }
                }
            },
            onEdit = { showReview = false }
        )
    }

    if (showSubmitFailed) {
        AuthErrorDialog(title = "Submit failed, try again") { showSubmitFailed = false }
    }

    // map popup: when confirmed, the address and coordinates fill the form
    if (showMap) {
        MapPickerDialog(
            hasLocationPermission = hasLocationPermission,
            onConfirm = { lat, lon, address ->
                latitude = lat
                longitude = lon
                location = address
                showMap = false
            },
            onCancel = { showMap = false }
        )
    }
}

// text field with a label on top, typed text is black
@Composable
fun ReportTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    readOnly: Boolean = false, // true = user can't type (used by location)
    placeholder: String = "",  // gray hint when the field is empty
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            readOnly = readOnly,
            placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            trailingIcon = trailingIcon,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = AuthGreen,
                unfocusedBorderColor = AuthGreen,
                cursorColor = AuthGreen
            )
        )
    }
}

// dropdown
// category field: the user can type, or tap the arrow to pick from the list
@Composable
fun CategoryField(
    label: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))

        Box {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,   // typing is allowed
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                // the arrow opens the dropdown, the rest of the field stays typeable
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = "Show categories",
                            tint = AuthGreen
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,     // typed text is black
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = AuthGreen,
                    unfocusedBorderColor = AuthGreen,
                    cursorColor = AuthGreen
                )
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueChange(option)   // fills the field with the picked value
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}


