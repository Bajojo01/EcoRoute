package com.example.ecoroute

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.time.OffsetDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The possible statuses of a report.
// key = used in navigation, label = text shown (and saved in the database)
enum class ReportStatus(val key: String, val label: String) {
    PENDING("pending", "Pending"),
    UNDER_REVIEW("under_review", "Under review"),
    IN_PROGRESS("in_progress", "In progress"),
    RESOLVED("resolved", "Resolved"),
    NOT_FOUND("not_found", "Not found")
}

// Finds the status using its key. "all" has no status (null).
fun statusFromKey(key: String): ReportStatus? =
    ReportStatus.values().find { it.key == key }

// Finds the status from the text saved in the database (e.g. "Under review")
fun statusFromLabel(label: String): ReportStatus =
    ReportStatus.values().find { it.label.equals(label, ignoreCase = true) }
        ?: ReportStatus.PENDING

// One report, as the screens use it
data class Report(
    val id: Int,                          // report_id from the database
    val imageUri: String?,                // photo link from supabase storage
    val category: String,
    val volume: String,
    val location: String,                 // readable address
    val notes: String,
    val status: ReportStatus = ReportStatus.PENDING,
    val submittedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null,
    val resolutionImageUri: String? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

// The row we insert into waste_report_tbl
// (user_id_report, status and date_time_submitted are filled by the database)
@Serializable
data class NewReport(
    val img: String,
    val category: String,
    @SerialName("estimated_volume") val estimatedVolume: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("report_notes") val reportNotes: String?,
    @SerialName("location_address") val locationAddress: String
)

// A row we read back from waste_report_tbl
@Serializable
data class WasteReportRow(
    @SerialName("report_id") val reportId: Int,
    val img: String,
    val category: String,
    @SerialName("estimated_volume") val estimatedVolume: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("report_notes") val reportNotes: String? = null,
    @SerialName("location_address") val locationAddress: String? = null,
    @SerialName("date_time_submitted") val dateTimeSubmitted: String,
    val status: String,
    @SerialName("resolution_proof") val resolutionProof: String? = null
)

// Holds the logged-in user's reports (loaded from supabase)
object ReportRepository {
    val reports = mutableStateListOf<Report>()

    // Uploads the photo, then saves the report row.
    // Returns the new report's id, or null if something failed.
    suspend fun submitReport(
        context: Context,
        photoUri: Uri,
        category: String,
        volume: String,
        location: String,
        notes: String,
        latitude: Double,
        longitude: Double
    ): Int? = withContext(Dispatchers.IO) {
        try {
            // 1. read the photo from the camera file
            val photoBytes = context.contentResolver.openInputStream(photoUri)
                ?.use { it.readBytes() }
                ?: throw Exception("Cannot read the photo")

            // 2. upload it to the bucket (unique name so nothing gets overwritten)
            val authId = supabase.auth.currentUserOrNull()?.id
                ?: throw Exception("Not logged in")
            val photoPath = "$authId/${System.currentTimeMillis()}.jpg"
            val bucket = supabase.storage.from("report-photos")
            bucket.upload(photoPath, photoBytes)
            val photoUrl = bucket.publicUrl(photoPath)

            // 3. save the report row and get the saved row back (we need its id)
            val saved = supabase.from("waste_report_tbl").insert(
                NewReport(
                    img = photoUrl,
                    category = category,
                    estimatedVolume = volume,
                    latitude = latitude,
                    longitude = longitude,
                    reportNotes = notes.ifBlank { null },
                    locationAddress = location
                )
            ) { select() }.decodeSingle<WasteReportRow>()

            // 4. add it to the top of the list so the detail page can find it right away
            withContext(Dispatchers.Main) { reports.add(0, saved.toReport()) }

            saved.reportId
        } catch (e: Exception) {
            // see the real reason in Logcat (search "EcoRoute")
            Log.e("EcoRoute", "Submit failed", e)
            null
        }
    }

    // Loads this user's reports, newest first (the database only returns their own)
    suspend fun loadReports() {
        try {
            val rows = supabase.from("waste_report_tbl")
                .select { order("date_time_submitted", Order.DESCENDING) }
                .decodeList<WasteReportRow>()
            reports.clear()
            reports.addAll(rows.map { it.toReport() })
        } catch (e: Exception) {
            Log.e("EcoRoute", "Load reports failed", e)
        }
    }

    // Called on logout so the next user doesn't see these reports
    fun clear() {
        reports.clear()
    }

    fun findById(id: Int): Report? = reports.find { it.id == id }

    // How many reports in a status (null = all)
    fun countOf(status: ReportStatus?): Int =
        if (status == null) reports.size else reports.count { it.status == status }

    // Reports in a status (null = all)
    fun reportsOf(status: ReportStatus?): List<Report> =
        if (status == null) reports.toList() else reports.filter { it.status == status }

    // Converts a database row into the Report the screens already use
    private fun WasteReportRow.toReport() = Report(
        id = reportId,
        imageUri = img,
        category = category,
        volume = estimatedVolume,
        location = locationAddress ?: "$latitude, $longitude",
        notes = reportNotes ?: "",
        status = statusFromLabel(status),
        submittedAt = parseTime(dateTimeSubmitted),
        resolvedAt = null,   // no resolved-date column yet
        resolutionImageUri = resolutionProof,
        latitude = latitude,
        longitude = longitude
    )

    // "2026-11-26T08:15:30+00:00" -> milliseconds
    private fun parseTime(text: String): Long =
        try {
            OffsetDateTime.parse(text).toInstant().toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
}