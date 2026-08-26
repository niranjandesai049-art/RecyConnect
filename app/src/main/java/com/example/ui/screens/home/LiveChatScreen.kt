package com.example.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.data.repository.Content
import com.example.data.repository.GenerateContentRequest
import com.example.data.repository.Part
import com.example.data.repository.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class ChatMessage(val role: String, val text: String)

class ChatViewModel : ViewModel() {
    private val apiKey = BuildConfig.GEMINI_API_KEY
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    
    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userMessage = ChatMessage("user", text)
        _messages.value = _messages.value + userMessage
        _isTyping.value = true
        
        viewModelScope.launch {
            val history = _messages.value.map { msg ->
                Content(parts = listOf(Part(text = msg.text)))
            }
            
            val request = GenerateContentRequest(contents = history)
            
            var aiResponse = ""
            val aiMessage = ChatMessage("model", "")
            _messages.value = _messages.value + aiMessage
            
            try {
                withContext(Dispatchers.IO) {
                    val response = RetrofitClient.service.generateProContent(apiKey, request)
                    val resultText = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
                    aiResponse = resultText
                }
            } catch (e: Exception) {
                aiResponse = "Error: ${e.message}"
            } finally {
                _isTyping.value = false
                val updatedMessages = _messages.value.toMutableList()
                updatedMessages[updatedMessages.size - 1] = ChatMessage("model", aiResponse)
                _messages.value = updatedMessages
            }
        }
    }
}

@Composable
fun LiveChatScreen(chatViewModel: ChatViewModel = viewModel()) {
    var inputText by remember { mutableStateOf("") }
    val messages by chatViewModel.messages.collectAsState()
    val isTyping by chatViewModel.isTyping.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "AI Recycling Assistant",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )
        
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) { message ->
                MessageBubble(message)
            }
        }
        
        if (isTyping) {
            Text(
                text = "Assistant is typing...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask about recycling...") }
            )
            IconButton(
                onClick = { 
                    chatViewModel.sendMessage(inputText)
                    inputText = ""
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    val backgroundColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
    val alignment = if (isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = backgroundColor,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                color = textColor,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
