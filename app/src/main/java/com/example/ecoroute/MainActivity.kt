package com.example.ecoroute

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecoroute.ui.theme.EcoRouteTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.example.ecoroute.ui.theme.AuthGreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // true only when the app is opened fresh (not when the screen rotates)
        val isFreshLaunch = savedInstanceState == null
        setContent {
            EcoRouteTheme {
                // Taga-lipat ng page
                val navController = rememberNavController()
                val context = LocalContext.current
                val scope = rememberCoroutineScope()

                // decided once when the app opens: Login or Report
                var startDestination by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    // wait until supabase finishes loading the saved session
                    val status = supabase.auth.sessionStatus
                        .first { it !is SessionStatus.Initializing }
                    var loggedIn = status is SessionStatus.Authenticated

                    // remember me is off: ask for login again on a fresh app launch
                    if (loggedIn && isFreshLaunch && !AppSettings.isRememberMe(context)) {
                        supabase.auth.signOut()
                        loggedIn = false
                    }
                    startDestination = if (loggedIn) Screen.Report.route else Routes.LOGIN
                }

                // Alamin kung anong page ang nakabukas
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                // Ipakita ang bottom bar sa lahat ng page maliban sa Log in at Sign up
                val showBottomBar = currentRoute != null &&
                        currentRoute != Routes.LOGIN &&
                        currentRoute != Routes.SIGNUP

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0.dp),
                    bottomBar = { if (showBottomBar) AppBottomBar(navController) }
                ) { innerPadding ->

                    // EDIT 1: add these lines right after "{ innerPadding ->"
                    val start = startDestination
                    if (start == null) {
                        // loading circle while the saved login is being checked
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator(color = AuthGreen) }
                    } else {

                        NavHost(
                            navController = navController,
                            startDestination = start,   // EDIT 2: was Routes.LOGIN
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // ---------- Log in ----------
                            composable(Routes.LOGIN) {
                                LoginScreen(
                                    onLoginSuccess = {
                                        navController.navigate(Screen.Report.route) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }
                                    },
                                    onSignUpClick = { navController.navigate(Routes.SIGNUP) }
                                )
                            }

                            // ---------- Sign up ----------
                            composable(Routes.SIGNUP) {
                                SignUpScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onSignUpSuccess = {
                                        navController.navigate(Screen.Report.route) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }
                                    },
                                    onLogInClick = { navController.popBackStack() }
                                )
                            }

                            // ---------- Report ----------
                            composable(Screen.Report.route) {
                                ReportScreen(
                                    onSubmitted = { reportId ->
                                        // 1. open the Report history tab
                                        navController.navigate(Screen.ReportHistory.route) {
                                            popUpTo(Screen.Report.route)
                                            launchSingleTop = true
                                        }
                                        // 2. then open the new report's details on top of it
                                        navController.navigate(Routes.historyDetail(reportId))
                                    }
                                )
                            }

                            // ---------- Report history: 6 na card ----------
                            composable(Screen.ReportHistory.route) {
                                ReportHistoryScreen(
                                    onCategoryClick = { key ->
                                        navController.navigate(Routes.historyList(key))
                                    }
                                )
                            }

                            // ---------- Listahan ng reports ----------
                            composable(
                                route = Routes.HISTORY_LIST,
                                arguments = listOf(navArgument("filter") {
                                    type = NavType.StringType
                                })
                            ) { entry ->
                                val filter = entry.arguments?.getString("filter") ?: "all"
                                ReportListScreen(
                                    filter = filter,
                                    onBack = { navController.popBackStack() },
                                    onReportClick = { id ->
                                        navController.navigate(Routes.historyDetail(id))
                                    }
                                )
                            }

                            // ---------- Detalye ng report ----------
                            composable(
                                route = Routes.HISTORY_DETAIL,
                                arguments = listOf(navArgument("id") { type = NavType.IntType })
                            ) { entry ->
                                val id = entry.arguments?.getInt("id") ?: -1
                                ReportDetailScreen(
                                    reportId = id,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            // ---------- More ----------
                            composable(Screen.More.route) {
                                MoreScreen(
                                    onMyAccountClick = { navController.navigate(Routes.MORE_ACCOUNT) },
                                    onAboutClick = { navController.navigate(Routes.MORE_ABOUT) },
                                    onTermsClick = { navController.navigate(Routes.MORE_TERMS) },
                                    onPrivacyClick = { navController.navigate(Routes.MORE_PRIVACY) }
                                )
                            }

// each page uses the same InfoScreen, only the title and text are different
                            composable(Routes.MORE_ABOUT) {
                                InfoScreen(title = "About EcoRoute", sections = aboutSections,
                                    onBack = { navController.popBackStack() })     // back arrow goes to More
                            }
                            composable(Routes.MORE_TERMS) {
                                InfoScreen(title = "Terms and Conditions", sections = termsSections,
                                    onBack = { navController.popBackStack() })
                            }
                            composable(Routes.MORE_PRIVACY) {
                                InfoScreen(title = "Privacy Statements", sections = privacySections,
                                    onBack = { navController.popBackStack() })
                            }

// ---------- My account ----------
                            composable(Routes.MORE_ACCOUNT) {
                                MyAccountScreen(
                                    onBack = { navController.popBackStack() },
                                    onPersonalDetailsClick = { navController.navigate(Routes.MORE_PERSONAL) },
                                    onLogout = {
                                        scope.launch {
                                            // ends the saved session, otherwise the app logs in again on next open
                                            supabase.auth.signOut()
                                            ReportRepository.clear()   // don't keep this user's reports in memory
                                            UserProfile.clear()   // don't keep this user's info in memory
                                            navController.navigate(Routes.LOGIN) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    },
                                    onDeleteAccount = {
                                        ReportRepository.clear()
                                        UserProfile.clear()
                                        navController.navigate(Routes.LOGIN) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            // ---------- Personal details ----------
                            composable(Routes.MORE_PERSONAL) {
                                PersonalDetailsScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}