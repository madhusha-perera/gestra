package com.example.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import android.util.Log
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.google.firebase.auth.FirebaseAuth
import com.example.app.data.AppPreferences
import android.widget.Toast
import kotlinx.coroutines.launch
import com.google.firebase.firestore.FirebaseFirestore


@Composable
fun RegisterScreen(onRegisterSuccess: (String) -> Unit) {
    // 1. State for the input fields
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // 2. State to toggle between Register and Sign In
    var isLoginMode by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isLoginMode) "Sign In" else "Create Account",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 🔥 Only show Name field if we are NOT in Login Mode
        if (!isLoginMode) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val auth = FirebaseAuth.getInstance()
                val db = FirebaseFirestore.getInstance()

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    if (isLoginMode) {
                        // --- SIGN IN LOGIC ---
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { result ->
                                if (result.isSuccessful) {
                                    scope.launch {
                                        AppPreferences.setUserEmail(context, email)
                                        onRegisterSuccess(email)
                                    }
                                } else {
                                    Toast.makeText(context, "Login Failed: ${result.exception?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                    } else {

                        // --- REGISTER LOGIC (Includes Firestore) ---
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val uid = auth.currentUser?.uid
                                    val userProfile = hashMapOf(
                                        "name" to name,
                                        "email" to email,
                                        "uid" to uid,
                                        "createdAt" to System.currentTimeMillis()
                                    )

                                    if (uid != null) {
                                        db.collection("users").document(uid)
                                            .set(userProfile)
                                            .addOnSuccessListener {
                                                Log.d("Firestore", "SUCCESS: Document written!")
                                                onRegisterSuccess(email)
                                            }
                                            .addOnFailureListener { e ->
                                                // 🔥 This will tell us EXACTLY why it's not populating
                                                Log.e("Firestore", "FAILURE: ${e.message}")
                                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                                            }
                                    }
                                } else {
                                    Toast.makeText(context, "Auth Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                    }
                } else {
                    Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoginMode) "Sign In" else "Register")
        }

        // 3. The Toggle Button to switch modes
        TextButton(onClick = { isLoginMode = !isLoginMode }) {
            Text(
                if (isLoginMode) "New to Gestra? Register here"
                else "Already have an account? Sign In"
            )
        }
    }
}