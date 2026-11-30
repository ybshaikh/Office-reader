package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DocumentItem
import com.example.data.DocumentType
import com.example.data.ParsedDocumentResult
import com.example.data.SampleDocuments
import com.example.utils.DocumentParsers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReaderScreenState {
    HOME, READER, SAMPLES
}

data class DocumentUiState(
    val currentScreen: ReaderScreenState = ReaderScreenState.HOME,
    val recentDocuments: List<DocumentItem> = SampleDocuments.samples,
    val currentDocument: DocumentItem? = null,
    val parsedResult: ParsedDocumentResult? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isMarathi: Boolean = true, // Default to Marathi as requested in prompt!
    val fontSizeSp: Int = 16,
    val searchQuery: String = "",
    val searchResultsCount: Int = 0
)

class DocumentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DocumentUiState())
    val uiState: StateFlow<DocumentUiState> = _uiState.asStateFlow()

    fun setLanguage(marathi: Boolean) {
        _uiState.update { it.copy(isMarathi = marathi) }
    }

    fun setFontSize(size: Int) {
        _uiState.update { it.copy(fontSizeSp = size) }
    }

    fun navigateTo(screen: ReaderScreenState) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { state ->
            val count = if (query.isBlank()) 0 else {
                state.parsedResult?.textContent?.let { text ->
                    Regex(Regex.escape(query), RegexOption.IGNORE_CASE).findAll(text).count()
                } ?: 0
            }
            state.copy(searchQuery = query, searchResultsCount = count)
        }
    }

    fun openSampleDocument(context: Context, sample: DocumentItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = DocumentParsers.parseDocument(
                    context = context,
                    uri = sample.uri,
                    type = sample.type,
                    sampleText = sample.sampleContentText
                )
                // Add to recent if not already present
                val currentRecents = _uiState.value.recentDocuments.toMutableList()
                if (!currentRecents.any { it.id == sample.id }) {
                    currentRecents.add(0, sample)
                }
                _uiState.update {
                    it.copy(
                        currentDocument = sample,
                        parsedResult = result,
                        isLoading = false,
                        currentScreen = ReaderScreenState.READER,
                        recentDocuments = currentRecents
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to open sample: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun openDocumentFromUri(context: Context, uri: Uri, type: DocumentType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = DocumentParsers.parseDocument(context, uri, type)
                val fileName = result.title
                val newItem = DocumentItem(
                    id = uri.toString(),
                    name = fileName,
                    uri = uri,
                    type = type,
                    lastOpened = System.currentTimeMillis()
                )
                val currentRecents = _uiState.value.recentDocuments.toMutableList()
                currentRecents.removeAll { it.id == newItem.id }
                currentRecents.add(0, newItem)

                _uiState.update {
                    it.copy(
                        currentDocument = newItem,
                        parsedResult = result,
                        isLoading = false,
                        currentScreen = ReaderScreenState.READER,
                        recentDocuments = currentRecents
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to open document: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun closeDocument() {
        _uiState.update {
            it.copy(
                currentDocument = null,
                parsedResult = null,
                currentScreen = ReaderScreenState.HOME,
                searchQuery = "",
                searchResultsCount = 0
            )
        }
    }
}
