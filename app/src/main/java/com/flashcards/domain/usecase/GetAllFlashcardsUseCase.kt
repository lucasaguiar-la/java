package com.flashcards.domain.usecase

import com.flashcards.data.repository.FlashcardRepository
import com.flashcards.domain.model.Flashcard
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso para buscar todos os flashcards.
 * 
 * Retorna um Flow para observação reativa das mudanças.
 */
class GetAllFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    
    /**
     * Retorna todos os flashcards ordenados por data de criação
     */
    operator fun invoke(): Flow<List<Flashcard>> {
        return repository.getAllFlashcards()
    }
    
    /**
     * Busca flashcards por idioma de origem
     */
    fun bySourceLanguage(language: String): Flow<List<Flashcard>> {
        return repository.getFlashcardsBySourceLanguage(language)
    }
    
    /**
     * Busca flashcards por texto (busca parcial)
     */
    fun search(query: String): Flow<List<Flashcard>> {
        if (query.isBlank()) {
            return invoke()
        }
        return repository.searchFlashcards(query)
    }
}
