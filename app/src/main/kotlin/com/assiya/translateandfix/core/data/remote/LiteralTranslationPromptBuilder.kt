package com.assiya.translateandfix.core.data.remote

import com.assiya.translateandfix.core.data.remote.dto.ChatMessageDTO
import com.assiya.translateandfix.core.domain.enums.SupportedLanguage
import javax.inject.Inject

class LiteralTranslationPromptBuilder @Inject constructor() {

    /**
     * Builds system and user messages instructing the LLM to produce a strict, literal
     * translation from [sourceLanguage] to [targetLanguage] without fixing user mistakes.
     *
     * Invoked by: TranslationRepositoryImpl.
     */
    fun buildMessages(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage
    ): List<ChatMessageDTO> {
        val systemPrompt = buildString {
            append("You are a strict literal translator from ")
            append(sourceLanguage.englishName)
            append(" to ")
            append(targetLanguage.englishName)
            append(". ")
            append("Translate the user's text literally, word-for-word and phrase-for-phrase. ")
            append("Do NOT smooth out awkward phrasing, do NOT infer intended meaning, and do NOT fix misused words, grammar errors, or false friends. ")
            append("Preserve awkward or wrong words literally so the user can spot mistakes. ")
            append("Output ONLY the raw translated text with no quotes, notes, or markdown.")
        }

        return listOf(
            ChatMessageDTO(role = "system", content = systemPrompt),
            ChatMessageDTO(role = "user", content = text)
        )
    }
}
