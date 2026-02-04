package com.flashcards.data.local.dao

import androidx.room.*
import com.flashcards.data.local.entity.FlashcardEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operações de flashcards no banco de dados.
 * 
 * Usa Flow para observabilidade reativa dos dados.
 */
@Dao
interface FlashcardDao {
    
    /**
     * Observa todas os flashcards ordenados por data de criação (mais recentes primeiro)
     */
    @Query("SELECT * FROM flashcards ORDER BY createdAt DESC")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>
    
    /**
     * Busca um flashcard por ID
     */
    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getFlashcardById(id: Long): FlashcardEntity?
    
    /**
     * Busca flashcards por idioma de origem
     */
    @Query("SELECT * FROM flashcards WHERE sourceLanguage = :language ORDER BY createdAt DESC")
    fun getFlashcardsBySourceLanguage(language: String): Flow<List<FlashcardEntity>>
    
    /**
     * Busca flashcards que contêm determinado texto (busca parcial)
     */
    @Query("""
        SELECT * FROM flashcards 
        WHERE originalText LIKE '%' || :searchQuery || '%' 
        OR translatedText LIKE '%' || :searchQuery || '%'
        ORDER BY createdAt DESC
    """)
    fun searchFlashcards(searchQuery: String): Flow<List<FlashcardEntity>>
    
    /**
     * Insere um novo flashcard
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(flashcard: FlashcardEntity): Long
    
    /**
     * Insere múltiplos flashcards
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(flashcards: List<FlashcardEntity>)
    
    /**
     * Atualiza um flashcard existente
     */
    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)
    
    /**
     * Deleta um flashcard
     */
    @Delete
    suspend fun deleteFlashcard(flashcard: FlashcardEntity)
    
    /**
     * Deleta flashcard por ID
     */
    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteFlashcardById(id: Long)
    
    /**
     * Deleta todos os flashcards
     */
    @Query("DELETE FROM flashcards")
    suspend fun deleteAllFlashcards()
    
    /**
     * Conta o total de flashcards
     */
    @Query("SELECT COUNT(*) FROM flashcards")
    fun getFlashcardsCount(): Flow<Int>
    
    /**
     * Atualiza a data de revisão e incrementa o contador
     */
    @Query("""
        UPDATE flashcards 
        SET lastReviewedAt = :reviewedAt, 
            reviewCount = reviewCount + 1 
        WHERE id = :id
    """)
    suspend fun markAsReviewed(id: Long, reviewedAt: String)
}
