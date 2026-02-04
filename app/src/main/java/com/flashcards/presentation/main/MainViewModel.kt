package com.flashcards.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flashcards.domain.model.Flashcard
import com.flashcards.domain.usecase.CreateFlashcardUseCase
import com.flashcards.domain.usecase.GetAllFlashcardsUseCase
import com.flashcards.domain.usecase.TranslateTextUseCase
import com.flashcards.data.repository.FlashcardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Estados da UI
 */
sealed class MainUiState {
    object Loading : MainUiState()
    data class Success(val flashcards: List<Flashcard>) : MainUiState()
    data class Error(val message: String) : MainUiState()
}

/**
 * Estados do diálogo de criação
 */
data class CreateDialogState(
    val isVisible: Boolean = false,
    val isLoading: Boolean = false,
    val translatedText: String? = null,
    val errorMessage: String? = null
)

/**
 * ViewModel da tela principal.
 * 
 * Gerencia:
 * - Lista de flashcards
 * - Criação de novos flashcards
 * - Tradução em tempo real
 * - Deleção de flashcards
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val getAllFlashcardsUseCase: GetAllFlashcardsUseCase,
    private val createFlashcardUseCase: CreateFlashcardUseCase,
    private val translateTextUseCase: TranslateTextUseCase,
    private val flashcardRepository: FlashcardRepository
) : ViewModel() {
    
    // Estado da UI
    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    
    // Estado do diálogo de criação
    private val _createDialogState = MutableStateFlow(CreateDialogState())
    val createDialogState: StateFlow<CreateDialogState> = _createDialogState.asStateFlow()
    
    // Flashcards
    private val _flashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    val flashcards: StateFlow<List<Flashcard>> = _flashcards.asStateFlow()
    
    // Contador de flashcards
    val flashcardsCount: StateFlow<Int> = flashcardRepository.getFlashcardsCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    init {
        loadFlashcards()
    }
    
    /**
     * Carrega todos os flashcards
     */
    private fun loadFlashcards() {
        viewModelScope.launch {
            getAllFlashcardsUseCase()
                .catch { e ->
                    _uiState.value = MainUiState.Error(
                        e.message ?: "Failed to load flashcards"
                    )
                }
                .collect { flashcards ->
                    _flashcards.value = flashcards
                    _uiState.value = MainUiState.Success(flashcards)
                }
        }
    }
    
    /**
     * Abre o diálogo de criação
     */
    fun openCreateDialog() {
        _createDialogState.value = CreateDialogState(isVisible = true)
    }
    
    /**
     * Fecha o diálogo de criação
     */
    fun closeCreateDialog() {
        _createDialogState.value = CreateDialogState(isVisible = false)
    }
    
    /**
     * Traduz texto em tempo real (preview)
     */
    fun translateText(
        text: String,
        sourceLanguage: String = Flashcard.DEFAULT_SOURCE_LANG,
        targetLanguage: String = Flashcard.DEFAULT_TARGET_LANG
    ) {
        if (text.isBlank()) {
            _createDialogState.value = _createDialogState.value.copy(
                translatedText = null,
                errorMessage = null
            )
            return
        }
        
        viewModelScope.launch {
            _createDialogState.value = _createDialogState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            val result = translateTextUseCase(
                text = text,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage
            )
            
            _createDialogState.value = if (result.isSuccess) {
                _createDialogState.value.copy(
                    isLoading = false,
                    translatedText = result.getOrNull(),
                    errorMessage = null
                )
            } else {
                _createDialogState.value.copy(
                    isLoading = false,
                    translatedText = null,
                    errorMessage = result.exceptionOrNull()?.message 
                        ?: "Translation failed"
                )
            }
        }
    }
    
    /**
     * Cria um novo flashcard
     */
    fun createFlashcard(
        originalText: String,
        sourceLanguage: String = Flashcard.DEFAULT_SOURCE_LANG,
        targetLanguage: String = Flashcard.DEFAULT_TARGET_LANG
    ) {
        viewModelScope.launch {
            _createDialogState.value = _createDialogState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            val result = createFlashcardUseCase(
                originalText = originalText,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage
            )
            
            if (result.isSuccess) {
                // Sucesso - fecha o diálogo
                _createDialogState.value = CreateDialogState(isVisible = false)
            } else {
                // Erro - mostra mensagem
                _createDialogState.value = _createDialogState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message 
                        ?: "Failed to create flashcard"
                )
            }
        }
    }
    
    /**
     * Deleta um flashcard
     */
    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            flashcardRepository.deleteFlashcard(flashcard)
        }
    }
    
    /**
     * Marca um flashcard como revisado
     */
    fun markAsReviewed(flashcard: Flashcard) {
        viewModelScope.launch {
            flashcardRepository.markAsReviewed(flashcard.id)
        }
    }
    
    /**
     * Busca flashcards por texto
     */
    fun searchFlashcards(query: String) {
        viewModelScope.launch {
            getAllFlashcardsUseCase.search(query)
                .catch { e ->
                    _uiState.value = MainUiState.Error(
                        e.message ?: "Search failed"
                    )
                }
                .collect { flashcards ->
                    _flashcards.value = flashcards
                    _uiState.value = MainUiState.Success(flashcards)
                }
        }
    }
    
    /**
     * Deleta todos os flashcards
     */
    fun deleteAllFlashcards() {
        viewModelScope.launch {
            flashcardRepository.deleteAllFlashcards()
        }
    }
}
