package com.example.genuinecheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.genuinecheck.ui.components.AppBottomBar
import com.example.genuinecheck.ui.screens.BrandAuthSelectionScreen
import com.example.genuinecheck.ui.screens.HistoryScreen
import com.example.genuinecheck.ui.screens.ManufacturerLoginScreen
import com.example.genuinecheck.ui.screens.ManufacturerSignupScreen
import com.example.genuinecheck.ui.screens.ProfileScreen
import com.example.genuinecheck.ui.screens.VerificationStatusScreen
import com.example.genuinecheck.ui.theme.GenuineCheckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GenuineCheckTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val navController = rememberNavController()

                val checkBrandPortalAccess: () -> Unit = {
                    if (!sessionManager.isLoggedIn()) {
                        navController.navigate("brand_auth")
                    } else {
                        val status = sessionManager.getStatus()
                        if (status.equals("approved", ignoreCase = true)) {
                            navController.navigate("register")
                        } else {
                            navController.navigate("status")
                        }
                    }
                }

                Scaffold(
                    bottomBar = {
                        AppBottomBar(navController = navController)
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        composable("home") {
                            HomeScreen(
                                onNavigateToManufacturerPortal = checkBrandPortalAccess,
                                onNavigateToScan = { navController.navigate("scan") }
                            )
                        }

                        composable("brand_auth") {
                            BrandAuthSelectionScreen(
                                onNavigateToLogin = { navController.navigate("login") },
                                onNavigateToSignup = { navController.navigate("signup") },
                                onNavigateToHome = { navController.navigate("home") }
                            )
                        }

                        composable("login") {
                            ManufacturerLoginScreen(
                                onNavigateToSignup = { navController.navigate("signup") },
                                onNavigateToHome = { navController.navigate("brand_auth") },
                                onLoginSuccess = { status ->
                                    if (status.equals("approved", ignoreCase = true)) {
                                        navController.navigate("register") {
                                            popUpTo("home")
                                        }
                                    } else {
                                        navController.navigate("status") {
                                            popUpTo("home")
                                        }
                                    }
                                }
                            )
                        }

                        composable("signup") {
                            ManufacturerSignupScreen(
                                onNavigateToLogin = { navController.navigate("login") },
                                onSignupSuccess = {
                                    navController.navigate("status") {
                                        popUpTo("home")
                                    }
                                }
                            )
                        }

                        composable("status") {
                            VerificationStatusScreen(
                                onNavigateToProductRegistration = {
                                    navController.navigate("register") {
                                        popUpTo("home")
                                    }
                                },
                                onLogout = {
                                    navController.navigate("home") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }

                        composable("register") {
                            RegisterProductScreen(
                                onBack = { navController.navigate("home") }
                            )
                        }

                        composable("scan") {
                            ScanProductScreen(
                                onBack = { navController.navigate("home") }
                            )
                        }

                        composable("history") {
                            HistoryScreen(
                                onNavigateBack = { navController.navigate("home") }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                onNavigateToBrandPortal = checkBrandPortalAccess,
                                onLogout = {
                                    navController.navigate("home") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
