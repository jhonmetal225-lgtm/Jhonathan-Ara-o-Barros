package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vigilia_prefs")

class PreferencesManager(private val context: Context) {
    private val fontScaleKey = floatPreferencesKey("prayer_font_size_sp")

    val prayerFontSizeSp: Flow<Float> = context.dataStore.data.map { prefs ->
        (prefs[fontScaleKey] ?: 20f).coerceIn(16f, 28f)
    }

    suspend fun setPrayerFontSizeSp(sizeSp: Float) {
        context.dataStore.edit { prefs ->
            prefs[fontScaleKey] = sizeSp.coerceIn(16f, 28f)
        }
    }
}
