package com.example.ui.bible

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.BibleArtworkHelper
import com.example.model.BibleBookInfo
import com.example.model.BibleTestament
import com.example.ui.theme.CormorantFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BibleScreen(
    modifier: Modifier = Modifier,
    viewModel: BibleViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

    val selectedBook = state.selectedBook
    val selectedChapter = state.selectedChapter

    if (selectedBook != null && selectedChapter != null) {
        BackHandler { viewModel.closeChapter() }
        ChapterReaderView(
            book = selectedBook,
            chapter = selectedChapter,
            verses = state.verses,
            isLoading = state.isLoadingChapter,
            errorMessage = state.chapterError,
            isCompleted = state.completedChaptersByBook[selectedBook.abbr]?.contains(selectedChapter) == true,
            isSpeaking = ttsState.isPlaying,
            onBack = { viewModel.closeChapter() },
            onRetry = { viewModel.openChapter(selectedChapter) },
            onSpeak = { viewModel.speakCurrentChapter() },
            onStopAudio = { viewModel.stopAudio() },
            onToggleComplete = { viewModel.toggleChapterCompleted(selectedBook.abbr, selectedChapter) },
            onNextChapter = {
                if (selectedChapter < selectedBook.chapterCount) {
                    viewModel.openChapter(selectedChapter + 1)
                }
            },
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current

    if (selectedBook != null) {
        BackHandler { viewModel.closeBook() }
        val completedSet = state.completedChaptersByBook[selectedBook.abbr].orEmpty()
        val pct = ((completedSet.size.toFloat() / selectedBook.chapterCount.coerceAtLeast(1)) * 100f).roundToInt()
        val headerArt = artworkForBibleBook(selectedBook)
        val headerUrl = state.bookImageUrls[selectedBook.index]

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
                            .height(152.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = headerArt),
                            contentDescription = selectedBook.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!headerUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(headerUrl)
                                    .addHeader("User-Agent", "VigiliaCatholicApp/1.7 (https://vigilia.app; contato@vigilia.app)")
                                    .crossfade(true)
                                    .build(),
                                contentDescription = selectedBook.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.84f))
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
                                onClick = { viewModel.closeBook() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar aos livros",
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
                            Text(
                                text = "${selectedBook.testament.labelPt} • ${completedSet.size}/${selectedBook.chapterCount} capítulos ($pct%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFD98E)
                            )
                            Text(
                                text = selectedBook.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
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
                        progress = { (completedSet.size.toFloat() / selectedBook.chapterCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }

                item {
                    Text(
                        text = "Escolha o capítulo para ler e ouvir:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (ch in 1..selectedBook.chapterCount) {
                            val done = completedSet.contains(ch)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (done) MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .size(width = 56.dp, height = 52.dp)
                                    .clickable { viewModel.openChapter(ch) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$ch",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                                        color = if (done) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val filteredBooks = remember(state.allBooks, state.selectedTestament, state.searchQuery) {
        state.allBooks.filter { book ->
            val matchesTestament = state.selectedTestament == null || book.testament == state.selectedTestament
            val matchesQuery = state.searchQuery.isBlank() ||
                book.name.contains(state.searchQuery.trim(), ignoreCase = true)
            matchesTestament && matchesQuery
        }
    }

    val totalChapters = state.allBooks.sumOf { it.chapterCount }
    val totalDone = state.completedChaptersByBook.values.sumOf { it.size }
    val totalPct = ((totalDone.toFloat() / totalChapters.coerceAtLeast(1)) * 100f).roundToInt()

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(174.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_liturgy_banner_1796920010214),
                        contentDescription = "Bíblia Católica",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xEC251711),
                                    0.64f to Color(0xBA3B2318),
                                    1.0f to Color(0x33000000)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "TRADUÇÃO AVE MARIA • 73 LIVROS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "Bíblia Católica",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Progresso: $totalDone/$totalChapters capítulos ($totalPct%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF3E7D7)
                        )
                        LinearProgressIndicator(
                            progress = { (totalDone.toFloat() / totalChapters.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            color = Color(0xFFFFD98E),
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearch(it) },
                    label = { Text("Buscar livro bíblico") },
                    placeholder = { Text("Ex.: Gênesis, Salmos, Tobias, Mateus...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bible_search_input")
                )
            }

            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.selectedTestament == null,
                        onClick = { viewModel.selectTestament(null) },
                        label = { Text("Todos (73)") }
                    )
                    FilterChip(
                        selected = state.selectedTestament == BibleTestament.OLD,
                        onClick = { viewModel.selectTestament(BibleTestament.OLD) },
                        label = { Text("Antigo Testamento (46)") }
                    )
                    FilterChip(
                        selected = state.selectedTestament == BibleTestament.NEW,
                        onClick = { viewModel.selectTestament(BibleTestament.NEW) },
                        label = { Text("Novo Testamento (27)") }
                    )
                }
            }

            items(filteredBooks, key = { it.abbr }) { book ->
                val doneCount = state.completedChaptersByBook[book.abbr]?.size ?: 0
                val pct = ((doneCount.toFloat() / book.chapterCount.coerceAtLeast(1)) * 100f).roundToInt()
                val coverDrawable = remember(book.index) {
                    artworkForBibleBook(book)
                }
                val remoteArtUrl = state.bookImageUrls[book.index]

                androidx.compose.material3.ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openBook(book) }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                ) {
                                    Image(
                                        painter = painterResource(id = coverDrawable),
                                        contentDescription = book.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (!remoteArtUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(remoteArtUrl)
                                                .addHeader("User-Agent", "VigiliaCatholicApp/1.7 (https://vigilia.app; contato@vigilia.app)")
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = book.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        val tintPalette = listOf(
                                            Color(0xFF4E2A1E), Color(0xFF1F3B2C), Color(0xFF2B2D52),
                                            Color(0xFF5A2E3A), Color(0xFF3E3522), Color(0xFF20404B)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(tintPalette[book.index.mod(tintPalette.size)].copy(alpha = 0.42f))
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.72f))
                                                )
                                            )
                                    )
                                    Text(
                                        text = book.abbr.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = book.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${book.testament.labelPt} • ${book.chapterCount} capítulos",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (pct == 100) MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (pct == 100) MaterialTheme.colorScheme.onTertiaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (doneCount.toFloat() / book.chapterCount.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }
        }
    }
}

