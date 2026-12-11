package com.example.ui.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.DailyPrayerRepository
import com.example.data.LiturgyRepository
import com.example.data.NovenasRepository
import com.example.data.OneMinutePrayerRepository
import com.example.data.RosariesRepository
import com.example.data.SaintAndContentRepository
import com.example.data.local.HomeCompletionEntity
import com.example.data.local.VigiliaDatabase
import com.example.model.CatholicNovena
import com.example.model.CatholicRosary
import com.example.model.DailyLiturgy
import com.example.model.DailyPrayer
import com.example.model.KidsBibleStory
import com.example.model.LiturgicalCalendarDay
import com.example.model.LiturgicalColor
import com.example.model.OneMinutePrayerItem
import com.example.model.SaintOfDay
import com.example.model.YouTubeVideoItem
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WeekCandleDay(
    val dateIso: String,
    val dateFormatted: String,
    val dayShortLabel: String,
    val dayNumber: Int,
    val completedCount: Int,
    val isLit: Boolean,
    val isToday: Boolean,
    val liturgicalColor: LiturgicalColor,
    val celebrationName: String
)

object AltarSectionIds {
    const val VELAS = "velas"
    const val ORACAO_DIARIA = "oracao_diaria"
    const val TERCO_DIA = "terco_dia"
    const val ORACAO_UM_MINUTO = "oracao_um_minuto"
    const val SANTO_DIA = "santo_dia"
    const val HOMILIA_DIA = "homilia_dia"
    const val PRATICAS_GRID = "praticas_grid"
    const val ORACOES_OCASIAO = "oracoes_ocasiao"
    const val GUIA_CONFISSAO = "guia_confissao"
    const val VIDEOS_DIA = "videos_dia"
    const val CALENDARIO = "calendario"

    val defaultOrder = listOf(
        VELAS,
        ORACAO_DIARIA,
        TERCO_DIA,
        ORACAO_UM_MINUTO,
        SANTO_DIA,
        HOMILIA_DIA,
        PRATICAS_GRID,
        ORACOES_OCASIAO,
        GUIA_CONFISSAO,
        VIDEOS_DIA,
        CALENDARIO
    )

    fun labelFor(id: String): String = when (id) {
        VELAS -> "Caminhada Semanal e Vela 3D"
        ORACAO_DIARIA -> "Oração Diária"
        TERCO_DIA -> "Terço Mariano do Dia"
        ORACAO_UM_MINUTO -> "Oração em 1 min e 3 min"
        SANTO_DIA -> "Santo do Dia"
        HOMILIA_DIA -> "Homilia do Dia"
        PRATICAS_GRID -> "Novena, Exame e Bíblia 3D"
        ORACOES_OCASIAO -> "Orações por Ocasião"
        GUIA_CONFISSAO -> "Guia Prático da Confissão"
        VIDEOS_DIA -> "Vídeos do Dia (3, 5 e 10 min)"
        CALENDARIO -> "Calendário Litúrgico"
        else -> id
    }
}

