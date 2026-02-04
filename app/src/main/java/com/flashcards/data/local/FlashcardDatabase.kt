package com.flashcards.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flashcards.data.local.dao.FlashcardDao
import com.flashcards.data.local.entity.FlashcardEntity

/**
 * Banco de dados Room para o aplicativo.
 * 
 * Versão 1 inicial com apenas a tabela de flashcards.
 * Para futuras migrações, incrementar a versão e criar Migration classes.
 */
@Database(
    entities = [FlashcardEntity::class],
    version = 1,
    exportSchema = true
)
abstract class FlashcardDatabase : RoomDatabase() {
    
    abstract fun flashcardDao(): FlashcardDao
    
    companion object {
        const val DATABASE_NAME = "flashcards_db"
    }
}
