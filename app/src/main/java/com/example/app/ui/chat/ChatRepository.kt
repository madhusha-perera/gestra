package com.example.app.ui.chat

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import com.example.app.data.Message

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()

    // Generate a consistent ID for the chat room
    private fun getChatId(user1: String, user2: String): String {
        return if (user1 < user2) "${user1}_${user2}" else "${user2}_${user1}"
    }

    // 1. Send Message to Firestore
    fun sendMessage(senderId: String, receiverId: String, message: Message) {
        val chatId = getChatId(senderId, receiverId)
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message)
    }

    // 2. Real-time Listener for Messages
    fun getMessages(user1: String, user2: String): Flow<List<Message>> = callbackFlow {
        val chatId = getChatId(user1, user2)
        val subscription = db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.DESCENDING) // Newest at bottom (we'll reverse in UI)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                val messages = snapshot?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                trySend(messages)
            }

        // Clean up the listener when the user leaves the screen
        awaitClose { subscription.remove() }
    }
}