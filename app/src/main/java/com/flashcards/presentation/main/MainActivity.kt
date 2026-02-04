package com.flashcards.presentation.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.flashcards.presentation.overlay.OverlayService
import com.flashcards.presentation.theme.FlashcardsTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Activity principal do aplicativo.
 * 
 * Responsável por:
 * - Exibir a tela principal
 * - Solicitar permissões necessárias
 * - Iniciar o serviço de overlay
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (canDrawOverlays()) {
            startOverlayService()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            FlashcardsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showPermissionDialog by remember { mutableStateOf(false) }
                    
                    MainScreen()
                    
                    // Solicita permissão de overlay ao iniciar
                    LaunchedEffect(Unit) {
                        if (!canDrawOverlays()) {
                            showPermissionDialog = true
                        } else {
                            startOverlayService()
                        }
                    }
                    
                    // Diálogo de permissão
                    if (showPermissionDialog) {
                        OverlayPermissionDialog(
                            onDismiss = { showPermissionDialog = false },
                            onConfirm = {
                                showPermissionDialog = false
                                requestOverlayPermission()
                            }
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Verifica se o app tem permissão de overlay
     */
    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }
    
    /**
     * Solicita permissão de overlay
     */
    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            overlayPermissionLauncher.launch(intent)
        }
    }
    
    /**
     * Inicia o serviço de overlay
     */
    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // O serviço continua rodando mesmo depois do app fechar
        // Para parar: stopService(Intent(this, OverlayService::class.java))
    }
}

/**
 * Diálogo explicando a necessidade da permissão de overlay
 */
@Composable
private fun OverlayPermissionDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Overlay Permission Required")
        },
        text = {
            Column {
                Text(
                    "This app needs permission to display over other apps to show the floating button.",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    "This allows you to quickly create flashcards while using other apps.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Grant Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}