@androidx.annotation.DrawableRes
private fun artworkForBibleBook(book: BibleBookInfo): Int {
    return BibleArtworkHelper.fallbackDrawableForBook(book.index)
}

@Composable
private fun ChapterReaderView(
    book: BibleBookInfo,
    chapter: Int,
    verses: List<com.example.data.BibleVerse>,
    isLoading: Boolean,
    errorMessage: String?,
    isCompleted: Boolean,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSpeak: () -> Unit,
    onStopAudio: () -> Unit,
    onToggleComplete: () -> Unit,
    onNextChapter: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar aos capítulos")
                        }
                        Column {
                            Text(
                                text = "${book.name} $chapter",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = book.testament.labelPt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = onSpeak,
                            enabled = verses.isNotEmpty(),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ouvir")
                        }
                        if (isSpeaking) {
                            OutlinedButton(onClick = onStopAudio, modifier = Modifier.height(44.dp)) {
                                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp))
                            Text("Carregando texto bíblico (${book.name} $chapter)...")
                        }
                    }
                }
            } else if (errorMessage != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(onClick = onRetry) {
                                Text("Tentar novamente")
                            }
                        }
                    }
                }
            } else {
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            verses.forEach { verse ->
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        ) {
                                            append("${verse.number}  ")
                                        }
                                        append(verse.text)
                                    },
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onToggleComplete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isCompleted) "Capítulo concluído" else "Marcar capítulo como concluído"
                            )
                        }

                        if (chapter < book.chapterCount) {
                            OutlinedButton(
                                onClick = onNextChapter,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Ir para o capítulo ${chapter + 1}")
                            }
                        }
                    }
                }
            }
        }
    }
}
