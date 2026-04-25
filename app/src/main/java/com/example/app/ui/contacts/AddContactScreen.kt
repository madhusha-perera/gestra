package com.example.app.ui.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.app.data.Contact
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactScreen(
    onBack: () -> Unit,
    onContactAdded: (Contact) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Contact") },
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
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (email.isNotBlank()) {
                        // 1. Find the user in the global "users" Phonebook
                        db.collection("users")
                            .whereEqualTo("email", email.trim())
                            .get()
                            .addOnSuccessListener { snapshot ->
                                if (!snapshot.isEmpty) {
                                    val foundUserDoc = snapshot.documents[0]
                                    val foundName = foundUserDoc.getString("name") ?: "Unknown"
                                    val foundUid = foundUserDoc.getString("uid") ?: ""

                                    // 2. Found them! Now save them to YOUR private contact list
                                    if (currentUserId != null) {
                                        val newContact = hashMapOf(
                                            "name" to foundName,
                                            "email" to email.trim(),
                                            "uid" to foundUid
                                        )

                                        db.collection("users")
                                            .document(currentUserId)
                                            .collection("contacts")
                                            .document(email.trim()) // Email as ID prevents duplicates
                                            .set(newContact)
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Contact Added!", Toast.LENGTH_SHORT).show()
                                                onBack() // Go back to Home Screen
                                            }
                                    }
                                } else {
                                    Toast.makeText(context, "User not found in Gestra", Toast.LENGTH_LONG).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = email.isNotBlank()
            ) {
                Text("Search & Add Contact")
            }
        }
    }
}