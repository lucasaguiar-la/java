package com.flashcards

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Classe Application do app.
 * 
 * Anotada com @HiltAndroidApp para habilitar injeção de dependência.
 */
@HiltAndroidApp
class FlashcardApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Inicializações futuras podem ser feitas aqui
        // Por exemplo: Firebase, Analytics, Crash Reporting, etc.
    }
}
