package com.example.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ThemeSelectionScreen(
    onThemeSelected: (Boolean) -> Unit,
    onNavigateNext: () -> Unit
) {
    // Keep track of which box is visually highlighted locally
    var isDarkSelected by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Select App Theme",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Dark Mode Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(100.dp)
                    .background(Color(0xFF1C1B1F), RoundedCornerShape(12.dp))
                    .border(
                        width = if (isDarkSelected) 3.dp else 1.dp,
                        color = if (isDarkSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        isDarkSelected = true
                        onThemeSelected(true) // Triggers immediate change in MainActivity
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Dark Mode", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Light Mode Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(100.dp)
                    .background(Color(0xFFFFFBFE), RoundedCornerShape(12.dp))
                    .border(
                        width = if (!isDarkSelected) 3.dp else 1.dp,
                        color = if (!isDarkSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        isDarkSelected = false
                        onThemeSelected(false) // Triggers immediate change in MainActivity
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Light Mode", color = Color.Black)
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { onNavigateNext() },
                modifier = Modifier.fillMaxWidth(0.6f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Next")
            }
        }
    }
}