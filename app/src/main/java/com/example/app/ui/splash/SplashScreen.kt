package com.example.app.ui.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isFirstLaunch: Boolean,
    onNavigateToTheme: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    // This effect runs once when the splash screen is shown
    LaunchedEffect(Unit) {
        delay(2500) // Your preferred splash duration

        if (isFirstLaunch) {
            onNavigateToTheme()
        } else {
            onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // You could add your App Logo here later!
            CircularProgressIndicator()
        }
    }
}