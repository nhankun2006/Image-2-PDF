package com.anonymous.imagetopdf.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anonymous.imagetopdf.core.PdfProcessor
import com.anonymous.imagetopdf.model.ImageItem
import com.anonymous.imagetopdf.model.PdfConfig
import com.anonymous.imagetopdf.model.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class MainViewModel : ViewModel() {
    private val nextId = AtomicLong(1L)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun addImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val newItems = uris.map { uri -> ImageItem(id = nextId.getAndIncrement(), uri = uri) }
        _uiState.update { state -> state.copy(images = state.images + newItems) }
    }

    fun removeImage(index: Int) {
        _uiState.update { state ->
            if (index !in state.images.indices) state
            else state.copy(images = state.images.toMutableList().apply { removeAt(index) })
        }
    }

    fun moveUp(index: Int) {
        _uiState.update { state ->
            if (index <= 0 || index >= state.images.size) state
            else {
                val updated = state.images.toMutableList()
                val tmp = updated[index - 1]
                updated[index - 1] = updated[index]
                updated[index] = tmp
                state.copy(images = updated)
            }
        }
    }

    fun moveDown(index: Int) {
        _uiState.update { state ->
            if (index < 0 || index >= state.images.lastIndex) state
            else {
                val updated = state.images.toMutableList()
                val tmp = updated[index + 1]
                updated[index + 1] = updated[index]
                updated[index] = tmp
                state.copy(images = updated)
            }
        }
    }

    fun rotateImage(index: Int) {
        _uiState.update { state ->
            if (index !in state.images.indices) state
            else {
                val updated = state.images.toMutableList()
                val item = updated[index]
                updated[index] = item.copy(rotation = (item.rotation + 90) % 360)
                state.copy(images = updated)
            }
        }
    }

    fun clearImages() {
        _uiState.update { state -> state.copy(images = emptyList()) }
    }

    fun updateConfig(config: PdfConfig) {
        _uiState.update { state -> state.copy(config = config) }
    }

    fun dismissError() {
        _uiState.update { state -> state.copy(errorMessage = null) }
    }

    fun generatePdf(context: Context, onGenerated: (File) -> Unit) {
        val currentState = _uiState.value
        if (currentState.images.isEmpty() || currentState.isGenerating) return

        val appContext = context.applicationContext
        val uris = currentState.images.map { it.uri.toString() }
        val rotations = currentState.images.map { it.rotation }
        val config = currentState.config

        _uiState.update { it.copy(isGenerating = true, progress = 0f, errorMessage = null) }

        viewModelScope.launch {
            try {
                val outFile = withContext(Dispatchers.IO) {
                    PdfProcessor.generatePdf(
                        appContext,
                        uris,
                        rotations,
                        config.pageSize.name,
                        config.orientation.name,
                        config.quality.name,
                        config.compressionMode.name
                    ) { current, total ->
                        val ratio = if (total > 0) current.toFloat() / total.toFloat() else 0f
                        _uiState.update { it.copy(progress = ratio) }
                    }
                }
                _uiState.update { it.copy(progress = 1f, isGenerating = false) }
                onGenerated(outFile)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        progress = 0f,
                        errorMessage = e.message ?: "An unknown error occurred."
                    )
                }
            }
        }
    }
}
