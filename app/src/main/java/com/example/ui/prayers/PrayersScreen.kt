package com.example.ui.prayers

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.CatholicPrayersRepository
import com.example.model.CatholicPrayerItem
import com.example.ui.theme.CormorantFontFamily
import kotlinx.coroutines.flow.StateFlow

class PrayersViewModel(application: Application) : AndroidViewModel(application) {
    private val ttsController = LiturgyTtsController(application)
    val ttsState: StateFlow<TtsUiState> = ttsController.state

    fun speakPrayer(prayer: CatholicPrayerItem) {
        ttsController.speakText(prayer.id, prayer.title, "${prayer.title}. ${prayer.text}")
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
private fun artworkForPrayer(prayer: CatholicPrayerItem): Int {
    val key = "${prayer.category} ${prayer.title}".lowercase()
    return when {
        key.contains("maria") || key.contains("ave") || key.contains("salve") || key.contains("angelus") ->
            R.drawable.img_card_marian_1796928326432
        key.contains("josé") || key.contains("jose") || key.contains("família") || key.contains("falecidos") ->
            R.drawable.img_card_joseph_sacred_1796928326148
        key.contains("confiss") || key.contains("contri") || key.contains("penit") ->
            R.drawable.img_hero_confession_1796928327072
        key.contains("noite") || key.contains("manhã") || key.contains("miguel") || key.contains("bento") ->
            R.drawable.img_hero_novena_1796928326692
        key.contains("creio") || key.contains("espírito") || key.contains("trindade") ->
            R.drawable.img_liturgy_banner_1796920010214
        else -> R.drawable.img_prayer_banner_1796920010007
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayersScreen(
    modifier: Modifier = Modifier,
    viewModel: PrayersViewModel = viewModel()
) {
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf("Todas") }
    var searchQuery by remember { mutableStateOf("") }
    var openedPrayer by remember { mutableStateOf<CatholicPrayerItem?>(null) }
    var fontSizeSp by remember { mutableFloatStateOf(19f) }

    val activePrayer = openedPrayer
    if (activePrayer != null) {
        BackHandler {
            viewModel.stopAudio()
            openedPrayer = null
        }
        val heroRes = artworkForPrayer(activePrayer)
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
                            .height(176.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(id = heroRes),
                            contentDescription = activePrayer.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.82f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.52f)
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.stopAudio()
                                        openedPrayer = null
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Voltar",
                                        tint = Color.White
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalIconButton(
                                    onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(15f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Diminuir letra")
                                }
                                FilledTonalIconButton(
                                    onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Aumentar letra")
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = activePrayer.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = activePrayer.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = activePrayer.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF3E7D7)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.speakPrayer(activePrayer) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ouvir oração")
                        }
                        if (ttsState.isPlaying) {
                            OutlinedButton(
                                onClick = { viewModel.stopAudio() },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Parar")
                            }
                        }
                    }
                }

                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = activePrayer.text,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.58f).sp,
                                textAlign = TextAlign.Start,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val filtered = remember(selectedCategory, searchQuery) {
        CatholicPrayersRepository.allPrayers.filter { item ->
            val catOk = selectedCategory == "Todas" || item.category == selectedCategory
            val qOk = searchQuery.isBlank() ||
                item.title.contains(searchQuery.trim(), ignoreCase = true) ||
                item.text.contains(searchQuery.trim(), ignoreCase = true)
            catOk && qOk
        }
    }

    val showCategorizedShowcase = selectedCategory == "Todas" && searchQuery.isBlank()
    val groupedByCategory = remember {
        CatholicPrayersRepository.allPrayers.groupBy { it.category }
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
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Orações",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Reze e ouça as orações tradicionais da Igreja Católica.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar oração") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    CatholicPrayersRepository.categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (showCategorizedShowcase) {
                // 2 banners visuais de destaque no estilo dos cartões ilustrados
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrayerFeatureBannerCard(
                            title = "Orações de Entrega e Contrição",
                            subtitle = "Oferecimento do dia, Oração da Noite e Ato de Contrição",
                            artworkRes = R.drawable.img_hero_confession_1796928327072,
                            gradientColors = listOf(Color(0xFF281912), Color(0xFF4B3022)),
                            onClick = { selectedCategory = "Manhã e Noite" }
                        )
                        PrayerFeatureBannerCard(
                            title = "Orações à Virgem Maria",
                            subtitle = "Ave-Maria, Salve Rainha, Ângelus e Sob a Vossa Proteção",
                            artworkRes = R.drawable.img_card_marian_1796928326432,
                            gradientColors = listOf(Color(0xFFC28C4E), Color(0xFFDAA96E)),
                            onClick = { selectedCategory = "Marianas" }
                        )
                    }
                }

                groupedByCategory.forEach { (categoryName, itemsInCategory) ->
                    item(key = "header_$categoryName") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = categoryName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            TextButton(onClick = { selectedCategory = categoryName }) {
                                Text("Ver todos")
                            }
                        }
                    }

                    item(key = "carousel_$categoryName") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(itemsInCategory, key = { it.id }) { prayer ->
                                val isPlayingThis = ttsState.isPlaying && ttsState.activeReadingId == prayer.id
                                PrayerVisualCarouselCard(
                                    prayer = prayer,
                                    artworkRes = artworkForPrayer(prayer),
                                    isPlaying = isPlayingThis,
                                    onClick = { openedPrayer = prayer },
                                    onToggleAudio = {
                                        if (isPlayingThis) viewModel.stopAudio()
                                        else viewModel.speakPrayer(prayer)
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { prayer ->
                    val isPlayingThis = ttsState.isPlaying && ttsState.activeReadingId == prayer.id
                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isPlayingThis) 5.dp else 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { openedPrayer = prayer }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = artworkForPrayer(prayer)),
                                contentDescription = prayer.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = prayer.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = prayer.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = prayer.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (isPlayingThis) viewModel.stopAudio()
                                    else viewModel.speakPrayer(prayer)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isPlayingThis) "Parar áudio" else "Ouvir oração",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerFeatureBannerCard(
    title: String,
    subtitle: String,
    @DrawableRes artworkRes: Int,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(146.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to gradientColors.first(),
                        0.55f to gradientColors.first().copy(alpha = 0.92f),
                        0.82f to gradientColors.last().copy(alpha = 0.35f),
                        1.0f to Color.Transparent
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 128.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PrayerVisualCarouselCard(
    prayer: CatholicPrayerItem,
    @DrawableRes artworkRes: Int,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onToggleAudio: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isPlaying) 5.dp else 2.dp),
        modifier = Modifier
            .width(166.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            ) {
                Image(
                    painter = painterResource(id = artworkRes),
                    contentDescription = prayer.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isPlaying) "Parar áudio" else "Ouvir oração",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = prayer.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = prayer.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
