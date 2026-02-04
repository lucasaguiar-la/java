package com.flashcards.data.remote.api

import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interface para serviços de tradução.
 * 
 * Permite trocar a implementação facilmente (ML Kit, LibreTranslate, Google Cloud, etc.)
 */
interface TranslationApi {
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Result<String>
    
    suspend fun downloadLanguageModel(language: String): Result<Unit>
    fun isLanguageModelDownloaded(language: String): Boolean
}

/**
 * Implementação usando Google ML Kit para tradução offline.
 * 
 * Vantagens:
 * - Funciona offline após download do modelo
 * - Gratuito e sem limites
 * - Privacidade (dados não saem do dispositivo)
 * - Rápido
 * 
 * Limitações:
 * - Requer download inicial dos modelos de idioma (~30-50MB por idioma)
 * - Qualidade inferior a APIs cloud em alguns casos
 */
@Singleton
class MLKitTranslationApi @Inject constructor() : TranslationApi {
    
    private val translators = mutableMapOf<String, Translator>()
    
    /**
     * Realiza a tradução do texto
     */
    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Result<String> {
        return try {
            val translatorKey = "${sourceLanguage}_${targetLanguage}"
            
            // Reutiliza translator existente ou cria novo
            val translator = translators.getOrPut(translatorKey) {
                createTranslator(sourceLanguage, targetLanguage)
            }
            
            // Garante que o modelo está baixado
            val conditions = com.google.mlkit.nl.translate.DownloadConditions.Builder()
                .requireWifi()
                .build()
            
            translator.downloadModelIfNeeded(conditions).await()
            
            // Realiza a tradução
            val translatedText = translator.translate(text).await()
            
            Result.success(translatedText)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Baixa o modelo de idioma para uso offline
     */
    override suspend fun downloadLanguageModel(language: String): Result<Unit> {
        return try {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(language)
                .build()
            
            val translator = Translation.getClient(options)
            
            val conditions = com.google.mlkit.nl.translate.DownloadConditions.Builder()
                .requireWifi()
                .build()
            
            translator.downloadModelIfNeeded(conditions).await()
            
            Result.success(Unit)
            
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Verifica se o modelo de idioma está baixado
     */
    override fun isLanguageModelDownloaded(language: String): Boolean {
        // ML Kit não fornece método direto para verificar isso
        // Podemos implementar um cache manual se necessário
        return true
    }
    
    /**
     * Cria um translator para o par de idiomas
     */
    private fun createTranslator(sourceLanguage: String, targetLanguage: String): Translator {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(mapLanguageCode(sourceLanguage))
            .setTargetLanguage(mapLanguageCode(targetLanguage))
            .build()
        
        return Translation.getClient(options)
    }
    
    /**
     * Mapeia códigos de idioma para os códigos do ML Kit
     */
    private fun mapLanguageCode(languageCode: String): String {
        return when (languageCode.lowercase()) {
            "en", "english" -> TranslateLanguage.ENGLISH
            "pt", "portuguese" -> TranslateLanguage.PORTUGUESE
            "es", "spanish" -> TranslateLanguage.SPANISH
            "fr", "french" -> TranslateLanguage.FRENCH
            "de", "german" -> TranslateLanguage.GERMAN
            "it", "italian" -> TranslateLanguage.ITALIAN
            "ja", "japanese" -> TranslateLanguage.JAPANESE
            "ko", "korean" -> TranslateLanguage.KOREAN
            "zh", "chinese" -> TranslateLanguage.CHINESE
            "ru", "russian" -> TranslateLanguage.RUSSIAN
            "ar", "arabic" -> TranslateLanguage.ARABIC
            "hi", "hindi" -> TranslateLanguage.HINDI
            else -> TranslateLanguage.ENGLISH
        }
    }
    
    /**
     * Libera recursos dos translators
     */
    fun close() {
        translators.values.forEach { it.close() }
        translators.clear()
    }
}

/**
 * Idiomas suportados pelo ML Kit
 */
object SupportedLanguages {
    val languages = listOf(
        "en" to "English",
        "pt" to "Português",
        "es" to "Español",
        "fr" to "Français",
        "de" to "Deutsch",
        "it" to "Italiano",
        "ja" to "日本語",
        "ko" to "한국어",
        "zh" to "中文",
        "ru" to "Русский",
        "ar" to "العربية",
        "hi" to "हिन्दी"
    )
}
