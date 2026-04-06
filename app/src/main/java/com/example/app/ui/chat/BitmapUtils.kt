package com.example.app.ui.chat

import android.graphics.*
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream

fun ImageProxy.toBitmap(): Bitmap {
    // 1. Get the Y, U, and V planes
    val yBuffer = planes[0].buffer // Y
    val vuBuffer = planes[2].buffer // VU (interleaved)

    val ySize = yBuffer.remaining()
    val vuSize = vuBuffer.remaining()

    val nv21 = ByteArray(ySize + vuSize)

    // 2. Copy the buffers into one NV21 byte array
    yBuffer.get(nv21, 0, ySize)
    vuBuffer.get(nv21, ySize, vuSize)

    // 3. Convert NV21 to JPEG using YuvImage
    val yuvImage = YuvImage(nv21, ImageFormat.NV21, this.width, this.height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
    val imageBytes = out.toByteArray()

    // 4. Decode the JPEG bytes into a Bitmap
    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

    // 5. Apply the correct rotation for Portrait mode
    val matrix = Matrix()
    matrix.postRotate(imageInfo.rotationDegrees.toFloat())

    // Optional: Mirror for front camera so 'left' is 'left'
    matrix.postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)

    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}