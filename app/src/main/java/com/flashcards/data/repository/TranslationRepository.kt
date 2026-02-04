package com.flashcards.data.repository

import com.flashcards.data.remote.api.TranslationApi
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositório de tradução.
 * 
 * Encapsula a lógica de tradução e permite trocar a implementação facilmente.
 */
@Singleton
class TranslationRepository @Inject constructor(
    private val translationApi: TranslationApi
) {
    
    /**
     * Traduz um texto do idioma de origem para o idioma alvo
     */
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Result<String> {
        if (text.isBlank()) {
            return Result.failure(IllegalArgumentException("Text cannot be empty"))
        }
        
        return translationApi.translate(
            text = text.trim(),
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }
    
    /**
     * Baixa o modelo de idioma para uso offline
     */
    suspend fun downloadLanguageModel(language: String): Result<Unit> {
        return translationApi.downloadLanguageModel(language)
    }
    
    /**
     * Verifica se o modelo de idioma está disponível
     */
    fun isLanguageModelDownloaded(language: String): Boolean {
        return translationApi.isLanguageModelDownloaded(language)
    }
}
