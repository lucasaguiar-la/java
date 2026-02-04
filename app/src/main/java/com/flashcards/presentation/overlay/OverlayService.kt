package com.flashcards.presentation.overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.flashcards.R
import com.flashcards.domain.usecase.CreateFlashcardUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

/**
 * Serviço de overlay que exibe o botão flutuante sobre outras apps.
 * 
 * Este é o diferencial principal do aplicativo:
 * - Botão sempre acessível
 * - Captura rápida de palavras/frases
 * - Criação automática de flashcards
 * 
 * IMPORTANTE: Este serviço usa Views nativas do Android porque:
 * 1. Compose não suporta bem window overlays ainda
 * 2. Views são mais leves para este caso de uso
 * 3. Melhor controle sobre o WindowManager
 */
@AndroidEntryPoint
class OverlayService : Service() {
    
    @Inject
    lateinit var createFlashcardUseCase: CreateFlashcardUseCase
    
    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var inputDialogView: View? = null
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "overlay_service_channel"
        private const val CHANNEL_NAME = "Overlay Service"
    }
    
    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showOverlay()
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    /**
     * Mostra o botão flutuante
     */
    private fun showOverlay() {
        if (overlayView != null) return
        
        // Cria o botão flutuante
        overlayView = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            
            // Adiciona o botão
            val button = Button(context).apply {
                text = "+"
                textSize = 20f
                setBackgroundColor(android.graphics.Color.BLACK)
                setTextColor(android.graphics.Color.WHITE)
                setPadding(24, 24, 24, 24)
                
                setOnClickListener {
                    showInputDialog()
                }
            }
            
            addView(button)
        }
        
        // Parâmetros da janela
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 20
            y = 100
        }
        
        windowManager.addView(overlayView, params)
    }
    
    /**
     * Mostra o diálogo de input
     */
    private fun showInputDialog() {
        if (inputDialogView != null) return
        
        // Cria o layout do diálogo
        inputDialogView = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.argb(200, 0, 0, 0))
            
            val dialogContent = FrameLayout(context).apply {
                setBackgroundColor(android.graphics.Color.WHITE)
                setPadding(32, 32, 32, 32)
                
                // EditText para input
                val editText = EditText(context).apply {
                    hint = "Type a word or phrase..."
                    minLines = 3
                    maxLines = 5
                }
                
                // Botões
                val buttonsLayout = android.widget.LinearLayout(context).apply {
                    orientation = android.widget.LinearLayout.HORIZONTAL
                    gravity = Gravity.END
                    
                    // Botão cancelar
                    val cancelButton = Button(context).apply {
                        text = "Cancel"
                        setOnClickListener {
                            hideInputDialog()
                        }
                    }
                    
                    // Botão confirmar
                    val confirmButton = Button(context).apply {
                        text = "Add"
                        setOnClickListener {
                            val text = editText.text.toString()
                            if (text.isNotBlank()) {
                                createFlashcard(text)
                                hideInputDialog()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Please enter some text",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    
                    addView(cancelButton)
                    addView(confirmButton)
                }
                
                // Layout vertical
                val verticalLayout = android.widget.LinearLayout(context).apply {
                    orientation = android.widget.LinearLayout.VERTICAL
                    
                    addView(editText)
                    addView(buttonsLayout)
                }
                
                addView(verticalLayout)
            }
            
            addView(dialogContent, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
                setMargins(40, 40, 40, 40)
            })
        }
        
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )
        
        windowManager.addView(inputDialogView, params)
    }
    
    /**
     * Esconde o diálogo de input
     */
    private fun hideInputDialog() {
        inputDialogView?.let {
            windowManager.removeView(it)
            inputDialogView = null
        }
    }
    
    /**
     * Cria um flashcard
     */
    private fun createFlashcard(text: String) {
        serviceScope.launch {
            try {
                val result = createFlashcardUseCase(text)
                
                withContext(Dispatchers.Main) {
                    if (result.isSuccess) {
                        Toast.makeText(
                            this@OverlayService,
                            "Flashcard created!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@OverlayService,
                            "Failed to create flashcard",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@OverlayService,
                        "Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    
    /**
     * Cria o canal de notificação (Android O+)
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps the overlay button active"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Cria a notificação do serviço foreground
     */
    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, com.flashcards.presentation.main.MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Flashcards Overlay Active")
            .setContentText("Tap the floating button to create flashcards")
            .setSmallIcon(android.R.drawable.ic_menu_add)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        
        // Remove as views
        overlayView?.let {
            windowManager.removeView(it)
        }
        
        hideInputDialog()
        
        serviceScope.cancel()
    }
}
