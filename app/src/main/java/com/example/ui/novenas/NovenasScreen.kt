package com.example.ui.novenas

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.audio.LiturgyTtsController
import com.example.audio.TtsUiState
import com.example.data.NovenasRepository
import com.example.model.CatholicNovena
import com.example.ui.theme.CormorantFontFamily
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar

class NovenasViewModel(application: Application) : AndroidViewModel(application) {
    private val ttsController = LiturgyTtsController(application)
    val ttsState: StateFlow<TtsUiState> = ttsController.state

    fun speakNovenaDay(novena: CatholicNovena, dayIndex: Int) {
        val day = novena.days.getOrNull(dayIndex) ?: return
        val fullText = buildString {
            append("${novena.title}, dia ${day.dayNumber}: ${day.theme}. ")
            append("${novena.openingPrayer} ")
            append("Palavra de Deus: ${day.scriptureQuote}. ")
            append("${day.reflection} ")
            append("${day.prayer} ")
            append(novena.closingPrayer)
        }
        ttsController.speakText("${novena.id}_${day.dayNumber}", "${novena.title} - Dia ${day.dayNumber}", fullText)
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
private fun artworkForNovena(novena: CatholicNovena): Int {
    val text = "${novena.title} ${novena.subtitle}".lowercase()
    return when {
        text.contains("maria") || text.contains("aparecida") || text.contains("fátima") ||
            text.contains("imaculada") || text.contains("guadalupe") || text.contains("lourdes") ||
            text.contains("nossa senhora") -> R.drawable.img_card_marian_1796928326432
        text.contains("josé") || text.contains("jose") || text.contains("sagrada família") ->
            R.drawable.img_card_joseph_sacred_1796928326148
        text.contains("teresinha") || text.contains("rosas") || text.contains("santa") ->
            R.drawable.img_hero_novena_1796928326692
        text.contains("natal") || text.contains("espírito") || text.contains("pentecostes") ->
            R.drawable.img_prayer_banner_1796920010007
        else -> R.drawable.img_hero_rosary_1796928325850
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovenasScreen(
    initialNovenaId: String? = null,
    modifier: Modifier = Modifier,
    viewModel: NovenasViewModel = viewModel()
) {
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val currentMonth = remember { Calendar.getInstance().get(Calendar.MONTH) + 1 }
    var onlyCurrentMonth by remember { mutableStateOf(false) }
    var activeNovena by remember { mutableStateOf<CatholicNovena?>(null) }
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(initialNovenaId) {
        if (!initialNovenaId.isNullOrBlank()) {
            val found = NovenasRepository.allNovenas.firstOrNull { it.id == initialNovenaId }
            if (found != null) {
                activeNovena = found
                selectedDayIndex = 0
            }
        }
    }

    val novena = activeNovena
    if (novena != null) {
        BackHandler {
            viewModel.stopAudio()
            activeNovena = null
        }

        val day = novena.days.getOrElse(selectedDayIndex) { novena.days.first() }
        val artRes = artworkForNovena(novena)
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
                            painter = painterResource(id = artRes),
                            contentDescription = novena.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.84f))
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
                                    activeNovena = null
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar às novenas",
                                    tint = Color.White
                                )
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
                                    text = "Mês principal: ${novena.monthLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = novena.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                // Seletor dos 9 dias
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        novena.days.forEachIndexed { idx, d ->
                            FilterChip(
                                selected = idx == selectedDayIndex,
                                onClick = { selectedDayIndex = idx },
                                label = { Text("${d.dayNumber}º Dia") }
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.speakNovenaDay(novena, selectedDayIndex) },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ouvir ${day.dayNumber}º dia")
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

                item {
                    val dayArtList = listOf(
                        artRes,
                        R.drawable.img_prayer_banner_1796920010007,
                        R.drawable.img_bible_gospels_1796991055419,
                        R.drawable.img_occasion_rest_1796991055026,
                        R.drawable.img_liturgy_banner_1796920010214
                    )
                    val dayImage = dayArtList[(day.dayNumber - 1).mod(dayArtList.size)]

                    androidx.compose.material3.ElevatedCard(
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
                                painter = painterResource(id = dayImage),
                                contentDescription = "${novena.title} - Dia ${day.dayNumber}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Text(
                                text = "${day.dayNumber}º Dia — ${day.theme}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                )
                            ) {
                                Text(
                                    text = "Referência bíblica: ${day.scriptureQuote}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Text(
                                text = "Oração inicial",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = novena.openingPrayer,
                                fontSize = 17.sp,
                                lineHeight = 27.sp
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Text(
                                text = "Meditação do dia",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = day.reflection,
                                fontSize = 17.sp,
                                lineHeight = 27.sp
                            )

                            Text(
                                text = "Súplica do ${day.dayNumber}º dia",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = day.prayer,
                                fontSize = 17.sp,
                                lineHeight = 27.sp
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Text(
                                text = "Oração final",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = novena.closingPrayer,
                                fontSize = 17.sp,
                                lineHeight = 27.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val featuredNovena = remember(currentMonth) {
        NovenasRepository.getNovenasForMonth(currentMonth).firstOrNull()
            ?: NovenasRepository.allNovenas.first()
    }
    val list = remember(onlyCurrentMonth) {
        if (onlyCurrentMonth) NovenasRepository.getNovenasForMonth(currentMonth)
        else NovenasRepository.allNovenas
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
                        text = "Novenas",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Caminho de 9 dias em oração e escuta com os santos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero banner de Novena em Destaque (estilo visual com arte sacra + gradiente)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            activeNovena = featuredNovena
                            selectedDayIndex = 0
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_novena_1796928326692),
                        contentDescription = featuredNovena.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xEA1D140E),
                                    0.58f to Color(0xBB2C1E14),
                                    1.0f to Color(0x22000000)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.78f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = "DESTAQUE • ${featuredNovena.monthLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = featuredNovena.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = featuredNovena.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF3E7D7),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Button(
                            onClick = {
                                activeNovena = featuredNovena
                                selectedDayIndex = 0
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9C2E2E),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Rezar 9 dias", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Novenas deste mês e do ano",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onlyCurrentMonth,
                        onClick = { onlyCurrentMonth = false },
                        label = { Text("Todas (${NovenasRepository.allNovenas.size})") }
                    )
                    FilterChip(
                        selected = onlyCurrentMonth,
                        onClick = { onlyCurrentMonth = true },
                        label = { Text("Deste mês") }
                    )
                }
            }

            items(list, key = { it.id }) { item ->
                val isThisMonth = item.monthNumber == currentMonth
                OutlinedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (isThisMonth) 1.5.dp else 1.dp,
                        color = if (isThisMonth) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeNovena = item
                            selectedDayIndex = 0
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = artworkForNovena(item)),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isThisMonth) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = if (isThisMonth) "Mês atual • ${item.monthLabel}" else "${item.monthLabel} • 9 dias",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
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
