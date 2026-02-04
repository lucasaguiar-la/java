package com.flashcards.domain.model

import java.time.LocalDateTime

/**
 * Modelo de domínio representando um flashcard.
 * 
 * Este é o modelo central do aplicativo, usado pela camada de apresentação.
 * Separado da entidade do banco de dados para seguir Clean Architecture.
 */
data class Flashcard(
    val id: Long = 0,
    val originalText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val lastReviewedAt: LocalDateTime? = null,
    val reviewCount: Int = 0,
    val isFlipped: Boolean = false // Estado temporário para animação
) {
    companion object {
        const val DEFAULT_SOURCE_LANG = "en"
        const val DEFAULT_TARGET_LANG = "pt"
    }
    
    /**
     * Valida se o flashcard tem dados mínimos necessários
     */
    fun isValid(): Boolean {
        return originalText.isNotBlank() && 
               translatedText.isNotBlank() &&
               sourceLanguage.isNotBlank() &&
               targetLanguage.isNotBlank()
    }
}
