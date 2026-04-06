package com.example.app.ml

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizer
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.core.Delegate
import android.graphics.Bitmap


class GestureClassifier(private val context: Context) {

    private var gestureRecognizer: GestureRecognizer? = null
    private var isInitialized = false

    init {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("gesture_recognizer.task")
                .setDelegate(Delegate.CPU)
                .build()

            val options = GestureRecognizer.GestureRecognizerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.IMAGE)
                .build()

            gestureRecognizer = GestureRecognizer.createFromOptions(context, options)
            isInitialized = true
        } catch (e: Exception) {
            isInitialized = false
            // 🔥 THIS LINE IS THE KEY. It will show the real error in Logcat.
            Log.e("GestureClassifier", "REAL ERROR: ${e.localizedMessage}")
        }
    }

    fun classify(bitmap: Bitmap, rotationDegrees: Int): String {
        if (!isInitialized || gestureRecognizer == null) return "Engine Error"

        return try {
            // Create processing options to tell MediaPipe the image is rotated
            val imageProcessingOptions = com.google.mediapipe.tasks.vision.core.ImageProcessingOptions.builder()
                .setRotationDegrees(rotationDegrees)
                .build()

            val mpImage = com.google.mediapipe.framework.image.BitmapImageBuilder(bitmap).build()

            // Pass the options here!
            val result = gestureRecognizer?.recognize(mpImage, imageProcessingOptions)

            result?.gestures()?.firstOrNull()?.firstOrNull()?.categoryName() ?: "None"
        } catch (e: Exception) {
            Log.e("GestureClassifier", "Classification failed: ${e.message}")
            "Error"
        }
    }

    fun close() {
        gestureRecognizer?.close()
    }
}