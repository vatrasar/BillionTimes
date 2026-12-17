package com.assiya.translateandfix.core.data.remote

import com.assiya.translateandfix.core.data.remote.dto.ChatMessageDTO
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import javax.inject.Inject

class WritingFeedbackPromptBuilder @Inject constructor() {

    /**
     * Builds system and user messages instructing the LLM to rewrite [text] in [sourceLanguage]
     * so it sounds natural and grammatically correct, addressing [userDoubt] when provided and
     * returning only the improved text.
     *
     * Invoked by: TranslationRepositoryImpl.
     */
    fun buildMessages(
        text: String,
        userDoubt: String,
        sourceLanguage: SupportedLanguage
    ): List<ChatMessageDTO> {
        val systemPrompt = buildString {
            append("You are an expert ")
            append(sourceLanguage.englishName)
            append(" writing coach. ")
            append("Rewrite the user's text in ")
            append(sourceLanguage.englishName)
            append(" so it is grammatically accurate, natural-sounding, and idiomatic while preserving the original meaning. ")
            append("If the user provided a doubt or note, pay special attention to that part. ")
            append("Output ONLY the rewritten text with no quotes, explanations, notes, or markdown.")
        }

        val userPrompt = buildString {
            append("Original text:\n")
            append(text.trim())
            if (userDoubt.isNotBlank()) {
                append("\n\nUser's doubt/note:\n")
                append(userDoubt.trim())
            }
        }

        return listOf(
            ChatMessageDTO(role = "system", content = systemPrompt),
            ChatMessageDTO(role = "user", content = userPrompt)
        )
    }
}
