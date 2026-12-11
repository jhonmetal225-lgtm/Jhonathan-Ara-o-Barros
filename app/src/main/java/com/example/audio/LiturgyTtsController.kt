package com.example.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.LiturgyReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isPlayingAll: Boolean = false,
    val activeReadingId: String? = null,
    val activeReadingLabel: String? = null,
    val speechRate: Float = 1.0f,
    val errorMessage: String? = null
)

class LiturgyTtsController(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var pendingChunks: MutableList<Pair<String, String>> = mutableListOf() // (readingId#label, chunkText)

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@post
                    val ptBr = Locale("pt", "BR")
                    val result = engine.setLanguage(ptBr)
                    val langResult = if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale("pt"))
                    } else {
                        result
                    }
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        _state.update {
                            it.copy(
                                isReady = false,
                                errorMessage = "Voz em português não disponível nas configurações de síntese de voz do aparelho."
                            )
                        }
                    } else {
                        engine.setSpeechRate(_state.value.speechRate)
                        attachListener(engine)
                        _state.update { it.copy(isReady = true, errorMessage = null) }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isReady = false,
                            errorMessage = "Não foi possível iniciar o motor de áudio do aparelho."
                        )
                    }
                }
            }
        }
    }

    private fun attachListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val meta = utteranceId?.split("|", limit = 3)
                val readingId = meta?.getOrNull(0)
                val readingLabel = meta?.getOrNull(1)
                mainHandler.post {
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            activeReadingId = readingId,
                            activeReadingLabel = readingLabel
                        )
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    if (pendingChunks.isNotEmpty()) {
                        speakNextQueuedChunk()
                    } else {
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isPlayingAll = false,
                                activeReadingId = null,
                                activeReadingLabel = null
                            )
                        }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    pendingChunks.clear()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPlayingAll = false,
                            activeReadingId = null,
                            activeReadingLabel = null,
                            errorMessage = "Erro ao reproduzir o áudio da leitura."
                        )
                    }
                }
            }
        })
    }

    fun speakSingleReading(reading: LiturgyReading) {
        speakText(reading.id, reading.label, reading.buildSpeechText())
    }

    fun speakText(id: String, label: String, text: String) {
        if (!_state.value.isReady) {
            _state.update {
                it.copy(errorMessage = "Voz em português indisponível neste dispositivo.")
            }
            return
        }
        if (text.isBlank()) return
        stopInternal()
        val chunks = splitIntoChunks(text)
        chunks.forEach { chunk ->
            pendingChunks.add("$id|$label" to chunk)
        }
        _state.update {
            it.copy(
                isPlaying = true,
                isPlayingAll = false,
                activeReadingId = id,
                activeReadingLabel = label,
                errorMessage = null
            )
        }
        speakNextQueuedChunk()
    }

    fun speakAllReadings(readings: List<LiturgyReading>) {
        if (!_state.value.isReady) {
            _state.update {
                it.copy(errorMessage = "Voz em português indisponível neste dispositivo.")
            }
            return
        }
        if (readings.isEmpty()) return
        stopInternal()
        readings.forEach { reading ->
            val chunks = splitIntoChunks(reading.buildSpeechText())
            chunks.forEach { chunk ->
                pendingChunks.add("${reading.id}|${reading.label}" to chunk)
            }
        }
        val first = readings.first()
        _state.update {
            it.copy(
                isPlaying = true,
                isPlayingAll = true,
                activeReadingId = first.id,
                activeReadingLabel = first.label,
                errorMessage = null
            )
        }
        speakNextQueuedChunk()
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.8f, 1.3f)
        tts?.setSpeechRate(clamped)
        _state.update { it.copy(speechRate = clamped) }
    }

    fun stop() {
        stopInternal()
        _state.update {
            it.copy(
                isPlaying = false,
                isPlayingAll = false,
                activeReadingId = null,
                activeReadingLabel = null
            )
        }
    }

    private fun stopInternal() {
        pendingChunks.clear()
        tts?.stop()
    }

    private fun speakNextQueuedChunk() {
        val engine = tts ?: return
        if (pendingChunks.isEmpty()) return
        val (meta, text) = pendingChunks.removeAt(0)
        val utteranceId = "$meta|${System.nanoTime()}"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun splitIntoChunks(text: String, maxChars: Int = 2800): List<String> {
        if (text.length <= maxChars) return listOf(text)
        val chunks = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            var end = (start + maxChars).coerceAtMost(text.length)
            if (end < text.length) {
                val lastPeriod = text.lastIndexOf('.', end)
                if (lastPeriod > start + 200) {
                    end = lastPeriod + 1
                } else {
                    val lastSpace = text.lastIndexOf(' ', end)
                    if (lastSpace > start + 200) {
                        end = lastSpace + 1
                    }
                }
            }
            chunks.add(text.substring(start, end).trim())
            start = end
        }
        return chunks.filter { it.isNotBlank() }
    }

    fun release() {
        stopInternal()
        tts?.shutdown()
        tts = null
    }
}
