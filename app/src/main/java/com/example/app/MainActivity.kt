package com.example.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.app.data.AppPreferences
import com.example.app.navigation.AppNavigation
import com.example.app.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Check if the app was opened via a Magic Link
        handleSignInLink(intent)

        setContent {
            val context = LocalContext.current
            val isDarkMode by AppPreferences.isDarkMode(context).collectAsState(initial = false)

            AppTheme(darkTheme = isDarkMode, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }

    // 2. This handles the link if the app is already open in the background
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleSignInLink(intent)
    }

    private fun handleSignInLink(intent: Intent?) {
        val data = intent?.data
        val emailLink = data?.toString()

        if (emailLink != null && FirebaseAuth.getInstance().isSignInWithEmailLink(emailLink)) {
            // Retrieve the email we saved when the user clicked "Send Link"
            val sharedPrefs = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
            val savedEmail = sharedPrefs.getString("pending_email", null)

            if (savedEmail != null) {
                FirebaseAuth.getInstance().signInWithEmailLink(savedEmail, emailLink)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Log.d("Auth", "User signed in successfully!")
                            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                            // The AppNavigation will automatically react to the auth state change
                            // if you have an AuthListener set up there.
                        } else {
                            Log.e("Auth", "Error signing in", task.exception)
                            Toast.makeText(this, "Sign-in failed. Try again.", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                // If the user opened the link on a different device or cleared cache
                Toast.makeText(this, "Please confirm your email to continue", Toast.LENGTH_SHORT).show()
                // You could trigger a dialog here to ask for the email manually
            }
        }
    }
}