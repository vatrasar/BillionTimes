package com.assiya.translateandfix.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequestDTO(
    val model: String,
    val messages: List<ChatMessageDTO>,
    val temperature: Double = 0.0,
    val reasoning: ReasoningDTO? = null
)

@Serializable
data class ChatMessageDTO(
    val role: String,
    val content: String
)

@Serializable
data class ReasoningDTO(
    val effort: String
)
