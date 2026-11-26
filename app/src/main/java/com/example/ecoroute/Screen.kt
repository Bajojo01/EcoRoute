package com.example.ecoroute

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    object Report : Screen(
        "report", "Report",
        Icons.Outlined.Description, Icons.Filled.Description
    )
    object ReportHistory : Screen(
        "report_history", "Report history",
        Icons.Outlined.History, Icons.Filled.History
    )
    object More : Screen(
        "more", "More",
        Icons.Outlined.MoreHoriz, Icons.Filled.MoreHoriz
    )
}

// Address ng Login at Sign up
object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"

    // Report history
    const val HISTORY_LIST = "report_history/list/{filter}"
    fun historyList(filter: String) = "report_history/list/$filter"
    const val HISTORY_DETAIL = "report_history/detail/{id}"
    fun historyDetail(id: Int) = "report_history/detail/$id"

    // More (nagsisimula sa "more/" para naka-highlight pa rin ang More tab)
    const val MORE_ACCOUNT = "more/account"
    const val MORE_PERSONAL = "more/personal"
    const val MORE_PASSWORD = "more/password"
    const val MORE_ABOUT = "more/about"
    const val MORE_TERMS = "more/terms"
    const val MORE_PRIVACY = "more/privacy"
}