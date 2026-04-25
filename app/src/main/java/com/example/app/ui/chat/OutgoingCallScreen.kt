package com.example.app.ui.chat



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp



@Composable
fun OutgoingCallScreen(
    contactName: String,
    onCancelCall: () -> Unit,
    onCallConnected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Avatar Placeholder
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(contactName.take(1), style = MaterialTheme.typography.displayLarge)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Calling...", style = MaterialTheme.typography.labelLarge)
        Text(contactName, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Simulating the "waiting" feel
        LinearProgressIndicator(
            modifier = Modifier.width(100.dp),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(100.dp))

        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(10000) // 10 seconds
            onCancelCall() // This will trigger the 'missed' update we just wrote
        }

        // Only a Cancel/End button for the caller
        LargeFloatingActionButton(
            onClick = onCancelCall,
            containerColor = Color.Red,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(
                Icons.Default.CallEnd,
                contentDescription = "Cancel Call",
                modifier = Modifier.size(36.dp)
            )
        }
    }
}