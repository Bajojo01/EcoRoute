package com.example.ecoroute

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.style.TextOverflow
import com.example.ecoroute.ui.theme.TextDark
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// Gawing mababasang petsa ang numero (hal. "Nov 23, 2026, 3:45 PM")
fun formatDateTime(millis: Long): String =
    SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault()).format(Date(millis))

// Green na kahon para sa larawan. Kapag walang larawan, "PHOTO" ang makikita.
@Composable
fun ReportPhoto(
    uri: String?,
    modifier: Modifier = Modifier,
    zoomable: Boolean = false
) {
    var showFull by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AuthGreen)
            // Pwede lang pindutin kung may larawan at zoomable
            .then(
                if (zoomable && uri != null) Modifier.clickable { showFull = true }
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (uri == null) {
            Text(text = "PHOTO", color = PageBackground, fontSize = 11.sp)
        } else {
            AsyncImage(
                model = uri,
                contentDescription = "Larawan ng report",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (showFull && uri != null) {
        FullScreenImageDialog(uri = uri, onDismiss = { showFull = false })
    }
}

// =============== PAGE 1: Report history (6 na card) ===============
@Composable
fun ReportHistoryScreen(onCategoryClick: (String) -> Unit) {
    // loads this user's reports from supabase every time the page opens
    LaunchedEffect(Unit) { ReportRepository.loadReports() }

    // Listahan ng 6 na card: (key, pangalan, status)
    val cards = listOf(
        Triple("all", "All reports", null),
        Triple("pending", "Pending", ReportStatus.PENDING),
        Triple("under_review", "Under review", ReportStatus.UNDER_REVIEW),
        Triple("in_progress", "In progress", ReportStatus.IN_PROGRESS),
        Triple("resolved", "Resolved", ReportStatus.RESOLVED),
        Triple("not_found", "Not found", ReportStatus.NOT_FOUND)
    )

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Report history")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            cards.forEach { (key, label, status) ->
                HistoryCategoryCard(
                    label = label,
                    count = ReportRepository.countOf(status),
                    onClick = { onCategoryClick(key) }
                )
            }
        }
    }
}

// Isang card: pangalan sa kaliwa, bilang at ">" sa kanan
@Composable
private fun HistoryCategoryCard(label: String, count: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, AuthGreen, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = AuthGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(text = count.toString(), color = AuthGreen, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AuthGreen,
            modifier = Modifier.size(20.dp)
        )
    }
}

// =============== PAGE 2: Listahan ng reports ===============
@Composable
fun ReportListScreen(
    filter: String,
    onBack: () -> Unit,
    onReportClick: (Int) -> Unit
) {
    val reports = ReportRepository.reportsOf(statusFromKey(filter))

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Report history", onBack = onBack)

        if (reports.isEmpty()) {
            // Walang report sa kategoryang ito
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = "No reports yet", color = AuthGreen, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reports, key = { it.id }) { report ->
                    ReportListCard(report = report, onClick = { onReportClick(report.id) })
                }
            }
        }
    }
}

// Isang card sa listahan: photo, location, petsa, category, status
@Composable
private fun ReportListCard(report: Report, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, AuthGreen, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        ReportPhoto(uri = report.imageUri, modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.width(10.dp))

        // weight(1f) = kukunin nito ang natitirang espasyo, kaya hindi na
        // aabot sa status. Kapag mahaba ang location, puputulin ng "..."
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = report.location,
                color = TextDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = formatDateTime(report.submittedAt), color = TextDark, fontSize = 10.sp)
            Text(text = report.category, color = TextDark, fontSize = 10.sp)
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Status sa kanan. Green pa rin para madaling makita.
        Text(text = report.status.label, color = AuthGreen, fontSize = 10.sp)
    }
}

// =============== PAGE 3 at 4: Detalye ng report ===============
// Kapag Resolved ang status, lalabas din ang "Resolution proof".
@Composable
fun ReportDetailScreen(reportId: Int, onBack: () -> Unit) {
    val report = ReportRepository.findById(reportId)

    Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
        AppHeader(title = "Report history", onBack = onBack)

        if (report == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = "Report not found", color = AuthGreen, fontSize = 14.sp)
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Status (maliit na kahon sa taas)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AuthGreen, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = report.status.label, color = AuthGreen, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))
                ReportPhoto(
                    uri = report.imageUri,
                    zoomable = true,
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Kahon ng mga detalye
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AuthGreen, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    InfoRow("Category", report.category)
                    InfoRow("Estimated volume", report.volume)
                    InfoRow("Location", report.location)
                    InfoRow("Report notes", report.notes.ifBlank { "-" })
                    InfoRow("Submitted", formatDateTime(report.submittedAt))
                }

                // Para sa Resolved lang
                if (report.status == ReportStatus.RESOLVED) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Resolution proof", color = AuthGreen, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    ReportPhoto(
                        uri = report.resolutionImageUri,
                        zoomable = true,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val resolvedText = report.resolvedAt?.let { formatDateTime(it) } ?: "-"
                    Text(text = "Resolved: $resolvedText", color = AuthGreen, fontSize = 11.sp)
                }
            }
        }
    }
}

// Isang linya ng detalye: label sa kaliwa, value sa kanan
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(text = label, color = TextDark, fontSize = 11.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = TextDark,
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}