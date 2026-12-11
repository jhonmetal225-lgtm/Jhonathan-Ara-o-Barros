package com.example.ui.liturgy

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.LiturgyRepository
import com.example.model.DailyLiturgy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface LiturgyUiState {
    data object Loading : LiturgyUiState
    data class Success(
        val liturgy: DailyLiturgy,
        val selectedReadingIndex: Int = 0
    ) : LiturgyUiState
}

class LiturgyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LiturgyRepository()
    private val ttsController = LiturgyTtsController(application)

    private val _selectedDate = MutableStateFlow(Calendar.getInstance())
    val selectedDate: StateFlow<Calendar> = _selectedDate.asStateFlow()

    private val _uiState = MutableStateFlow<LiturgyUiState>(LiturgyUiState.Loading)
    val uiState: StateFlow<LiturgyUiState> = _uiState.asStateFlow()

    val ttsState: StateFlow<TtsUiState> = ttsController.state

    init {
        loadForDate(_selectedDate.value)
    }

    fun selectDate(calendar: Calendar) {
        ttsController.stop()
        val copy = calendar.clone() as Calendar
        _selectedDate.value = copy
        loadForDate(copy)
    }

    fun shiftWeek(deltaWeeks: Int) {
        ttsController.stop()
        val next = (_selectedDate.value.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, deltaWeeks * 7)
        }
        _selectedDate.value = next
        loadForDate(next)
    }

    fun shiftDay(delta: Int) {
        ttsController.stop()
        val next = (_selectedDate.value.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, delta)
        }
        _selectedDate.value = next
        loadForDate(next)
    }

    fun resetToToday() {
        ttsController.stop()
        val today = Calendar.getInstance()
        _selectedDate.value = today
        loadForDate(today)
    }

    fun selectReading(index: Int) {
        val current = _uiState.value
        if (current is LiturgyUiState.Success) {
            val safeIndex = index.coerceIn(0, (current.liturgy.readings.size - 1).coerceAtLeast(0))
            _uiState.value = current.copy(selectedReadingIndex = safeIndex)
        }
    }

    fun speakCurrentReading() {
        val current = _uiState.value as? LiturgyUiState.Success ?: return
        val reading = current.liturgy.readings.getOrNull(current.selectedReadingIndex) ?: return
        ttsController.speakSingleReading(reading)
    }

    fun speakAllReadings() {
        val current = _uiState.value as? LiturgyUiState.Success ?: return
        ttsController.speakAllReadings(current.liturgy.readings)
    }

    fun stopAudio() {
        ttsController.stop()
    }

    fun cycleSpeechRate() {
        val currentRate = ttsController.state.value.speechRate
        val nextRate = when {
            currentRate < 0.95f -> 1.0f
            currentRate < 1.1f -> 1.15f
            else -> 0.9f
        }
        ttsController.setSpeechRate(nextRate)
    }

    fun refresh() {
        ttsController.stop()
        loadForDate(_selectedDate.value)
    }

    private fun loadForDate(cal: Calendar) {
        viewModelScope.launch {
            _uiState.value = LiturgyUiState.Loading
            val liturgy = repository.getLiturgyForDate(cal.clone() as Calendar)
            _uiState.value = LiturgyUiState.Success(
                liturgy = liturgy,
                selectedReadingIndex = 0
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}