data class HomeUiState(
    val todayIso: String = "",
    val todayFormatted: String = "",
    val selectedCandleDateIso: String = "",
    val weekCandles: List<WeekCandleDay> = emptyList(),
    val completedItemIdsToday: Set<String> = emptySet(),
    val dailyPrayer: DailyPrayer = DailyPrayerRepository.getPrayerForDate(Calendar.getInstance()),
    val todayRosary: CatholicRosary = RosariesRepository.getMarianoRosaryForDate(Calendar.getInstance()),
    val quickPrayerCards: List<OneMinutePrayerItem> = OneMinutePrayerRepository.getDailyQuickPrayers(Calendar.getInstance()),
    val quickPrayerVideos: Map<Int, YouTubeVideoItem> = emptyMap(),
    val loadingQuickPrayerSlots: Set<Int> = setOf(0, 1),
    val oneMinutePrayer: OneMinutePrayerItem = OneMinutePrayerRepository.getPrayerForDate(Calendar.getInstance()),
    val oneMinuteVideo: YouTubeVideoItem? = null,
    val isLoadingOneMinuteVideo: Boolean = true,
    val monthNovenas: List<CatholicNovena> = NovenasRepository.getNovenasForMonth(Calendar.getInstance().get(Calendar.MONTH) + 1),
    val currentMonthName: String = "",
    val dailyVideos: List<YouTubeVideoItem> = emptyList(),
    val isLoadingVideos: Boolean = true,
    val saintOfDay: SaintOfDay? = null,
    val dailyLiturgy: DailyLiturgy? = null,
    val selectedHomilyDate: Calendar = Calendar.getInstance(),
    val homilyLiturgy: DailyLiturgy? = null,
    val homilyReflection: String = "",
    val homilyVideos: List<YouTubeVideoItem> = emptyList(),
    val isLoadingHomily: Boolean = true,
    val kidsBibleStories: List<KidsBibleStory> = emptyList(),
    val isResolvingKidsVideos: Boolean = false,
    val calendarMonthYearLabel: String = "",
    val calendarDays: List<LiturgicalCalendarDay> = emptyList(),
    val selectedCalendarDay: LiturgicalCalendarDay? = null,
    val altarSectionOrder: List<String> = AltarSectionIds.defaultOrder,
    val hiddenAltarSectionIds: Set<String> = emptySet()
)

object HomeActionIds {
    const val ORACAO_DIARIA = "oracao_diaria"
    const val TERCO_DIA = "terco_dia"
    const val ORACAO_UM_MINUTO = "oracao_um_minuto"
    const val NOVENA_MES = "novena_mes"
    const val ORACOES_OCASIAO = "oracoes_ocasiao"
    const val GUIA_CONFISSAO = "guia_confissao"
    const val VIDEOS_DIA = "videos_dia"
    const val HOMILIA_DIA = "homilia_dia"
    const val SANTO_DIA = "santo_dia"
    const val EXAME_CONSCIENCIA = "exame_consciencia"
    const val BIBLIA_INFANTIL = "biblia_infantil"
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = VigiliaDatabase.getInstance(application).vigiliaDao()
    private val liturgyRepository = LiturgyRepository()
    private val contentRepository = SaintAndContentRepository()
    private val ttsController = LiturgyTtsController(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val ttsState: StateFlow<TtsUiState> = ttsController.state

    private var calendarOffsetMonths = 0

    private val kidsCachePrefs = application.getSharedPreferences("vigilia_kids_3d_cache_v4", Context.MODE_PRIVATE)
    private val altarPrefs = application.getSharedPreferences("vigilia_altar_prefs_v1", Context.MODE_PRIVATE)

    init {
        val now = Calendar.getInstance()
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayIso = isoFormat.format(now.time)
        val todayFormatted = SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR"))
            .format(now.time)
            .replaceFirstChar { it.uppercase() }
        val monthName = now.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("pt", "BR"))
            ?.replaceFirstChar { it.uppercase() } ?: ""

        val weekDates = buildCurrentWeekMetadata(now, isoFormat)
        val preloadedKids = contentRepository.kidsBibleStories.map { story ->
            if (!story.directVideoUrl.isNullOrBlank() && !story.thumbnailUrl.isNullOrBlank()) {
                story
            } else {
                val cachedWatch = kidsCachePrefs.getString("url_${story.id}", null)
                val cachedThumb = kidsCachePrefs.getString("thumb_${story.id}", null)
                if (!cachedWatch.isNullOrBlank()) {
                    story.copy(directVideoUrl = cachedWatch, thumbnailUrl = cachedThumb ?: story.thumbnailUrl)
                } else story
            }
        }
        val (savedOrder, savedHidden) = loadAltarCustomization()

        _uiState.update {
            it.copy(
                todayIso = todayIso,
                todayFormatted = todayFormatted,
                selectedCandleDateIso = todayIso,
                currentMonthName = monthName,
                kidsBibleStories = preloadedKids,
                altarSectionOrder = savedOrder,
                hiddenAltarSectionIds = savedHidden
            )
        }

        loadLiturgicalCalendar(0)

        viewModelScope.launch {
            dao.observeHomeCompletionsForDates(weekDates.map { it.iso }).collect { completions ->
                val byDate = completions.groupBy { it.dateIso }
                val candles = weekDates.map { meta ->
                    val count = byDate[meta.iso]?.size ?: 0
                    WeekCandleDay(
                        dateIso = meta.iso,
                        dateFormatted = meta.formattedLabel,
                        dayShortLabel = meta.shortLabel,
                        dayNumber = meta.dayNum,
                        completedCount = count,
                        isLit = count >= 1,
                        isToday = meta.isToday,
                        liturgicalColor = meta.liturgicalColor,
                        celebrationName = meta.celebrationName
                    )
                }
                val todayIds = byDate[todayIso]?.map { it.itemId }?.toSet() ?: emptySet()
                _uiState.update {
                    it.copy(
                        weekCandles = candles,
                        completedItemIdsToday = todayIds
                    )
                }
            }
        }

        loadDynamicDailyContent()
        resolveKidsBibleVideos()
    }

