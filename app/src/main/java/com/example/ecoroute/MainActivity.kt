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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoRouteTheme {
                // Taga-lipat ng page
                val navController = rememberNavController()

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

                    NavHost(
                        navController = navController,
                        startDestination = Routes.LOGIN,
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
                                onGoToHistory = {
                                    navController.navigate(Screen.ReportHistory.route) {
                                        popUpTo(Screen.Report.route)
                                        launchSingleTop = true
                                    }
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
                            arguments = listOf(navArgument("filter") { type = NavType.StringType })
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
                                onMyAccountClick = { navController.navigate(Routes.MORE_ACCOUNT) }
                            )
                        }

// ---------- My account ----------
                        composable(Routes.MORE_ACCOUNT) {
                            MyAccountScreen(
                                onBack = { navController.popBackStack() },
                                onPersonalDetailsClick = { navController.navigate(Routes.MORE_PERSONAL) },
                                onChangePasswordClick = { navController.navigate(Routes.MORE_PASSWORD) },
                                onLogout = {
                                    // Bumalik sa Log in at burahin ang lahat ng history ng pages
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onDeleteAccount = {
                                    // dito ilalagay yung pagdelete ng acc (Firebase)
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

                        // ---------- Change password ----------
                        composable(Routes.MORE_PASSWORD) {
                            ChangePasswordScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}