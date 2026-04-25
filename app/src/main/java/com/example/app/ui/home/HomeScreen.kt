package com.example.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.app.data.Contact
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    contacts: List<Contact>,
    onAddContact: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToAccount: () -> Unit, // 🔥 Added this
    onLogout: () -> Unit,
    onContactClick: (String, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }


    val filteredContacts = contacts.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Gestra") },
                    actions = {
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = null)
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Account") },
                                    onClick = { showMenu = false; onNavigateToAccount() } // 🔥 Navigation call
                                )
                                DropdownMenuItem(
                                    text = { Text("Theme") },
                                    onClick = { showMenu = false; onNavigateToTheme() }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Logout") },
                                    onClick = { showMenu = false; onLogout() }
                                )
                            }
                        }
                    }
                )
                // ... Search bar and Tabs (Keep your existing code for these) ...
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search contacts...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                TabRow(selectedTabIndex = selectedTabIndex) {
                    listOf("Contacts", "Call Log").forEachIndexed { index, title ->
                        Tab(selected = selectedTabIndex == index, onClick = { selectedTabIndex = index }, text = { Text(title) })
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddContact) { Icon(Icons.Default.Add, null) }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (selectedTabIndex == 0) {
                ContactListContent(
                    contacts = filteredContacts,
                    onContactClick = onContactClick // This passes the (String, String) function down
                )
            } else {
                Text("Call log empty", modifier = Modifier.align(Alignment.Center))
            }
        }
        }
    }

@Composable
fun ContactListContent(contacts: List<Contact>, onContactClick: (String, String) -> Unit) { // 🔥 Add lambda
    if (contacts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No contacts found", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(contacts) { contact ->
                ListItem(
                    modifier = Modifier.clickable {
                        // Ensure your Contact data class has a 'uid' field
                        onContactClick(contact.uid, contact.name)
                    },
                    headlineContent = { Text(contact.name) },
                    supportingContent = { Text(contact.email) }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}