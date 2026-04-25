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
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import android.util.Log // Fixes 'Log'
import com.google.firebase.firestore.FirebaseFirestore // Fixes 'db'
import com.google.firebase.firestore.toObject // Fixes 'toObject'
import com.google.firebase.firestore.DocumentSnapshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier


@Composable
fun AppNavigation(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val contactList = remember { mutableStateListOf<Contact>() }

    val isThemeSelected by AppPreferences.isThemeSelected(context).collectAsState(initial = false)
    val currentEmail by AppPreferences.getUserEmail(context).collectAsState(initial = "")
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val isDarkMode by AppPreferences.isDarkMode(context).collectAsState(initial = false)
    var selectedContactId by remember { mutableStateOf("") }
    var incomingCallData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var showModeSelection by remember { mutableStateOf(false) }
    var selectedContactName by remember { mutableStateOf("") }



    // Your logic for startDestination remains the same
    val startDestination = when {
        currentUser != null -> "home"
        !isThemeSelected -> "splash"
        else -> "register"
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            // Listen to your specific sub-collection
            db.collection("users").document(currentUser.uid).collection("contacts")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("Firestore", "Error fetching contacts: ${error.message}")
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        contactList.clear() // Clear old local data
                        for (doc in snapshot.documents) {
                            val contact = doc.toObject(Contact::class.java)
                            if (contact != null) {
                                contactList.add(contact) // Add the live database data
                            }
                        }
                    }
                }
        }
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            db.collection("calls").document(currentUser.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val status = snapshot.getString("status")
                        val callerName = snapshot.getString("callerName") ?: "Unknown"

                        if (status == "ringing") {
                            // Device B detects a call and shows the Incoming Screen
                            navController.navigate("incoming_call/$callerName")
                        }
                    }
                }
        }
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            db.collection("calls").document(currentUser.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val status = snapshot.getString("status")
                        val currentRoute = navController.currentDestination?.route

                        if (status == "ringing") {
                            // 🔥 Critical Check: Only navigate if we aren't already there!
                            if (currentRoute?.contains("incoming_call") != true) {
                                val callerName = snapshot.getString("callerName") ?: "Someone"
                                navController.navigate("incoming_call/$callerName")
                            }
                        } else if (status == "missed" || status == "declined" || status == "ended") {
                            // Dismiss the screen if the caller hung up or call ended
                            if (currentRoute?.contains("incoming_call") == true ||
                                currentRoute?.contains("video_call") == true) {
                                navController.popBackStack("home", inclusive = false)
                            }
                        }
                    }
                }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("splash") {
            SplashScreen(
                isFirstLaunch = !isThemeSelected,
                onNavigateToTheme = { navController.navigate("theme_selection") },
                onNavigateToHome = { navController.navigate("register") }
            )
        }

        composable("theme_selection") {
            ThemeSelectionScreen(
                onThemeSelected = { isDark ->
                    scope.launch { AppPreferences.setDarkMode(context, isDark) }
                },
                onNavigateNext = {
                    scope.launch {
                        AppPreferences.setThemeSelectionDone(context)
                        navController.navigate("register")
                    }
                }
            )
        }


        composable("register") {
            RegisterScreen(onRegisterSuccess = { email ->
                scope.launch { AppPreferences.setUserEmail(context, email) }
                navController.navigate("home") { popUpTo("register") { inclusive = true } }
            })
        }

        // FIXED: Combined the duplicates into one clean Home route
        composable("home") {
            // State to control the selection popup

            var selectedMode by remember { mutableStateOf("GESTURE") } // Default choice


            HomeScreen(
                contacts = contactList,
                onAddContact = { navController.navigate("add_contact") },
                onNavigateToTheme = { navController.navigate("theme_settings") },
                onNavigateToAccount = { navController.navigate("account") },
                onLogout = {
                    scope.launch {
                        FirebaseAuth.getInstance().signOut()
                        AppPreferences.logout(context)
                        navController.navigate("register") { popUpTo("home") { inclusive = true } }
                    }
                },
                onContactClick = { id, name ->
                    selectedContactId = id // This updates the top-level variable
                    selectedContactName = name
                    showModeSelection = true
                }
            )

            // Selection Popup (AlertDialog for simplicity, or use ModalBottomSheet)
            if (showModeSelection) {
                AlertDialog(
                    onDismissRequest = { showModeSelection = false },
                    title = { Text("Call $selectedContactName") },
                    text = {
                        Column {
                            Text("Select your communication mode:")
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedMode == "GESTURE", onClick = { selectedMode = "GESTURE" })
                                Text("Gesture (Sign Language)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedMode == "SPEECH", onClick = { selectedMode = "SPEECH" })
                                Text("Speech")
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            showModeSelection = false
                            val targetUid = selectedContactId // Make sure you captured the ID too!

                            // 1. Tell Firestore we are calling this person
                            val callData = hashMapOf(
                                "callerName" to (currentUser?.displayName ?: "Someone"),
                                "callerId" to currentUser?.uid,
                                "status" to "ringing",
                                "mode" to selectedMode
                            )

                            db.collection("calls").document(targetUid).set(callData)

                            // 2. Navigate to your outgoing screen
                            navController.navigate("outgoing_call/$selectedContactName/$selectedMode")
                        }) { Text("Proceed") }

                    },
                    dismissButton = {
                        TextButton(onClick = { showModeSelection = false }) { Text("Cancel") }
                    }
                )
            }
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

        composable("chat/{contactId}/{contactName}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("contactId") ?: ""
            val name = backStackEntry.arguments?.getString("contactName") ?: ""

            ChatScreen(
                contactId = id,
                contactName = name,
                onBack = { navController.popBackStack() },
                onVideoCall = { selectedMode ->
                    // 🔥 This sends the mode to the VideoCallScreen
                    navController.navigate("video_call/$name/$selectedMode")
                }
            )

        }

        composable(
            route = "outgoing_call/{contactName}/{mode}",
            arguments = listOf(
                navArgument("contactName") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) { entry ->
            val name = entry.arguments?.getString("contactName") ?: ""

            OutgoingCallScreen(
                contactName = name,
                onCancelCall = {
                    scope.launch {
                        // Now selectedContactId is recognized and holds the correct UID!
                        if (selectedContactId.isNotEmpty()) {
                            db.collection("calls")
                                .document(selectedContactId)
                                .update("status", "missed")
                                .addOnSuccessListener {
                                    navController.popBackStack()
                                }
                                .addOnFailureListener {
                                    navController.popBackStack()
                                }
                        } else {
                            navController.popBackStack()
                        }
                    }
                },
                onCallConnected = { /* navigate to video_call */ }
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
                onAnswer = {
                    // 1. Tell Device A we answered
                    db.collection("calls").document(currentUser?.uid ?: "").update("status", "answered")

                    // 2. Go to video screen
                    // Note: You'll need to fetch the 'mode' from Firestore if you want to pass it here
                    navController.navigate("video_call/$name/GESTURE")
                },
                onDecline = {
                    // Delete the call record to stop the ringing on both ends
                    db.collection("calls").document(currentUser?.uid ?: "").delete()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "video_call/{contactName}/{mode}", // 👈 Key is {mode}
            arguments = listOf(
                navArgument("contactName") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("contactName") ?: "User"
            // 🔥 Make sure "mode" here matches the {mode} in the route string above
            val mode = backStackEntry.arguments?.getString("mode") ?: "SPEECH"

            VideoCallScreen(
                contactName = name,
                userMode = mode,
                onEndCall = { navController.popBackStack() }
            )
        }

        }
    }
