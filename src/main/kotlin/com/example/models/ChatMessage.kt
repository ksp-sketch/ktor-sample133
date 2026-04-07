package com.example.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
    val username: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)