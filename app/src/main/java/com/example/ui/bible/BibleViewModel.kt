package com.example.ui.bible

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.BibleArtworkHelper
import com.example.data.BibleVerse
import com.example.data.CatholicBibleRepository
import com.example.data.local.BibleChapterProgressEntity
import com.example.data.local.VigiliaDatabase
import com.example.model.BibleBookInfo
import com.example.model.BibleTestament
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibleUiState(
    val allBooks: List<BibleBookInfo> = emptyList(),
    val selectedTestament: BibleTestament? = null,
    val searchQuery: String = "",
    val completedChaptersByBook: Map<String, Set<Int>> = emptyMap(),
    val bookImageUrls: Map<Int, String> = emptyMap(),
    val selectedBook: BibleBookInfo? = null,
    val selectedChapter: Int? = null,
    val verses: List<BibleVerse> = emptyList(),
    val isLoadingChapter: Boolean = false,
    val chapterError: String? = null
)

class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CatholicBibleRepository(application)
    private val dao = VigiliaDatabase.getInstance(application).vigiliaDao()
    private val ttsController = LiturgyTtsController(application)

    private val _uiState = MutableStateFlow(
        BibleUiState(
            allBooks = repository.allCatholicBooks,
            bookImageUrls = BibleArtworkHelper.getCachedBookImageUrls(application)
        )
    )
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()
    val ttsState: StateFlow<TtsUiState> = ttsController.state

    init {
        viewModelScope.launch {
            dao.observeAllBibleProgress().collect { list ->
                val grouped = list.groupBy { it.bookAbbr }
                    .mapValues { (_, items) -> items.map { it.chapterNumber }.toSet() }
                _uiState.update { it.copy(completedChaptersByBook = grouped) }
            }
        }
        viewModelScope.launch {
            val resolved = BibleArtworkHelper.fetchMissingBookImageUrls(
                context = getApplication(),
                onProgress = { partial ->
                    if (partial.isNotEmpty()) {
                        _uiState.update { it.copy(bookImageUrls = partial) }
                    }
                }
            )
            if (resolved.isNotEmpty()) {
                _uiState.update { it.copy(bookImageUrls = resolved) }
            }
        }
    }

    fun selectTestament(testament: BibleTestament?) {
        _uiState.update { it.copy(selectedTestament = testament) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openBook(book: BibleBookInfo) {
        ttsController.stop()
        _uiState.update {
            it.copy(
                selectedBook = book,
                selectedChapter = null,
                verses = emptyList(),
                chapterError = null
            )
        }
    }

    fun closeBook() {
        ttsController.stop()
        _uiState.update {
            it.copy(
                selectedBook = null,
                selectedChapter = null,
                verses = emptyList(),
                chapterError = null
            )
        }
    }

    fun openChapter(chapter: Int) {
        val book = _uiState.value.selectedBook ?: return
        ttsController.stop()
        _uiState.update {
            it.copy(
                selectedChapter = chapter,
                isLoadingChapter = true,
                chapterError = null,
                verses = emptyList()
            )
        }
        viewModelScope.launch {
            val result = repository.loadChapterVerses(book, chapter)
            result.fold(
                onSuccess = { loaded ->
                    _uiState.update {
                        it.copy(
                            isLoadingChapter = false,
                            verses = loaded,
                            chapterError = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingChapter = false,
                            chapterError = err.message ?: "Erro ao carregar capítulo."
                        )
                    }
                }
            )
        }
    }

    fun closeChapter() {
        ttsController.stop()
        _uiState.update {
            it.copy(
                selectedChapter = null,
                verses = emptyList(),
                chapterError = null
            )
        }
    }

    fun toggleChapterCompleted(bookAbbr: String, chapter: Int) {
        val id = "$bookAbbr:$chapter"
        val isDone = _uiState.value.completedChaptersByBook[bookAbbr]?.contains(chapter) == true
        viewModelScope.launch {
            if (isDone) {
                dao.unmarkChapterCompleted(id)
            } else {
                dao.markChapterCompleted(
                    BibleChapterProgressEntity(
                        id = id,
                        bookAbbr = bookAbbr,
                        chapterNumber = chapter
                    )
                )
            }
        }
    }

    fun speakCurrentChapter() {
        val book = _uiState.value.selectedBook ?: return
        val chapter = _uiState.value.selectedChapter ?: return
        val verses = _uiState.value.verses
        if (verses.isEmpty()) return
        val fullText = buildString {
            append("${book.name}, capítulo $chapter. ")
            verses.forEach { v ->
                append(v.text)
                append(" ")
            }
        }
        ttsController.speakText("bible_${book.abbr}_$chapter", "${book.name} $chapter", fullText)
    }

    fun stopAudio() {
        ttsController.stop()
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}
