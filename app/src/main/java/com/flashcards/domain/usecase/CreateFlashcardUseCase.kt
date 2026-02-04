package com.flashcards.domain.usecase

import com.flashcards.data.repository.FlashcardRepository
import com.flashcards.data.repository.TranslationRepository
import com.flashcards.domain.model.Flashcard
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Caso de uso para criar um flashcard com tradução automática.
 * 
 * Este é o fluxo principal do aplicativo:
 * 1. Usuário digita texto no overlay
 * 2. Sistema traduz automaticamente
 * 3. Cria e salva o flashcard
 */
class CreateFlashcardUseCase @Inject constructor(
    private val flashcardRepository: FlashcardRepository,
    private val translationRepository: TranslationRepository
) {
    
    /**
     * Cria um flashcard traduzindo automaticamente o texto
     * 
     * @param originalText Texto original digitado pelo usuário
     * @param sourceLanguage Idioma de origem
     * @param targetLanguage Idioma de destino
     * @return Result com o ID do flashcard criado ou erro
     */
    suspend operator fun invoke(
        originalText: String,
        sourceLanguage: String = Flashcard.DEFAULT_SOURCE_LANG,
        targetLanguage: String = Flashcard.DEFAULT_TARGET_LANG
    ): Result<Long> {
        // Valida o texto de entrada
        if (originalText.isBlank()) {
            return Result.failure(IllegalArgumentException("Original text cannot be empty"))
        }
        
        // Realiza a tradução
        val translationResult = translationRepository.translate(
            text = originalText,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
        
        // Verifica se a tradução foi bem-sucedida
        if (translationResult.isFailure) {
            return Result.failure(
                translationResult.exceptionOrNull() 
                    ?: Exception("Translation failed")
            )
        }
        
        val translatedText = translationResult.getOrNull()
            ?: return Result.failure(Exception("Translation returned null"))
        
        // Cria o flashcard
        val flashcard = Flashcard(
            originalText = originalText.trim(),
            translatedText = translatedText.trim(),
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            createdAt = LocalDateTime.now(),
            reviewCount = 0
        )
        
        // Valida o flashcard
        if (!flashcard.isValid()) {
            return Result.failure(IllegalStateException("Invalid flashcard data"))
        }
        
        // Salva no banco de dados
        return flashcardRepository.createFlashcard(flashcard)
    }
    
    /**
     * Cria um flashcard com tradução já fornecida (sem chamar API)
     * Útil para importação de dados ou quando a tradução já foi feita
     */
    suspend fun createWithTranslation(
        originalText: String,
        translatedText: String,
        sourceLanguage: String = Flashcard.DEFAULT_SOURCE_LANG,
        targetLanguage: String = Flashcard.DEFAULT_TARGET_LANG
    ): Result<Long> {
        if (originalText.isBlank() || translatedText.isBlank()) {
            return Result.failure(IllegalArgumentException("Texts cannot be empty"))
        }
        
        val flashcard = Flashcard(
            originalText = originalText.trim(),
            translatedText = translatedText.trim(),
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            createdAt = LocalDateTime.now(),
            reviewCount = 0
        )
        
        if (!flashcard.isValid()) {
            return Result.failure(IllegalStateException("Invalid flashcard data"))
        }
        
        return flashcardRepository.createFlashcard(flashcard)
    }
}
