package com.example.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext

@Composable
fun RegisterScreen(
    onRegisterSuccess: (String) -> Unit
) {
    // 1. Link the ViewModel
    val context = LocalContext.current
    val viewModel: AuthViewModel = viewModel()

    var email by remember { mutableStateOf("") }
    var isLinkSent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (!isLinkSent) "Welcome to Unvoice" else "Check Your Inbox",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLinkSent,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = errorMessage != null
        )

        if (errorMessage != null) {
            Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // This button now triggers the Firebase Magic Link
        Button(
            onClick = {
                errorMessage = null
                viewModel.sendSignInLink(context, email) { success, error ->
                    if (success) {
                        isLinkSent = true
                    } else {
                        errorMessage = error ?: "Failed to send link"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = email.contains("@") && !isLinkSent
        ) {
            Text(if (!isLinkSent) "Send Magic Link" else "Link Sent!")
        }

        if (isLinkSent) {
            Text(
                text = "We've sent a login link to $email. Please click the link in your email to continue.",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = { isLinkSent = false }) {
                Text("Try another email")
            }
        }
    }
}