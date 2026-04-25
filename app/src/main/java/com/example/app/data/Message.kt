package com.example.app.data



import com.google.firebase.Timestamp

data class Message(
    val senderId: String = "",
    val receiverId: String = "",
    val text: String = "",
    val timestamp: Timestamp? = null
) {
    // Helper function to check if the current user sent the message
    fun isFromUser(currentUserId: String): Boolean {
        return senderId == currentUserId
    }
}