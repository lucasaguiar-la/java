package com.flashcards.presentation.main

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.flashcards.domain.model.Flashcard
import com.flashcards.presentation.components.FlashcardItem
import com.flashcards.presentation.components.InputDialog

/**
 * Tela principal do aplicativo.
 * 
 * Mostra:
 * - Lista de flashcards
 * - Botão para criar novo flashcard
 * - Estatísticas
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val flashcards by viewModel.flashcards.collectAsState()
    val flashcardsCount by viewModel.flashcardsCount.collectAsState()
    val createDialogState by viewModel.createDialogState.collectAsState()
    
    // Debounce para tradução em tempo real
    var inputText by remember { mutableStateOf("") }
    
    // Traduz quando o usuário para de digitar por 500ms
    LaunchedEffect(inputText) {
        if (inputText.isNotBlank()) {
            kotlinx.coroutines.delay(500)
            viewModel.translateText(inputText)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Flashcards",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "$flashcardsCount cards",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Botão para deletar todos (apenas se houver cards)
                    if (flashcards.isNotEmpty()) {
                        var showDeleteAllDialog by remember { mutableStateOf(false) }
                        
                        IconButton(onClick = { showDeleteAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete all"
                            )
                        }
                        
                        // Diálogo de confirmação
                        if (showDeleteAllDialog) {
                            AlertDialog(
                                onDismissRequest = { showDeleteAllDialog = false },
                                title = { Text("Delete all flashcards?") },
                                text = { Text("This action cannot be undone.") },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            viewModel.deleteAllFlashcards()
                                            showDeleteAllDialog = false
                                        }
                                    ) {
                                        Text("Delete")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDeleteAllDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openCreateDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add flashcard"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is MainUiState.Loading -> {
                    LoadingState()
                }
                
                is MainUiState.Success -> {
                    if (flashcards.isEmpty()) {
                        EmptyState(
                            onCreateClick = { viewModel.openCreateDialog() }
                        )
                    } else {
                        FlashcardsList(
                            flashcards = flashcards,
                            onDeleteFlashcard = { viewModel.deleteFlashcard(it) },
                            onFlashcardClick = { viewModel.markAsReviewed(it) }
                        )
                    }
                }
                
                is MainUiState.Error -> {
                    ErrorState(
                        message = (uiState as MainUiState.Error).message
                    )
                }
            }
        }
    }
    
    // Diálogo de criação
    InputDialog(
        isVisible = createDialogState.isVisible,
        onDismiss = { viewModel.closeCreateDialog() },
        onConfirm = { text ->
            viewModel.createFlashcard(text)
        },
        translatedText = createDialogState.translatedText,
        isLoading = createDialogState.isLoading,
        errorMessage = createDialogState.errorMessage
    )
}

/**
 * Lista de flashcards com animações
 */
@Composable
private fun FlashcardsList(
    flashcards: List<Flashcard>,
    onDeleteFlashcard: (Flashcard) -> Unit,
    onFlashcardClick: (Flashcard) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = flashcards,
            key = { it.id }
        ) { flashcard ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(300)) + 
                        slideInVertically(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300)) + 
                       slideOutVertically(animationSpec = tween(300))
            ) {
                FlashcardItem(
                    flashcard = flashcard,
                    onDelete = onDeleteFlashcard,
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }
    }
}

/**
 * Estado vazio (nenhum flashcard criado ainda)
 */
@Composable
private fun EmptyState(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📚",
            style = MaterialTheme.typography.displayLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "No flashcards yet",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Create your first flashcard to start learning",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onCreateClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Flashcard")
        }
    }
}

/**
 * Estado de loading
 */
@Composable
private fun LoadingState(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Estado de erro
 */
@Composable
private fun ErrorState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "⚠️",
            style = MaterialTheme.typography.displayMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Something went wrong",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
