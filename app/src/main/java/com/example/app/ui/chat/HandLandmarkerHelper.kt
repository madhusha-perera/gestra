package com.example.app.ui.chat


import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

class HandLandmarkerHelper(val context: Context) {
    private var handLandmarker: HandLandmarker? = null

    init {
        val baseOptionsBuilder = BaseOptions.builder().setModelAssetPath("gesture_recognizer.task")
        val optionsBuilder = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(baseOptionsBuilder.build())
            .setMinHandDetectionConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setNumHands(2) // Match your Python max_num_hands=2
            .setRunningMode(RunningMode.IMAGE)
            .build()

        handLandmarker = HandLandmarker.createFromOptions(context, optionsBuilder)
    }

    fun detect(bitmap: Bitmap): HandLandmarkerResult? {
        val mpImage = BitmapImageBuilder(bitmap).build()
        return handLandmarker?.detect(mpImage)
    }

    // This is the "Magic" function that mirrors your Python predict_live.py
    fun extractFeatures(result: HandLandmarkerResult): FloatArray {
        val features = FloatArray(126) { 0.0f } // 63 for Left, 63 for Right

        result.landmarks().forEachIndexed { index, landmarks ->
            val handedness = result.handedness()[index].first().categoryName()

            // Determine offset: Left hand starts at index 0, Right hand at index 63
            val offset = if (handedness == "Left") 0 else 63

            landmarks.forEachIndexed { i, landmark ->
                if (i < 21) {
                    features[offset + (i * 3) + 0] = landmark.x()
                    features[offset + (i * 3) + 1] = landmark.y()
                    features[offset + (i * 3) + 2] = landmark.z()
                }
            }
        }
        return features
    }
}