package com.example.app.ui.home



import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    currentEmail: String,
    onEmailChanged: (String) -> Unit,
    onBack: () -> Unit
) {
    // Phase 0: Viewing, Phase 1: OTP to Old, Phase 2: New Email Entry, Phase 3: OTP to New
    var step by remember { mutableIntStateOf(0) }
    var newEmail by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Email,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (step) {
                0 -> { // View Current Email
                    Text("Registered Email", style = MaterialTheme.typography.labelLarge)
                    Text(currentEmail, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) {
                        Text("Change Email Address")
                    }
                }

                1 -> { // OTP to Old Email
                    Text("Verify Identity", style = MaterialTheme.typography.headlineSmall)
                    Text("Enter the OTP sent to $currentEmail", modifier = Modifier.padding(vertical = 8.dp))
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it },
                        label = { Text("Old Email OTP") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { step = 2; otpInput = "" },
                        modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
                    ) {
                        Text("Verify")
                    }
                }

                2 -> { // Enter New Email
                    Text("New Email", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("Enter New Email Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
                    ) {
                        Text("Send OTP to New Email")
                    }
                }

                3 -> { // OTP to New Email
                    Text("Confirm New Email", style = MaterialTheme.typography.headlineSmall)
                    Text("Enter the OTP sent to $newEmail")
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it },
                        label = { Text("New Email OTP") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onEmailChanged(newEmail) },
                        modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
                    ) {
                        Text("Confirm & Update")
                    }
                }
            }
        }
    }
}