package com.example.app

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.app.data.AppPreferences
import com.example.app.navigation.AppNavigation
import com.example.app.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    // 🔥 1. Define the controller at the class level
    private lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // 🔥 2. Initialize it inside setContent so Compose can use it
            navController = rememberNavController()

            val isDarkMode by AppPreferences.isDarkMode(this).collectAsState(initial = false)

            AppTheme(darkTheme = isDarkMode, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 🔥 3. Pass the controller into your Navigation host
                    AppNavigation(navController = navController)
                }
            }
        }

        // Handle the link if the app was opened via a Magic Link
        handleSignInLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSignInLink(intent)
    }

    private fun handleSignInLink(intent: Intent?) {
        val emailLink = intent?.data?.toString()

        if (emailLink != null && FirebaseAuth.getInstance().isSignInWithEmailLink(emailLink)) {
            lifecycleScope.launch {
                // Grab the email from DataStore
                val savedEmail = AppPreferences.getUserEmail(this@MainActivity).first()

                if (savedEmail.isNotEmpty() && savedEmail != "no_email") {
                    signInWithLink(savedEmail, emailLink)
                } else {
                    showEmailConfirmationDialog(emailLink)
                }
            }
        }
    }

    private fun signInWithLink(email: String, link: String) {
        FirebaseAuth.getInstance().signInWithEmailLink(email, link)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    lifecycleScope.launch {
                        AppPreferences.setRegistered(this@MainActivity)
                    }
                    // 🔥 This now works because navController is initialized
                    navController.navigate("home") {
                        popUpTo("register") { inclusive = true }
                    }
                } else {
                    Toast.makeText(this, "Sign-in failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun showEmailConfirmationDialog(emailLink: String) {
        val editText = EditText(this)
        editText.hint = "Enter your email"

        AlertDialog.Builder(this)
            .setTitle("Confirm Email")
            .setMessage("We couldn't find your session. Please enter your email.")
            .setView(editText)
            .setPositiveButton("Verify") { _, _ ->
                val email = editText.text.toString()
                if (email.isNotEmpty()) signInWithLink(email, emailLink)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}