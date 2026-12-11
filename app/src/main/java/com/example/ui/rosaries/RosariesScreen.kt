package com.example.ui.rosaries

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.RosariesRepository
import com.example.model.CatholicRosary
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material3.ElevatedCard
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.SaintAndContentRepository
import com.example.model.RosaryStep
import com.example.model.YouTubeVideoItem
import com.example.ui.theme.CormorantFontFamily
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RosariesViewModel(application: Application) : AndroidViewModel(application) {
    private val ttsController = LiturgyTtsController(application)
    private val contentRepository = SaintAndContentRepository()
    val ttsState: StateFlow<TtsUiState> = ttsController.state

    private val _dailyRosaryVideo = MutableStateFlow<YouTubeVideoItem?>(null)
    val dailyRosaryVideo: StateFlow<YouTubeVideoItem?> = _dailyRosaryVideo.asStateFlow()

    init {
        viewModelScope.launch {
            val todayRosary = RosariesRepository.getMarianoRosaryForDate(Calendar.getInstance())
            _dailyRosaryVideo.value = contentRepository.getDailyRosaryVideo(todayRosary.title, Calendar.getInstance())
        }
    }

    fun speakStep(rosaryId: String, step: RosaryStep) {
        val text = RosariesRepository.buildStepSpeechText(step)
        ttsController.speakText("${rosaryId}_${step.index}", step.title, text)
    }

    fun speakWholeRosary(rosary: CatholicRosary) {
        val text = RosariesRepository.buildWholeRosarySpeechText(rosary)
        ttsController.speakText(rosary.id, rosary.title, text)
    }

    fun stopAudio() {
        ttsController.stop()
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}

@DrawableRes
private fun artworkForRosary(rosary: CatholicRosary, stepIndex: Int = 0): Int {
    val gallery = when {
        rosary.id.contains("dolor") || rosary.id.contains("miseric") -> listOf(
            R.drawable.img_hero_confession_1796928327072,
            R.drawable.img_prayer_banner_1796920010007,
            R.drawable.img_occasion_rest_1796991055026,
            R.drawable.img_hero_rosary_1796928325850
        )
        rosary.id.contains("jose") -> listOf(
            R.drawable.img_card_joseph_sacred_1796928326148,
            R.drawable.img_occasion_meals_1796991052748,
            R.drawable.img_occasion_travel_1796991052343,
            R.drawable.img_hero_rosary_1796928325850
        )
        rosary.id.contains("miguel") -> listOf(
            R.drawable.img_hero_novena_1796928326692,
            R.drawable.img_liturgy_banner_1796920010214,
            R.drawable.img_bible_gospels_1796991055419,
            R.drawable.img_hero_rosary_1796928325850
        )
        rosary.id.contains("lumin") -> listOf(
            R.drawable.img_bible_gospels_1796991055419,
            R.drawable.img_liturgy_banner_1796920010214,
            R.drawable.img_card_marian_1796928326432,
            R.drawable.img_hero_rosary_1796928325850
        )
        else -> listOf(
            R.drawable.img_card_marian_1796928326432,
            R.drawable.img_hero_rosary_1796928325850,
            R.drawable.img_bible_gospels_1796991055419,
            R.drawable.img_occasion_rest_1796991055026
        )
    }
    return gallery[stepIndex.mod(gallery.size)]
}

@Composable
fun RosariesScreen(
    initialRosaryId: String? = null,
    onCompletedToday: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: RosariesViewModel = viewModel()
) {
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val dailyRosaryVideo by viewModel.dailyRosaryVideo.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val todayShortDate = remember {
        SimpleDateFormat("dd/MM", Locale("pt", "BR")).format(Calendar.getInstance().time)
    }
    val todayRosary = remember { RosariesRepository.getMarianoRosaryForDate(Calendar.getInstance()) }
    var activeRosary by remember { mutableStateOf<CatholicRosary?>(null) }
    var stepIndex by remember { mutableIntStateOf(0) }
    var beadProgress by remember { mutableIntStateOf(1) }

    LaunchedEffect(initialRosaryId) {
        if (!initialRosaryId.isNullOrBlank()) {
            val found = RosariesRepository.allRosaries.firstOrNull { it.id == initialRosaryId }
            if (found != null) {
                activeRosary = found
                stepIndex = 0
                beadProgress = 1
            }
        }
    }

    val rosary = activeRosary
    if (rosary != null) {
        BackHandler {
            viewModel.stopAudio()
            activeRosary = null
        }

        val currentStep = rosary.steps.getOrElse(stepIndex) { rosary.steps.first() }
        val totalSteps = rosary.steps.size
        val isLastStep = stepIndex >= totalSteps - 1

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = artworkForRosary(rosary)),
                            contentDescription = rosary.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.52f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.stopAudio()
                                    activeRosary = null
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar aos terços",
                                    tint = Color.White
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "Etapa ${stepIndex + 1} de $totalSteps • ${currentStep.sectionLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = rosary.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                item {
                    LinearProgressIndicator(
                        progress = { ((stepIndex + 1).toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                viewModel.speakStep(rosary.id, currentStep)
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ouvir etapa")
                        }
                        OutlinedButton(
                            onClick = { viewModel.speakWholeRosary(rosary) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Ouvir todo")
                        }
                        if (ttsState.isPlaying) {
                            OutlinedButton(
                                onClick = { viewModel.stopAudio() },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                            }
                        }
                    }
                }

                if (rosary.id == todayRosary.id && dailyRosaryVideo != null) {
                    item {
                        DatedRosaryVideoCard(
                            video = dailyRosaryVideo!!,
                            todayShortDate = todayShortDate,
                            onClick = { uriHandler.openUri(dailyRosaryVideo!!.watchUrl) }
                        )
                    }
                }

                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = artworkForRosary(rosary, stepIndex)),
                                contentDescription = currentStep.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(142.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Text(
                                text = currentStep.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Text(
                                text = currentStep.prayerText,
                                fontSize = 19.sp,
                                lineHeight = 29.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (currentStep.targetBeads > 1) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (b in 1..currentStep.targetBeads) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (b <= beadProgress) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (beadProgress < currentStep.targetBeads) {
                                            beadProgress += 1
                                        } else if (!isLastStep) {
                                            stepIndex += 1
                                            beadProgress = 1
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Filled.TouchApp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (beadProgress < currentStep.targetBeads) {
                                            "Avançar conta ($beadProgress/${currentStep.targetBeads})"
                                        } else {
                                            "Dezena completa — Avançar etapa"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (stepIndex > 0) {
                                    stepIndex -= 1
                                    beadProgress = 1
                                }
                            },
                            enabled = stepIndex > 0,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Anterior")
                        }

                        Button(
                            onClick = {
                                if (!isLastStep) {
                                    stepIndex += 1
                                    beadProgress = 1
                                } else {
                                    onCompletedToday()
                                    viewModel.stopAudio()
                                    activeRosary = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLastStep) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            if (isLastStep) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Concluir terço")
                            } else {
                                Text("Próxima parte")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Terços",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Reze cada mistério passo a passo ou escute com narração em áudio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Card: O Terço de Hoje (inspirado no visual de destaque com 5 mistérios e botão Rezar)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            activeRosary = todayRosary
                            stepIndex = 0
                            beadProgress = 1
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_rosary_1796928325850),
                        contentDescription = todayRosary.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xF0221811),
                                    0.62f to Color(0xBA332318),
                                    1.0f to Color(0x28000000)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "O TERÇO DE HOJE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD98E)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Headphones,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD98E),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "COM ÁUDIO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF3E7D7)
                                )
                            }
                            Text(
                                text = todayRosary.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${todayRosary.daysLabel} • Cerca de 20 minutos",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE7DACB)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(5) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .border(1.4.dp, Color(0xFFD6B98C), CircleShape)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    activeRosary = todayRosary
                                    stepIndex = 0
                                    beadProgress = 1
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9C2E2E),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Rezar", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            dailyRosaryVideo?.let { video ->
                item {
                    DatedRosaryVideoCard(
                        video = video,
                        todayShortDate = todayShortDate,
                        onClick = { uriHandler.openUri(video.watchUrl) }
                    )
                }
            }

            item {
                Text(
                    text = "Todos os Terços Católicos",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            items(RosariesRepository.allRosaries, key = { it.id }) { item ->
                val isToday = item.id == todayRosary.id
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeRosary = item
                            stepIndex = 0
                            beadProgress = 1
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = artworkForRosary(item)),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isToday) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "De hoje",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.daysLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DatedRosaryVideoCard(
    video: YouTubeVideoItem,
    todayShortDate: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 112.dp, height = 74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(video.thumbnailUrl)
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0.0.0 Safari/537.36"
                        )
                        .crossfade(true)
                        .build(),
                    contentDescription = video.title,
                    placeholder = painterResource(R.drawable.img_card_marian_1796928326432),
                    error = painterResource(R.drawable.img_card_marian_1796928326432),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.OndemandVideo,
                        contentDescription = null,
                        tint = Color(0xFFB71C1C),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "TERÇO DE HOJE ($todayShortDate) • ${video.channelName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${video.durationBadge} • Toque para rezar no YouTube",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
