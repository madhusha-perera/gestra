package com.example.app.ui.chat

import android.media.RingtoneManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun IncomingCallScreen(
    callerName: String,
    onAnswer: () -> Unit,
    onDecline: () -> Unit
) {
    // --- SOUND LOGIC ---
    val context = LocalContext.current
    val ringtone = remember {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        RingtoneManager.getRingtone(context, uri)
    }

    LaunchedEffect(Unit) {
        ringtone.play()
    }

    DisposableEffect(Unit) {
        onDispose {
            ringtone.stop()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Avatar
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(callerName.take(1), style = MaterialTheme.typography.displayLarge)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Incoming Video Call...", style = MaterialTheme.typography.labelLarge)
        Text(callerName, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(64.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Decline Button
            FloatingActionButton(
                onClick = onDecline,
                containerColor = Color.Red,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.CallEnd, contentDescription = "Decline")
            }

            // Answer Button
            FloatingActionButton(
                onClick = onAnswer, // 🔥 Correctly triggers the navigate to VideoCallScreen
                containerColor = Color(0xFF4CAF50),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Call, contentDescription = "Answer")
            }
        }
    }
}