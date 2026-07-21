package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.InvitationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: InvitationViewModel = viewModel()
            
            // Collect theme configurations
            val appTheme by viewModel.appThemeSetting.collectAsState()
            val isFirstTimeUser by viewModel.isFirstTimeUser.collectAsState()

            val isDarkTheme = when (appTheme) {
                "Light" -> false
                "Dark" -> true
                else -> isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val startDestination = if (isFirstTimeUser) "splash" else "home"

                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        // 1. Splash & Onboarding Welcome Screen
                        composable("splash") {
                            SplashWelcomeScreen(
                                viewModel = viewModel,
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Home Dashboard Hub
                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToEditor = { id ->
                                    if (id == null) {
                                        navController.navigate("editor")
                                    } else {
                                        navController.navigate("editor?id=$id")
                                    }
                                },
                                onNavigateToDetails = { id ->
                                    navController.navigate("details/$id")
                                },
                                onNavigateToGuests = { id ->
                                    navController.navigate("guests/$id")
                                }
                            )
                        }

                        // 3. Custom Template Editor (Support creating new or editing existing)
                        composable(
                            route = "editor?id={id}",
                            arguments = listOf(
                                navArgument("id") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val idString = backStackEntry.arguments?.getString("id")
                            val id = idString?.toIntOrNull()

                            LaunchedEffect(id) {
                                if (id != null) {
                                    viewModel.selectInvitation(id)
                                }
                            }

                            EditorScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    viewModel.clearEditor()
                                    navController.popBackStack()
                                },
                                onNavigateToDetails = { savedId ->
                                    navController.navigate("details/$savedId") {
                                        popUpTo("home") // Pop edit screens back to home
                                    }
                                }
                            )
                        }

                        // 4. Digital Live Invitation Viewer & Event Countdown page
                        composable(
                            route = "details/{id}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            CardDetailsScreen(
                                viewModel = viewModel,
                                invitationId = id,
                                onNavigateBack = {
                                    viewModel.clearEditor()
                                    navController.popBackStack()
                                },
                                onNavigateToGuests = { gid ->
                                    navController.navigate("guests/$gid")
                                }
                            )
                        }

                        // 5. RSVP & Guest List Manager Screen
                        composable(
                            route = "guests/{id}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            
                            // Let the ViewModel pull the guests for this specific card
                            LaunchedEffect(id) {
                                viewModel.selectInvitation(id)
                            }

                            GuestListScreen(
                                viewModel = viewModel,
                                invitationId = id,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
