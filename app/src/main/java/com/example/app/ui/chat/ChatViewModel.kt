package com.example.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app.data.Message
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: ChatRepository = ChatRepository()) : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    val currentUserId: String get() = auth.currentUser?.uid ?: ""

    fun listenForMessages(receiverId: String) {
        viewModelScope.launch {
            repository.getMessages(currentUserId, receiverId).collect {
                _messages.value = it
            }
        }
    }

    fun sendMessage(receiverId: String, text: String) {
        if (text.isBlank()) return

        val message = Message(
            senderId = currentUserId,
            receiverId = receiverId,
            text = text,
            timestamp = Timestamp.now()
        )
        repository.sendMessage(currentUserId, receiverId, message)
    }
}