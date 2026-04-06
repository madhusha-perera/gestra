package com.example.app.ui.auth

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    // Added 'context' as a parameter so we can save to SharedPreferences
    fun sendSignInLink(context: Context, email: String, onResult: (Boolean, String?) -> Unit) {
        val actionCodeSettings = ActionCodeSettings.newBuilder()
            // Make sure this matches your Firebase Project ID!s
            .setUrl("https://gestra-d90fb.firebaseapp.com/login")
            .setHandleCodeInApp(true)
            .setAndroidPackageName(
                "com.example.app",
                true,
                "12"
            )
            .build()

        auth.sendSignInLinkToEmail(email, actionCodeSettings)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // --- THE NEW PART: SAVE THE EMAIL ---
                    val sharedPrefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().putString("pending_email", email).apply()
                    // ------------------------------------

                    Log.d("Auth", "Link sent successfully to $email")
                    onResult(true, null)
                } else {
                    Log.e("Auth", "Error: ${task.exception?.message}")
                    onResult(false, task.exception?.message)
                }
            }
    }
}