package com.flashcards.di

import android.content.Context
import androidx.room.Room
import com.flashcards.data.local.FlashcardDatabase
import com.flashcards.data.local.dao.FlashcardDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para prover dependências do banco de dados.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * Provê a instância do banco de dados Room
     */
    @Provides
    @Singleton
    fun provideFlashcardDatabase(
        @ApplicationContext context: Context
    ): FlashcardDatabase {
        return Room.databaseBuilder(
            context,
            FlashcardDatabase::class.java,
            FlashcardDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Para desenvolvimento
            .build()
    }
    
    /**
     * Provê o DAO de flashcards
     */
    @Provides
    @Singleton
    fun provideFlashcardDao(
        database: FlashcardDatabase
    ): FlashcardDao {
        return database.flashcardDao()
    }
}
