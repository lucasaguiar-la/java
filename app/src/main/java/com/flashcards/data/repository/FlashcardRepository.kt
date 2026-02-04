package com.flashcards.data.repository

import com.flashcards.data.local.dao.FlashcardDao
import com.flashcards.data.local.entity.FlashcardEntity
import com.flashcards.domain.model.Flashcard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositório de flashcards.
 * 
 * Camada intermediária entre a fonte de dados (Room) e os casos de uso.
 * Responsável por converter entidades em modelos de domínio.
 */
@Singleton
class FlashcardRepository @Inject constructor(
    private val flashcardDao: FlashcardDao
) {
    
    /**
     * Observa todos os flashcards
     */
    fun getAllFlashcards(): Flow<List<Flashcard>> {
        return flashcardDao.getAllFlashcards().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * Busca um flashcard por ID
     */
    suspend fun getFlashcardById(id: Long): Flashcard? {
        return flashcardDao.getFlashcardById(id)?.toDomain()
    }
    
    /**
     * Busca flashcards por idioma de origem
     */
    fun getFlashcardsBySourceLanguage(language: String): Flow<List<Flashcard>> {
        return flashcardDao.getFlashcardsBySourceLanguage(language).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * Busca flashcards por texto
     */
    fun searchFlashcards(query: String): Flow<List<Flashcard>> {
        return flashcardDao.searchFlashcards(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * Cria um novo flashcard
     */
    suspend fun createFlashcard(flashcard: Flashcard): Result<Long> {
        return try {
            val entity = FlashcardEntity.fromDomain(flashcard)
            val id = flashcardDao.insertFlashcard(entity)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Atualiza um flashcard existente
     */
    suspend fun updateFlashcard(flashcard: Flashcard): Result<Unit> {
        return try {
            val entity = FlashcardEntity.fromDomain(flashcard)
            flashcardDao.updateFlashcard(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Deleta um flashcard
     */
    suspend fun deleteFlashcard(flashcard: Flashcard): Result<Unit> {
        return try {
            flashcardDao.deleteFlashcardById(flashcard.id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Deleta flashcard por ID
     */
    suspend fun deleteFlashcardById(id: Long): Result<Unit> {
        return try {
            flashcardDao.deleteFlashcardById(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Deleta todos os flashcards
     */
    suspend fun deleteAllFlashcards(): Result<Unit> {
        return try {
            flashcardDao.deleteAllFlashcards()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Marca um flashcard como revisado
     */
    suspend fun markAsReviewed(id: Long): Result<Unit> {
        return try {
            val now = LocalDateTime.now().toString()
            flashcardDao.markAsReviewed(id, now)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Conta o total de flashcards
     */
    fun getFlashcardsCount(): Flow<Int> {
        return flashcardDao.getFlashcardsCount()
    }
}
