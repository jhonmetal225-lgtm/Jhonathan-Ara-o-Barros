package com.example.ui.mass

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MassLeafletRepository
import com.example.model.MassLeafletItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MassViewMode {
    PDF_VIEWER,
    WEB_PORTAL
}

data class MassUiState(
    val viewMode: MassViewMode = MassViewMode.PDF_VIEWER,
    val isLoadingList: Boolean = true,
    val isLoadingPdf: Boolean = false,
    val leaflets: List<MassLeafletItem> = emptyList(),
    val selectedLeaflet: MassLeafletItem? = null,
    val renderedPages: List<Bitmap> = emptyList(),
    val currentPageIndex: Int = 0,
    val errorMessage: String? = null
)

class MassViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MassLeafletRepository(application)

    private val _uiState = MutableStateFlow(MassUiState())
    val uiState: StateFlow<MassUiState> = _uiState.asStateFlow()

    init {
        loadLeaflets()
    }

    fun setViewMode(mode: MassViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun nextPage() {
        _uiState.update { state ->
            val maxIndex = (state.renderedPages.size - 1).coerceAtLeast(0)
            state.copy(currentPageIndex = (state.currentPageIndex + 1).coerceAtMost(maxIndex))
        }
    }

    fun prevPage() {
        _uiState.update { state ->
            state.copy(currentPageIndex = (state.currentPageIndex - 1).coerceAtLeast(0))
        }
    }

    fun goToPage(index: Int) {
        _uiState.update { state ->
            val maxIndex = (state.renderedPages.size - 1).coerceAtLeast(0)
            state.copy(currentPageIndex = index.coerceIn(0, maxIndex))
        }
    }

    fun loadLeaflets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true, errorMessage = null) }
            val result = repository.fetchAvailableLeaflets()
            result.fold(
                onSuccess = { items ->
                    if (items.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                isLoadingList = false,
                                leaflets = emptyList(),
                                viewMode = MassViewMode.WEB_PORTAL,
                                errorMessage = null
                            )
                        }
                    } else {
                        val first = items.first()
                        _uiState.update {
                            it.copy(
                                isLoadingList = false,
                                leaflets = items,
                                selectedLeaflet = first
                            )
                        }
                        openLeafletPdf(first)
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingList = false,
                            viewMode = MassViewMode.WEB_PORTAL,
                            errorMessage = err.message ?: "Não foi possível carregar o folheto agora."
                        )
                    }
                }
            )
        }
    }

    fun openLeafletPdf(item: MassLeafletItem) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedLeaflet = item,
                    isLoadingPdf = true,
                    errorMessage = null,
                    viewMode = MassViewMode.PDF_VIEWER
                )
            }
            val result = repository.downloadAndRenderPdfPages(item.pdfUrl)
            result.fold(
                onSuccess = { pages ->
                    _uiState.update {
                        it.copy(
                            isLoadingPdf = false,
                            renderedPages = pages,
                            currentPageIndex = 0,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingPdf = false,
                            errorMessage = err.message ?: "Erro ao abrir PDF do folheto."
                        )
                    }
                }
            )
        }
    }
}
