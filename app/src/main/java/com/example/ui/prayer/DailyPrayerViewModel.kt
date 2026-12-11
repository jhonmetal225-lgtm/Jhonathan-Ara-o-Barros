package com.example.ui.prayer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyPrayerRepository
import com.example.data.PreferencesManager
import com.example.model.DailyPrayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class DailyPrayerUiState(
    val selectedDate: Calendar = Calendar.getInstance(),
    val prayer: DailyPrayer = DailyPrayerRepository.getPrayerForDate(Calendar.getInstance()),
    val fontSizeSp: Float = 21.5f,
    val completedToday: Boolean = false
)

class DailyPrayerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)

    private val _uiState = MutableStateFlow(DailyPrayerUiState())
    val uiState: StateFlow<DailyPrayerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.prayerFontSizeSp.collect { savedSize ->
                _uiState.update { it.copy(fontSizeSp = savedSize) }
            }
        }
    }

    fun selectDate(calendar: Calendar) {
        val cal = calendar.clone() as Calendar
        _uiState.update {
            it.copy(
                selectedDate = cal,
                prayer = DailyPrayerRepository.getPrayerForDate(cal),
                completedToday = false
            )
        }
    }

    fun shiftWeek(deltaWeeks: Int) {
        val cal = (_uiState.value.selectedDate.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, deltaWeeks * 7)
        }
        selectDate(cal)
    }

    fun shiftDay(delta: Int) {
        val cal = (_uiState.value.selectedDate.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, delta)
        }
        selectDate(cal)
    }

    fun resetToToday() {
        selectDate(Calendar.getInstance())
    }

    fun increaseFontSize() {
        val next = (_uiState.value.fontSizeSp + 2f).coerceAtMost(28f)
        viewModelScope.launch { prefs.setPrayerFontSizeSp(next) }
    }

    fun decreaseFontSize() {
        val next = (_uiState.value.fontSizeSp - 2f).coerceAtLeast(16f)
        viewModelScope.launch { prefs.setPrayerFontSizeSp(next) }
    }

    fun toggleCompleted() {
        _uiState.update { it.copy(completedToday = !it.completedToday) }
    }
}
