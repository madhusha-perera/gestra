package com.example.app.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.app.data.AppPreferences
import com.example.app.data.Contact
import com.example.app.ui.splash.SplashScreen
import com.example.app.ui.auth.ThemeSelectionScreen
import com.example.app.ui.auth.RegisterScreen
import com.example.app.ui.home.HomeScreen
import com.example.app.ui.chat.*
import com.example.app.ui.home.ThemeSettingsScreen
import com.example.app.ui.home.AccountScreen
import com.example.app.ui.contacts.AddContactScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val contactList = remember { mutableStateListOf<Contact>() }

    // State Observers from DataStore
    val isThemeSelected by AppPreferences.isThemeSelected(context).collectAsState(initial = false)
    val isDarkMode by AppPreferences.isDarkMode(context).collectAsState(initial = false)
    val currentEmail by AppPreferences.getUserEmail(context).collectAsState(initial = "")
    val currentUser = FirebaseAuth.getInstance().currentUser

    // The start destination logic
    val startDestination = when {
        currentUser != null -> "home"
        !isThemeSelected -> "splash"
        else -> "register"
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. Splash Screen - Matched to your SplashScreen.kt parameters
        composable("splash") {
            SplashScreen(
                isFirstLaunch = !isThemeSelected,
                onNavigateToTheme = { navController.navigate("theme_selection") },
                onNavigateToHome = { navController.navigate("register") }
            )
        }

        // 2. Theme Selection - Matched to your ThemeSelectionScreen.kt
        composable("theme_selection") {
            ThemeSelectionScreen(
                onThemeSelected = { isDark ->
                    scope.launch { AppPreferences.setDarkMode(context, isDark) }
                },
                onNavigateNext = {
                    scope.launch {
                        AppPreferences.setThemeSelectionDone(context)
                        navController.navigate("register") {
                            popUpTo("theme_selection") { inclusive = true }
                        }
                    }
                }
            )
        }

        // 3. Registration
        composable("register") {
            RegisterScreen(onRegisterSuccess = { email ->
                scope.launch { AppPreferences.setUserEmail(context, email) }
                navController.navigate("home") {
                    popUpTo("register") { inclusive = true }
                }
            })
        }

        // 4. Home Screen - Matched to your HomeScreen.kt
        composable("home") {
            HomeScreen(
                contacts = contactList,
                onAddContact = { navController.navigate("add_contact") },
                onNavigateToTheme = { navController.navigate("theme_settings") },
                onNavigateToAccount = { navController.navigate("account") },
                onLogout = {
                    scope.launch {
                        FirebaseAuth.getInstance().signOut()
                        AppPreferences.logout(context)
                        navController.navigate("register") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                onContactClick = { contactName ->
                    navController.navigate("chat/$contactName")
                }
            )
        }

        // 5. Account Screen - Matched to your AccountScreen.kt
        composable("account") {
            AccountScreen(
                currentEmail = currentEmail,
                onEmailChanged = { newEmail ->
                    scope.launch { AppPreferences.setUserEmail(context, newEmail) }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 6. Theme Settings - Matched to your ThemeSettingsScreen.kt
        composable("theme_settings") {
            ThemeSettingsScreen(
                currentDarkMode = isDarkMode,
                onThemeSelected = { isDark ->
                    scope.launch { AppPreferences.setDarkMode(context, isDark) }
                },
                onApply = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // 7. Add Contact
        composable("add_contact") {
            AddContactScreen(
                onBack = { navController.popBackStack() },
                onContactAdded = { newContact ->
                    contactList.add(newContact)
                    navController.popBackStack()
                }
            )
        }

        // 8. Chat & Video Flow (With Dynamic Arguments)
        composable(
            route = "chat/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { entry ->
            val name = entry.arguments?.getString("contactName") ?: ""
            ChatScreen(
                contactName = name,
                onBack = { navController.popBackStack() },
                onVideoCall = { navController.navigate("outgoing_call/$name") }
            )
        }

        composable(
            route = "outgoing_call/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { entry ->
            val name = entry.arguments?.getString("contactName") ?: ""
            OutgoingCallScreen(
                contactName = name,
                onCancelCall = { navController.popBackStack() }
            )
        }

        composable(
            route = "no_answer/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { entry ->
            val name = entry.arguments?.getString("contactName") ?: ""
            NoAnswerScreen(
                contactName = name,
                onRetry = {
                    navController.popBackStack()
                    navController.navigate("outgoing_call/$name")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "incoming_call/{callerName}",
            arguments = listOf(navArgument("callerName") { type = NavType.StringType })
        ) { entry ->
            val name = entry.arguments?.getString("callerName") ?: ""
            IncomingCallScreen(
                callerName = name,
                onAnswer = { navController.navigate("video_call/$name") },
                onDecline = { navController.popBackStack() }
            )
        }

        composable(
            route = "video_call/{contactName}",
            arguments = listOf(navArgument("contactName") { type = NavType.StringType })
        ) { entry ->
            val name = entry.arguments?.getString("contactName") ?: ""
            VideoCallScreen(
                contactName = name,
                onEndCall = { navController.popBackStack() }
            )
        }
    }
}