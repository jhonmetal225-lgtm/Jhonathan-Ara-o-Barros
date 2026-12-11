package com.example.ui.conscience

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.ConscienceAiService
import com.example.domain.ConscienceAnalyzer
import com.example.model.ConscienceAnalysis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ConscienceViewModel"

data class ConscienceUiState(
    val inputText: String = "",
    val isAnalyzing: Boolean = false,
    val errorMessage: String? = null,
    val analysis: ConscienceAnalysis? = null,
    val isOfflineCatechismResult: Boolean = false
)

class ConscienceViewModel : ViewModel() {

    private val aiService = ConscienceAiService()

    private val _uiState = MutableStateFlow(ConscienceUiState())
    val uiState: StateFlow<ConscienceUiState> = _uiState.asStateFlow()

    fun onTextChange(newText: String) {
        _uiState.update { it.copy(inputText = newText, errorMessage = null) }
    }

    fun analyze() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    errorMessage = null,
                    isOfflineCatechismResult = false
                )
            }
            try {
                val aiResult = aiService.analyzeSituation(text)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysis = aiResult,
                        errorMessage = null,
                        isOfflineCatechismResult = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Análise teológica expirou", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = "A análise demorou mais que o esperado. Verifique sua conexão e tente novamente ou use a análise básica offline."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Erro na análise via Firebase AI Logic", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = e.localizedMessage
                            ?: "Não foi possível consultar a análise teológica online agora."
                    )
                }
            }
        }
    }

    fun analyzeOfflineWithCatechism() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return
        val localResult = ConscienceAnalyzer.analyze(text)
        _uiState.update {
            it.copy(
                isAnalyzing = false,
                errorMessage = null,
                analysis = localResult,
                isOfflineCatechismResult = true
            )
        }
    }

    fun clearAll() {
        _uiState.value = ConscienceUiState()
    }
}
