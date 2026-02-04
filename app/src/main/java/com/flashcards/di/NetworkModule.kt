package com.flashcards.di

import com.flashcards.data.remote.api.MLKitTranslationApi
import com.flashcards.data.remote.api.TranslationApi
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para prover dependências de rede e tradução.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {
    
    /**
     * Liga a implementação do ML Kit à interface TranslationApi
     */
    @Binds
    @Singleton
    abstract fun bindTranslationApi(
        mlKitTranslationApi: MLKitTranslationApi
    ): TranslationApi
}