    private fun loadDynamicDailyContent() {
        val cal = Calendar.getInstance()
        val quickCards = OneMinutePrayerRepository.getDailyQuickPrayers(cal)
        _uiState.update {
            it.copy(
                quickPrayerCards = quickCards,
                oneMinutePrayer = quickCards.firstOrNull() ?: it.oneMinutePrayer,
                loadingQuickPrayerSlots = quickCards.map { c -> c.slotIndex }.toSet(),
                isLoadingOneMinuteVideo = true
            )
        }

        viewModelScope.launch {
            val saint = contentRepository.getSaintOfDay(cal)
            _uiState.update { it.copy(saintOfDay = saint) }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingVideos = true) }
            val videos = contentRepository.getDailyFaithVideos(cal)
            _uiState.update { it.copy(dailyVideos = videos, isLoadingVideos = false) }
        }

        viewModelScope.launch {
            val usedVideoIds = mutableSetOf<String>()
            val resolvedMap = mutableMapOf<Int, YouTubeVideoItem>()
            for (card in quickCards) {
                val video = contentRepository.getQuickPrayerVideo(
                    item = card,
                    calendar = cal,
                    excludeVideoIds = usedVideoIds
                )
                val rawId = video.id.removePrefix("yt_").removePrefix("yt3d_")
                if (rawId.length == 11) usedVideoIds.add(rawId)
                resolvedMap[card.slotIndex] = video
                _uiState.update { state ->
                    state.copy(
                        quickPrayerVideos = resolvedMap.toMap(),
                        loadingQuickPrayerSlots = state.loadingQuickPrayerSlots - card.slotIndex,
                        oneMinuteVideo = resolvedMap[0] ?: state.oneMinuteVideo,
                        isLoadingOneMinuteVideo = card.slotIndex == 0 && resolvedMap[0] == null
                    )
                }
            }
            _uiState.update {
                it.copy(
                    loadingQuickPrayerSlots = emptySet(),
                    isLoadingOneMinuteVideo = false
                )
            }
        }

        loadHomilyForDate(cal, updateHomeDailyLiturgy = true)
    }

    private fun loadAltarCustomization(): Pair<List<String>, Set<String>> {
        val savedOrderRaw = altarPrefs.getString("order", null)
        val parsed = savedOrderRaw
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it in AltarSectionIds.defaultOrder }
            ?.distinct()
            ?: emptyList()
        val completeOrder = parsed + AltarSectionIds.defaultOrder.filter { it !in parsed }
        val hidden = altarPrefs.getStringSet("hidden", emptySet()) ?: emptySet()
        return completeOrder to hidden.filter { it in AltarSectionIds.defaultOrder }.toSet()
    }

    private fun persistAltarCustomization(order: List<String>, hidden: Set<String>) {
        altarPrefs.edit()
            .putString("order", order.joinToString(","))
            .putStringSet("hidden", hidden)
            .apply()
    }

    fun moveAltarSectionUp(id: String) {
        val current = _uiState.value.altarSectionOrder.toMutableList()
        val idx = current.indexOf(id)
        if (idx <= 0) return
        current[idx] = current[idx - 1].also { current[idx - 1] = current[idx] }
        persistAltarCustomization(current, _uiState.value.hiddenAltarSectionIds)
        _uiState.update { it.copy(altarSectionOrder = current) }
    }

    fun moveAltarSectionDown(id: String) {
        val current = _uiState.value.altarSectionOrder.toMutableList()
        val idx = current.indexOf(id)
        if (idx < 0 || idx >= current.lastIndex) return
        current[idx] = current[idx + 1].also { current[idx + 1] = current[idx] }
        persistAltarCustomization(current, _uiState.value.hiddenAltarSectionIds)
        _uiState.update { it.copy(altarSectionOrder = current) }
    }

    fun toggleAltarSectionVisibility(id: String) {
        val currentHidden = _uiState.value.hiddenAltarSectionIds.toMutableSet()
        val visibleCount = _uiState.value.altarSectionOrder.count { it !in currentHidden }
        if (id !in currentHidden && visibleCount <= 1) return
        if (id in currentHidden) currentHidden.remove(id) else currentHidden.add(id)
        persistAltarCustomization(_uiState.value.altarSectionOrder, currentHidden)
        _uiState.update { it.copy(hiddenAltarSectionIds = currentHidden) }
    }

    fun resetAltarCustomization() {
        persistAltarCustomization(AltarSectionIds.defaultOrder, emptySet())
        _uiState.update {
            it.copy(
                altarSectionOrder = AltarSectionIds.defaultOrder,
                hiddenAltarSectionIds = emptySet()
            )
        }
    }

    fun selectHomilyDate(calendar: Calendar) {
        ttsController.stop()
        loadHomilyForDate(calendar.clone() as Calendar, updateHomeDailyLiturgy = false)
    }

    fun shiftHomilyWeek(deltaWeeks: Int) {
        ttsController.stop()
        val next = (_uiState.value.selectedHomilyDate.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, deltaWeeks * 7)
        }
        loadHomilyForDate(next, updateHomeDailyLiturgy = false)
    }

    fun resetHomilyToToday() {
        ttsController.stop()
        loadHomilyForDate(Calendar.getInstance(), updateHomeDailyLiturgy = false)
    }

    private fun loadHomilyForDate(cal: Calendar, updateHomeDailyLiturgy: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedHomilyDate = cal.clone() as Calendar,
                    isLoadingHomily = true
                )
            }
            val liturgy = liturgyRepository.getLiturgyForDate(cal)
            val gospel = liturgy.readings.lastOrNull()
            val reflection = if (gospel != null) {
                contentRepository.buildGospelReflection(gospel.reference.ifBlank { gospel.title }, gospel.text)
            } else {
                "Medite hoje na Palavra do Senhor e procure viver um gesto concreto de caridade."
            }
            val homilies = contentRepository.getDailyHomilyVideos(cal, gospel?.reference ?: "")
            _uiState.update {
                it.copy(
                    dailyLiturgy = if (updateHomeDailyLiturgy || isSameDay(cal, Calendar.getInstance())) liturgy else it.dailyLiturgy,
                    homilyLiturgy = liturgy,
                    homilyReflection = reflection,
                    homilyVideos = homilies,
                    isLoadingHomily = false
                )
            }
        }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun persistKidsCache(story: com.example.model.KidsBibleStory) {
        val url = story.directVideoUrl ?: return
        kidsCachePrefs.edit()
            .putString("url_${story.id}", url)
            .putString("thumb_${story.id}", story.thumbnailUrl)
            .apply()
    }

    fun resolveKidsBibleVideos() {
        if (_uiState.value.isResolvingKidsVideos) return
        val stories = _uiState.value.kidsBibleStories
        if (stories.all { !it.directVideoUrl.isNullOrBlank() && !it.thumbnailUrl.isNullOrBlank() }) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingKidsVideos = true) }
            try {
                val pendingIndices = stories.indices.filter {
                    stories[it].directVideoUrl.isNullOrBlank() || stories[it].thumbnailUrl.isNullOrBlank()
                }
                for (batch in pendingIndices.chunked(4)) {
                    val resolvedBatch = coroutineScope {
                        batch.map { index ->
                            async {
                                val current = _uiState.value.kidsBibleStories[index]
                                index to contentRepository.resolveKidsVideo(current)
                            }
                        }.awaitAll()
                    }
                    _uiState.update { state ->
                        val nextList = state.kidsBibleStories.toMutableList()
                        resolvedBatch.forEach { (idx, story) ->
                            persistKidsCache(story)
                            nextList[idx] = story
                        }
                        state.copy(kidsBibleStories = nextList)
                    }
                }
            } finally {
                _uiState.update { it.copy(isResolvingKidsVideos = false) }
            }
        }
    }

    fun resolveAndOpenKidsStory(story: com.example.model.KidsBibleStory, onUrlReady: (String) -> Unit) {
        markCompletedIfNotYet(HomeActionIds.BIBLIA_INFANTIL)
        val direct = story.directVideoUrl
        if (!direct.isNullOrBlank()) {
            onUrlReady(direct)
            return
        }
        viewModelScope.launch {
            val resolved = contentRepository.resolveKidsVideo(story)
            persistKidsCache(resolved)
            _uiState.update { state ->
                state.copy(
                    kidsBibleStories = state.kidsBibleStories.map { if (it.id == resolved.id) resolved else it }
                )
            }
            onUrlReady(resolved.directVideoUrl ?: resolved.youtubeSearchUrl)
        }
    }

    fun selectCandleDay(dateIso: String) {
        _uiState.update { it.copy(selectedCandleDateIso = dateIso) }
    }

    fun shiftCalendarMonth(delta: Int) {
        calendarOffsetMonths += delta
        loadLiturgicalCalendar(calendarOffsetMonths)
    }

    fun selectCalendarDay(day: LiturgicalCalendarDay) {
        _uiState.update { it.copy(selectedCalendarDay = day) }
    }

    private fun loadLiturgicalCalendar(offsetMonths: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, offsetMonths)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val label = SimpleDateFormat("MMMM 'de' yyyy", Locale("pt", "BR"))
            .format(cal.time)
            .replaceFirstChar { it.uppercase() }
        val days = contentRepository.getMonthLiturgicalCalendar(year, month)
        val selected = days.firstOrNull { it.isToday } ?: days.firstOrNull()
        _uiState.update {
            it.copy(
                calendarMonthYearLabel = label,
                calendarDays = days,
                selectedCalendarDay = selected
            )
        }
    }

    fun quickPrayerActionId(slotIndex: Int): String = "oracao_rapida_$slotIndex"

    fun toggleQuickPrayerCompletion(slotIndex: Int) {
        val todayIso = _uiState.value.todayIso
        if (todayIso.isBlank()) return
        val slotId = quickPrayerActionId(slotIndex)
        val completed = _uiState.value.completedItemIdsToday
        val isDone = completed.contains(slotId)
        viewModelScope.launch {
            if (isDone) {
                dao.unmarkHomeItemCompleted("$todayIso:$slotId")
                val anyRemainingSlot = _uiState.value.quickPrayerCards
                    .map { it.slotIndex }
                    .filter { it != slotIndex }
                    .any { completed.contains(quickPrayerActionId(it)) }
                if (!anyRemainingSlot) {
                    dao.unmarkHomeItemCompleted("$todayIso:${HomeActionIds.ORACAO_UM_MINUTO}")
                }
            } else {
                dao.markHomeItemCompleted(
                    HomeCompletionEntity(
                        id = "$todayIso:$slotId",
                        dateIso = todayIso,
                        itemId = slotId
                    )
                )
                if (!completed.contains(HomeActionIds.ORACAO_UM_MINUTO)) {
                    dao.markHomeItemCompleted(
                        HomeCompletionEntity(
                            id = "$todayIso:${HomeActionIds.ORACAO_UM_MINUTO}",
                            dateIso = todayIso,
                            itemId = HomeActionIds.ORACAO_UM_MINUTO
                        )
                    )
                }
            }
        }
    }

    fun markQuickPrayerCompletedIfNotYet(slotIndex: Int) {
        markCompletedIfNotYet(quickPrayerActionId(slotIndex))
        markCompletedIfNotYet(HomeActionIds.ORACAO_UM_MINUTO)
    }

    fun toggleItemCompletion(itemId: String) {
        val todayIso = _uiState.value.todayIso
        if (todayIso.isBlank()) return
        val key = "$todayIso:$itemId"
        val isCurrentlyDone = _uiState.value.completedItemIdsToday.contains(itemId)
        viewModelScope.launch {
            if (isCurrentlyDone) {
                dao.unmarkHomeItemCompleted(key)
            } else {
                dao.markHomeItemCompleted(
                    HomeCompletionEntity(
                        id = key,
                        dateIso = todayIso,
                        itemId = itemId
                    )
                )
            }
        }
    }

    fun markCompletedIfNotYet(itemId: String) {
        val todayIso = _uiState.value.todayIso
        if (todayIso.isBlank()) return
        if (!_uiState.value.completedItemIdsToday.contains(itemId)) {
            viewModelScope.launch {
                dao.markHomeItemCompleted(
                    HomeCompletionEntity(
                        id = "$todayIso:$itemId",
                        dateIso = todayIso,
                        itemId = itemId
                    )
                )
            }
        }
    }

    fun speakText(id: String, label: String, text: String) {
        ttsController.speakText(id, label, text)
    }

    fun stopAudio() {
        ttsController.stop()
    }

    private fun buildCurrentWeekMetadata(
        today: Calendar,
        isoFormat: SimpleDateFormat
    ): List<WeekMeta> {
        val cal = (today.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            val dow = get(Calendar.DAY_OF_WEEK)
            val diffFromMonday = if (dow == Calendar.SUNDAY) 6 else (dow - Calendar.MONDAY)
            add(Calendar.DAY_OF_YEAR, -diffFromMonday)
        }
        val todayIso = isoFormat.format(today.time)
        val dayFmt = SimpleDateFormat("EEEE, dd/MM", Locale("pt", "BR"))
        val labels = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
        return (0..6).map { offset ->
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val iso = isoFormat.format(dayCal.time)
            val (litColor, celebName) = contentRepository.getLiturgicalInfoForDate(dayCal)
            WeekMeta(
                iso = iso,
                formattedLabel = dayFmt.format(dayCal.time).replaceFirstChar { it.uppercase() },
                shortLabel = labels[offset],
                dayNum = dayCal.get(Calendar.DAY_OF_MONTH),
                isToday = iso == todayIso,
                liturgicalColor = litColor,
                celebrationName = celebName
            )
        }
    }

    private data class WeekMeta(
        val iso: String,
        val formattedLabel: String,
        val shortLabel: String,
        val dayNum: Int,
        val isToday: Boolean,
        val liturgicalColor: LiturgicalColor,
        val celebrationName: String
    )

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}
