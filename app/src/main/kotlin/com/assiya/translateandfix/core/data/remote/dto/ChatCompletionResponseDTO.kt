package com.assiya.translateandfix.core.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionResponseDTO(
    val choices: List<ChatChoiceDTO> = emptyList(),
    val error: ApiErrorDTO? = null
)

@Serializable
data class ChatChoiceDTO(
    val message: ChatChoiceMessageDTO? = null
)

@Serializable
data class ChatChoiceMessageDTO(
    val content: String? = null
)

@Serializable
data class ApiErrorDTO(
    val message: String? = null,
    val code: Int? = null
)
