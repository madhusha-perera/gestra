package com.example.app.ui.home



import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsScreen(
    currentDarkMode: Boolean,
    onThemeSelected: (Boolean) -> Unit,
    onApply: () -> Unit,
    onBack: () -> Unit
) {
    var selectedDark by remember { mutableStateOf(currentDarkMode) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Theme Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Dark Mode Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(100.dp)
                        .background(Color(0xFF1C1B1F), RoundedCornerShape(12.dp))
                        .border(
                            width = if (selectedDark) 3.dp else 1.dp,
                            color = if (selectedDark) MaterialTheme.colorScheme.primary else Color.Gray,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selectedDark = true
                            onThemeSelected(true)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Dark Mode", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Light Mode Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(100.dp)
                        .background(Color(0xFFFFFBFE), RoundedCornerShape(12.dp))
                        .border(
                            width = if (!selectedDark) 3.dp else 1.dp,
                            color = if (!selectedDark) MaterialTheme.colorScheme.primary else Color.Gray,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            selectedDark = false
                            onThemeSelected(false)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Light Mode", color = Color.Black)
                }

                Spacer(modifier = Modifier.height(48.dp))

                Button(
                    onClick = onApply,
                    modifier = Modifier.fillMaxWidth(0.5f)
                ) {
                    Text("Apply")
                }
            }
        }
    }
}