package com.example.ecoroute

import androidx.compose.runtime.mutableStateListOf

// I-set sa false kapag ayaw mo na ng sample reports
private const val ADD_SAMPLE_DATA = true

// Ang mga posibleng status ng report.
// key = ginagamit sa navigation, label = text na makikita
enum class ReportStatus(val key: String, val label: String) {
    PENDING("pending", "Pending"),
    UNDER_REVIEW("under_review", "Under review"),
    IN_PROGRESS("in_progress", "In progress"),
    RESOLVED("resolved", "Resolved"),
    NOT_FOUND("not_found", "Not found")
}

// Hanapin ang status gamit ang key. Ang "all" ay walang status (null).
fun statusFromKey(key: String): ReportStatus? =
    ReportStatus.values().find { it.key == key }

// Isang report
data class Report(
    val id: Int,
    val imageUri: String?,
    val category: String,
    val volume: String,
    val location: String,
    val notes: String,
    val status: ReportStatus = ReportStatus.PENDING,
    val submittedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null,
    val resolutionImageUri: String? = null
)

// Taguan ng lahat ng reports (pansamantala, nasa memory lang)
object ReportRepository {
    val reports = mutableStateListOf<Report>()
    private var nextId = 1

    init {
        if (ADD_SAMPLE_DATA) addSamples()
    }

    // Magdagdag ng bagong report (ang pinakabago ay nasa taas)
    fun addReport(
        imageUri: String?,
        category: String,
        volume: String,
        location: String,
        notes: String
    ) {
        reports.add(
            0,
            Report(
                id = nextId++,
                imageUri = imageUri,
                category = category,
                volume = volume,
                location = location,
                notes = notes
            )
        )
    }

    fun findById(id: Int): Report? = reports.find { it.id == id }

    // Ilan ang report sa isang status (null = lahat)
    fun countOf(status: ReportStatus?): Int =
        if (status == null) reports.size else reports.count { it.status == status }

    // Listahan ng reports sa isang status (null = lahat)
    fun reportsOf(status: ReportStatus?): List<Report> =
        if (status == null) reports.toList() else reports.filter { it.status == status }

    // Sample data para makita ang itsura ng bawat status
    private fun addSamples() {
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        reports.addAll(
            listOf(
                Report(nextId++, null, "Plastic", "2 sacks", "Street, Barangay", "Near the corner", ReportStatus.PENDING, now - 1 * day),
                Report(nextId++, null, "Paper", "1 box", "Street, Barangay", "", ReportStatus.UNDER_REVIEW, now - 2 * day),
                Report(nextId++, null, "Glass", "5 bottles", "Street, Barangay", "Broken glass", ReportStatus.IN_PROGRESS, now - 3 * day),
                Report(nextId++, null, "Organic", "3 sacks", "Street, Barangay", "Smells bad", ReportStatus.RESOLVED, now - 5 * day, now - 4 * day),
                Report(nextId++, null, "Metal", "1 pile", "Street, Barangay", "", ReportStatus.NOT_FOUND, now - 6 * day)
            )
        )
    }
}