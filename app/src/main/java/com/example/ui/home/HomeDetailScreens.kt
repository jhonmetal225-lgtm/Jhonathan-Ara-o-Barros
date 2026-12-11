package com.example.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.BibleTestament
import com.example.ui.components.LiturgicalWeekHeader
import com.example.ui.theme.CormorantFontFamily

@Composable
fun HomilyScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val liturgy = state.homilyLiturgy ?: state.dailyLiturgy
    val gospel = liturgy?.readings?.lastOrNull()
    val isDone = state.completedItemIdsToday.contains(HomeActionIds.HOMILIA_DIA)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            LiturgicalWeekHeader(
                title = "Homilia do dia",
                selectedDate = state.selectedHomilyDate,
                onSelectDate = viewModel::selectHomilyDate,
                onShiftWeek = viewModel::shiftHomilyWeek,
                onTodayClick = viewModel::resetHomilyToToday,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                liturgy?.let { lit ->
                    item {
                        Text(
                            text = "${lit.formattedDate} • ${lit.celebrationTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (state.isLoadingHomily) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp))
                            Text("Carregando Evangelho e homilias do dia...")
                        }
                    }
                } else {
                    // Evangelho do Dia
                    if (gospel != null) {
                        item {
                            val normalizedGospelText = remember(gospel.text) { normalizeAlignedParagraphs(gospel.text) }
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "EVANGELHO DO DIA • ${gospel.reference}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (gospel.title.isNotBlank()) {
                                        Text(
                                            text = gospel.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Start
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    Text(
                                        text = normalizedGospelText,
                                        fontSize = 18.sp,
                                        lineHeight = 29.sp,
                                        textAlign = TextAlign.Start,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Reflexão do Evangelho + Áudio
                    item {
                        val normalizedReflection = remember(state.homilyReflection) {
                            normalizeAlignedParagraphs(state.homilyReflection)
                        }
                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Reflexão do Evangelho",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = CormorantFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = normalizedReflection,
                                    fontSize = 17.5.sp,
                                    lineHeight = 28.sp,
                                    textAlign = TextAlign.Start,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val fullSpeech = buildString {
                                                if (gospel != null) {
                                                    append("Evangelho do dia. ${gospel.reference}. ${gospel.text}. ")
                                                }
                                                append("Reflexão. ${state.homilyReflection}")
                                            }
                                            viewModel.speakText("homily", "Homilia do Dia", fullSpeech)
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ouvir Evangelho e Reflexão")
                                    }
                                    if (ttsState.isPlaying) {
                                        OutlinedButton(
                                            onClick = { viewModel.stopAudio() },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Stop, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Parar")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3 Vídeos do YouTube da Homilia do Evangelho do Dia
                    item {
                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "3 Homilias do Dia no YouTube",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Escolha um pregador para assistir à homilia do Evangelho selecionado:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                state.homilyVideos.forEach { video ->
                                    YouTubeVideoRow(
                                        video = video,
                                        onClick = {
                                            viewModel.markCompletedIfNotYet(HomeActionIds.HOMILIA_DIA)
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl)))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { viewModel.toggleItemCompletion(HomeActionIds.HOMILIA_DIA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isDone) "Homilia concluída hoje" else "Marcar homilia como concluída")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SaintOfDayScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val saint = state.saintOfDay
    val isDone = state.completedItemIdsToday.contains(HomeActionIds.SANTO_DIA)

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = {
                        viewModel.stopAudio()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                    Text(
                        text = "Santo do Dia",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (saint != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        if (!saint.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = saint.imageUrl,
                                contentDescription = saint.name,
                                contentScale = ContentScale.Crop,
                                error = painterResource(id = R.drawable.img_prayer_banner_1796920010007),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_prayer_banner_1796920010007),
                                contentDescription = saint.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Text(
                                text = saint.feastTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFE0A3)
                            )
                            Text(
                                text = saint.name,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = saint.bioTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFEDE1D4)
                            )
                        }
                    }
                }

                item {
                    val normalizedHistory = remember(saint.history) { normalizeAlignedParagraphs(saint.history) }
                    val normalizedPrayer = remember(saint.prayer) { normalizeAlignedParagraphs(saint.prayer) }
                    ElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "História",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = normalizedHistory,
                                fontSize = 17.sp,
                                lineHeight = 27.sp,
                                textAlign = TextAlign.Start,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Text(
                                text = "Oração",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = normalizedPrayer,
                                fontSize = 17.sp,
                                lineHeight = 27.sp,
                                fontStyle = FontStyle.Italic,
                                textAlign = TextAlign.Start,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.speakText(
                                            "saint",
                                            saint.name,
                                            "${saint.name}. ${saint.history}. Oração. ${saint.prayer}"
                                        )
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ouvir história e oração")
                                }
                                if (ttsState.isPlaying) {
                                    OutlinedButton(
                                        onClick = { viewModel.stopAudio() },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Stop, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Parar")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.toggleItemCompletion(HomeActionIds.SANTO_DIA) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isDone) "Santo do dia concluído" else "Marcar como concluído")
                    }
                }
            }
        }
    }
}

@Composable
fun KidsBibleScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedTestament by remember { mutableStateOf<BibleTestament?>(null) }
    val isDone = state.completedItemIdsToday.contains(HomeActionIds.BIBLIA_INFANTIL)

    val stories = remember(state.kidsBibleStories, selectedTestament) {
        if (selectedTestament == null) state.kidsBibleStories
        else state.kidsBibleStories.filter { it.testament == selectedTestament }
    }
    val groupedStories = remember(stories) {
        stories.groupBy { it.sectionTitle }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                    Column {
                        Text(
                            text = "Bíblia Infantil 3D",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${state.kidsBibleStories.size} histórias • Somente animação 3D (sem 2D)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kids_bible_banner_1796922269181),
                        contentDescription = "Bíblia Infantil 3D",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Histórias Bíblicas em Animação 3D",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Somente animações em 3D no YouTube • Antigo e Novo Testamento",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFECD1)
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTestament == null,
                        onClick = { selectedTestament = null },
                        label = { Text("Todas (${state.kidsBibleStories.size})") }
                    )
                    FilterChip(
                        selected = selectedTestament == BibleTestament.OLD,
                        onClick = { selectedTestament = BibleTestament.OLD },
                        label = { Text("Antigo") }
                    )
                    FilterChip(
                        selected = selectedTestament == BibleTestament.NEW,
                        onClick = { selectedTestament = BibleTestament.NEW },
                        label = { Text("Novo") }
                    )
                }
            }

            groupedStories.forEach { (sectionTitle, sectionStories) ->
                item(key = "section_$sectionTitle") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 20.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(sectionStories, key = { it.id }) { story ->
                    var resolvingThis by remember(story.id) { mutableStateOf(false) }
                    val fallbackArt = remember(story.id) {
                        if (story.testament == BibleTestament.OLD) R.drawable.img_kids_bible_banner_1796922269181
                        else R.drawable.img_liturgy_banner_1796920010214
                    }

                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kids_story_${story.id}")
                            .clickable(enabled = !resolvingThis) {
                                val targetUrl = story.directVideoUrl
                                if (!targetUrl.isNullOrBlank()) {
                                    viewModel.markCompletedIfNotYet(HomeActionIds.BIBLIA_INFANTIL)
                                    openKidsYouTubeVideo(context, targetUrl)
                                } else {
                                    resolvingThis = true
                                    viewModel.resolveAndOpenKidsStory(story) { resolvedUrl ->
                                        resolvingThis = false
                                        openKidsYouTubeVideo(context, resolvedUrl)
                                    }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 122.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1E2D24)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = fallbackArt),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (!story.thumbnailUrl.isNullOrBlank()) {
                                    val thumbRequest = remember(story.thumbnailUrl) {
                                        ImageRequest.Builder(context)
                                            .data(story.thumbnailUrl)
                                            .addHeader(
                                                "User-Agent",
                                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
                                            )
                                            .crossfade(true)
                                            .build()
                                    }
                                    AsyncImage(
                                        model = thumbRequest,
                                        contentDescription = story.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.24f))
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xCC9B2C2C),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (resolvingThis) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = Color.White
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.PlayCircleFilled,
                                                contentDescription = "Assistir animação 3D",
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Black.copy(alpha = 0.68f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(5.dp)
                                ) {
                                    Text(
                                        text = "3D",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "${story.testament.labelPt} • ${story.reference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = story.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.toggleItemCompletion(HomeActionIds.BIBLIA_INFANTIL) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDone) "Bíblia infantil concluída hoje" else "Marcar como concluído")
                }
            }
        }
    }
}

private fun openKidsYouTubeVideo(context: Context, url: String) {
    val uri = Uri.parse(url)
    val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val openedDirect = runCatching {
        context.startActivity(viewIntent)
    }.isSuccess
    if (!openedDirect) {
        val openedChooser = runCatching {
            val chooser = Intent.createChooser(viewIntent, "Abrir vídeo 3D no YouTube").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }.isSuccess
        if (!openedChooser) {
            Toast.makeText(
                context,
                "Não foi possível abrir o YouTube neste dispositivo.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

private fun normalizeAlignedParagraphs(raw: String): String {
    return raw
        .replace("\r\n", "\n")
        .replace(Regex("[ \t]+"), " ")
        .replace(Regex(" *\n *"), "\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .replace(Regex("(\\d{1,3})([A-ZÁÉÍÓÚÂÊÔÃÕÇ\"“])")) { m ->
            "${m.groupValues[1]} ${m.groupValues[2]}"
        }
        .trim()
}
