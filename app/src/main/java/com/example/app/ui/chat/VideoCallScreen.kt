package com.example.app.ui.chat

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.app.ml.GestureClassifier
import java.util.concurrent.Executors

@Composable
fun VideoCallScreen(
    contactName: String,
    userMode: String, // 1. Added this to receive the mode
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val classifier = remember { GestureClassifier(context) }

    var gestureText by remember { mutableStateOf("Waiting...") }
    val gestureBuffer = remember { mutableStateListOf<String>() }

    // This text will be what comes from the other user via WebRTC later
    var receivedTextFromOtherUser by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.any { !it }) onEndCall()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO
        ))
    }

    DisposableEffect(Unit) {
        onDispose {
            classifier.close()
            analysisExecutor.shutdown()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // 2. ONLY setup analyzer if the user is in GESTURE mode
                    val imageAnalyzer = if (userMode == "GESTURE") {
                        ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                            .build()
                            .also { analyzer ->
                                analyzer.setAnalyzer(analysisExecutor) { imageProxy ->
                                    try {
                                        val rotation = imageProxy.imageInfo.rotationDegrees
                                        val bitmap = imageProxy.toBitmap()
                                        val prediction = classifier.classify(bitmap, rotation)

                                        if (prediction != "No Gesture") {
                                            previewView.post {
                                                gestureBuffer.add(prediction)
                                                if (gestureBuffer.size > 10) gestureBuffer.removeAt(0)
                                                gestureText = gestureBuffer
                                                    .groupingBy { it }
                                                    .eachCount()
                                                    .maxByOrNull { it.value }?.key ?: "..."

                                                // TODO: Send 'gestureText' to other user via WebRTC here
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("GestureError", "Analysis failed: ${e.message}")
                                    } finally {
                                        imageProxy.close()
                                    }
                                }
                            }
                    } else null

                    try {
                        cameraProvider.unbindAll()

                        // 3. Conditional binding
                        if (imageAnalyzer != null) {
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_FRONT_CAMERA,
                                preview,
                                imageAnalyzer
                            )
                        } else {
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_FRONT_CAMERA,
                                preview
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("Camera", "Binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // UI Overlays

        // Header info
        Column(modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp)) {
            Text(contactName, color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Text(
                if (userMode == "GESTURE") "Sign Language Mode" else "Speech Mode",
                color = Color.LightGray,
                style = MaterialTheme.typography.labelMedium
            )
        }

        // Display area for Translated Text
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp),
            color = Color.Black.copy(alpha = 0.7f),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                // If I am gesturing, show my gesture.
                // If I am speaking, show the text coming from the other person's gestures.
                text = if (userMode == "GESTURE") gestureText else receivedTextFromOtherUser,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        LargeFloatingActionButton(
            onClick = onEndCall,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
            containerColor = Color.Red
        ) {
            Icon(Icons.Default.CallEnd, contentDescription = "End Call")
        }
    }
}