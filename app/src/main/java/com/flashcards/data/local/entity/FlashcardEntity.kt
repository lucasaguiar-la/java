package com.flashcards.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.flashcards.domain.model.Flashcard
import java.time.LocalDateTime

/**
 * Entidade Room para armazenar flashcards no banco de dados local.
 * 
 * Separada do modelo de domínio para manter a independência das camadas.
 */
@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val originalText: String,
    val translatedText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val createdAt: String, // ISO 8601 format
    val lastReviewedAt: String? = null,
    val reviewCount: Int = 0
) {
    /**
     * Converte a entidade do banco para o modelo de domínio
     */
    fun toDomain(): Flashcard {
        return Flashcard(
            id = id,
            originalText = originalText,
            translatedText = translatedText,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage,
            createdAt = LocalDateTime.parse(createdAt),
            lastReviewedAt = lastReviewedAt?.let { LocalDateTime.parse(it) },
            reviewCount = reviewCount
        )
    }
    
    companion object {
        /**
         * Cria uma entidade a partir do modelo de domínio
         */
        fun fromDomain(flashcard: Flashcard): FlashcardEntity {
            return FlashcardEntity(
                id = flashcard.id,
                originalText = flashcard.originalText,
                translatedText = flashcard.translatedText,
                sourceLanguage = flashcard.sourceLanguage,
                targetLanguage = flashcard.targetLanguage,
                createdAt = flashcard.createdAt.toString(),
                lastReviewedAt = flashcard.lastReviewedAt?.toString(),
                reviewCount = flashcard.reviewCount
            )
        }
    }
}
