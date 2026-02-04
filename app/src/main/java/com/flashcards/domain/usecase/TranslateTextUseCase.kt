package com.flashcards.domain.usecase

import com.flashcards.data.repository.TranslationRepository
import com.flashcards.domain.model.Flashcard
import javax.inject.Inject

/**
 * Caso de uso para traduzir texto.
 * 
 * Usado quando precisamos apenas traduzir sem criar flashcard.
 */
class TranslateTextUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    
    /**
     * Traduz um texto
     */
    suspend operator fun invoke(
        text: String,
        sourceLanguage: String = Flashcard.DEFAULT_SOURCE_LANG,
        targetLanguage: String = Flashcard.DEFAULT_TARGET_LANG
    ): Result<String> {
        return repository.translate(
            text = text,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }
}
