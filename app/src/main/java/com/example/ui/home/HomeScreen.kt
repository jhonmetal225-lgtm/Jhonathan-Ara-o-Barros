package com.example.ui.home

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.LiturgicalColor
import com.example.model.YouTubeVideoItem
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LiturgicalGreen
import com.example.ui.theme.LiturgicalPurple
import com.example.ui.theme.LiturgicalRed
import com.example.ui.theme.LiturgicalRose
import com.example.ui.theme.LiturgicalWhite
import com.example.ui.theme.LiturgicalWhiteBorder

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDailyPrayer: () -> Unit,
    onOpenRosary: (String) -> Unit,
    onOpenNovena: (String) -> Unit,
    onOpenHomily: () -> Unit,
    onOpenSaint: () -> Unit,
    onOpenConscience: () -> Unit,
    onOpenKidsBible: () -> Unit,
    onOpenOccasionPrayers: () -> Unit,
    onOpenOneMinutePrayer: (Int) -> Unit,
    onOpenConfessionGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var legendSelectedColor by remember { mutableStateOf<LiturgicalColor?>(null) }
    var showCustomizeSheet by remember { mutableStateOf(false) }

    fun openExternalUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    val visibleSections = remember(state.altarSectionOrder, state.hiddenAltarSectionIds) {
        state.altarSectionOrder.filter { it !in state.hiddenAltarSectionIds }
    }
    val todayCandle = state.weekCandles.firstOrNull { it.isToday }
    val todayColor = state.dailyLiturgy?.liturgicalColor ?: todayCandle?.liturgicalColor ?: LiturgicalColor.GREEN

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "altar_header_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isWhite = todayColor == LiturgicalColor.WHITE
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(liturgicalColorToCompose(todayColor))
                                        .then(
                                            if (isWhite) Modifier.border(1.dp, LiturgicalWhiteBorder, CircleShape)
                                            else Modifier
                                        )
                                )
                                Text(
                                    text = "Cor do dia: ${todayColor.labelPt}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = { showCustomizeSheet = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("home_customize_altar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Personalizar Altar",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Personalizar", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            items(visibleSections, key = { it }) { sectionId ->
                when (sectionId) {
                    AltarSectionIds.VELAS -> {
                        val selectedCandleDay = state.weekCandles.firstOrNull { it.dateIso == state.selectedCandleDateIso }
                            ?: state.weekCandles.firstOrNull { it.isToday }

                        ElevatedCard(
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Caminhada Semanal",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = CormorantFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = state.todayFormatted,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${state.completedItemIdsToday.size} hoje",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    state.weekCandles.forEachIndexed { idx, day ->
                                        val isSelected = selectedCandleDay?.dateIso == day.dateIso
                                        val scale by animateFloatAsState(
                                            targetValue = if (isSelected) 1.08f else 1f,
                                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 450f),
                                            label = "candle_select_scale"
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                                        day.isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                    } else Modifier
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewModel.selectCandleDay(day.dateIso)
                                                }
                                                .padding(vertical = 8.dp)
                                                .testTag("home_candle_${day.dayShortLabel.lowercase()}")
                                        ) {
                                            Text(
                                                text = day.dayShortLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (day.isToday || isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = scale
                                                    scaleY = scale
                                                }
                                            ) {
                                                VigilCandleGlyph(
                                                    isLit = day.isLit,
                                                    liturgicalColor = day.liturgicalColor,
                                                    phaseOffset = idx * 0.85f,
                                                    width = 34.dp,
                                                    height = 54.dp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${day.completedCount}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (day.isLit) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                selectedCandleDay?.let { selDay ->
                                    val isWhite = selDay.liturgicalColor == LiturgicalColor.WHITE
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                                    tonalElevation = 1.dp
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                    ) {
                                                        VigilCandleGlyph(
                                                            isLit = selDay.isLit,
                                                            liturgicalColor = selDay.liturgicalColor,
                                                            phaseOffset = 0.2f,
                                                            width = 50.dp,
                                                            height = 72.dp
                                                        )
                                                    }
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "${selDay.dateFormatted} • ${selDay.celebrationName}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = if (selDay.isLit) {
                                                            "Vela acesa com parafina viva (${selDay.completedCount} prática(s))"
                                                        } else if (selDay.isToday) {
                                                            "Toque em uma prática abaixo para acender a vela de hoje"
                                                        } else {
                                                            "Vela apagada (nenhuma prática registrada)"
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = liturgicalColorToCompose(selDay.liturgicalColor),
                                                        border = if (isWhite) BorderStroke(1.dp, LiturgicalWhiteBorder) else null
                                                    ) {
                                                        Text(
                                                            text = selDay.liturgicalColor.labelPt,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isWhite) Color(0xFF1F1A17) else Color.White,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            if (selDay.isToday) {
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    val quickItems = listOf(
                                                        HomeActionIds.ORACAO_DIARIA to "Oração",
                                                        HomeActionIds.TERCO_DIA to "Terço",
                                                        HomeActionIds.HOMILIA_DIA to "Homilia",
                                                        HomeActionIds.SANTO_DIA to "Santo",
                                                        HomeActionIds.NOVENA_MES to "Novena"
                                                    )
                                                    quickItems.forEach { (id, label) ->
                                                        val done = state.completedItemIdsToday.contains(id)
                                                        FilterChip(
                                                            selected = done,
                                                            onClick = {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                viewModel.toggleItemCompletion(id)
                                                            },
                                                            label = { Text(label) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AltarSectionIds.ORACAO_DIARIA -> {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            HeroDevotionBannerCard(
                                overline = "ORAÇÃO DIÁRIA • ${state.dailyPrayer.liturgicalTheme.uppercase()}",
                                title = state.dailyPrayer.title,
                                subtitle = "Sinal da Cruz • Oração longa (4 parágrafos) • Pai-Nosso e Ave-Maria",
                                ctaLabel = "Rezar agora",
                                artworkRes = R.drawable.img_prayer_banner_1796920010007,
                                isCompleted = state.completedItemIdsToday.contains(HomeActionIds.ORACAO_DIARIA),
                                onCardClick = onOpenDailyPrayer,
                                onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.ORACAO_DIARIA) },
                                testTag = "home_card_daily_prayer"
                            )
                        }
                    }

                    AltarSectionIds.TERCO_DIA -> {
                        val isDone = state.completedItemIdsToday.contains(HomeActionIds.TERCO_DIA)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(186.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onOpenRosary(state.todayRosary.id) }
                                .testTag("home_card_daily_rosary")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_rosary_1796928325850),
                                contentDescription = state.todayRosary.title,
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
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                OverlayCompletionBadge(
                                    isCompleted = isDone,
                                    onClick = { viewModel.toggleItemCompletion(HomeActionIds.TERCO_DIA) }
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(0.84f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "TERÇO MARIANO DO DIA",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFD98E)
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Headphones,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD98E),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = state.todayRosary.title,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = CormorantFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${state.todayRosary.daysLabel} • Áudio completo ou vídeo TV Aparecida",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE7DACB),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                                                    .size(15.dp)
                                                    .clip(CircleShape)
                                                    .border(1.4.dp, Color(0xFFD6B98C), CircleShape)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onOpenRosary(state.todayRosary.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF9C2E2E),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(999.dp),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("Rezar", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    AltarSectionIds.ORACAO_UM_MINUTO -> {
                        val cards = state.quickPrayerCards.ifEmpty { listOf(state.oneMinutePrayer) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Orações Rápidas",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = CormorantFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Prece diária de 1 minuto e meditação de 3 minutos com vídeo relacionado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            cards.forEach { item ->
                                val slotDone = state.completedItemIdsToday.contains(viewModel.quickPrayerActionId(item.slotIndex)) ||
                                    (item.slotIndex == 0 && state.completedItemIdsToday.contains(HomeActionIds.ORACAO_UM_MINUTO))
                                val matchedVideo = state.quickPrayerVideos[item.slotIndex]
                                val isSlotLoading = state.loadingQuickPrayerSlots.contains(item.slotIndex)
                                val cardLabel = if (item.durationMinutes >= 3) {
                                    "ORAÇÃO EM 3 MINUTOS"
                                } else {
                                    "ORAÇÃO EM 1 MINUTO"
                                }
                                val cardTag = if (item.slotIndex == 0) "home_card_one_minute" else "home_card_quick_prayer_${item.slotIndex}"

                                ElevatedCard(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenOneMinutePrayer(item.slotIndex) }
                                        .testTag(cardTag)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (item.durationMinutes >= 3) {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                },
                                                modifier = Modifier.size(52.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Timer,
                                                        contentDescription = null,
                                                        tint = if (item.durationMinutes >= 3) {
                                                            MaterialTheme.colorScheme.secondary
                                                        } else {
                                                            MaterialTheme.colorScheme.primary
                                                        },
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = "${item.durationMinutes} min",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (item.durationMinutes >= 3) {
                                                            MaterialTheme.colorScheme.onSecondaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.onPrimaryContainer
                                                        }
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = cardLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (item.durationMinutes >= 3) {
                                                        MaterialTheme.colorScheme.secondary
                                                    } else {
                                                        MaterialTheme.colorScheme.primary
                                                    }
                                                )
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = CormorantFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "${item.verseReference} • ${item.prayerText.replace("\n\n", " ")}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            CompletionToggleIcon(
                                                isCompleted = slotDone,
                                                onClick = { viewModel.toggleQuickPrayerCompletion(item.slotIndex) }
                                            )
                                        }

                                        if (matchedVideo != null) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.markQuickPrayerCompletedIfNotYet(item.slotIndex)
                                                        openExternalUrl(matchedVideo.watchUrl)
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 76.dp, height = 46.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(Color(0xFF211612)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Image(
                                                            painter = painterResource(id = R.drawable.img_prayer_banner_1796920010007),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        if (!matchedVideo.thumbnailUrl.isNullOrBlank()) {
                                                            AsyncImage(
                                                                model = ImageRequest.Builder(context)
                                                                    .data(matchedVideo.thumbnailUrl)
                                                                    .addHeader(
                                                                        "User-Agent",
                                                                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0.0.0 Safari/537.36"
                                                                    )
                                                                    .crossfade(true)
                                                                    .build(),
                                                                contentDescription = matchedVideo.title,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        }
                                                        Icon(
                                                            imageVector = Icons.Filled.PlayCircleFilled,
                                                            contentDescription = "Assistir vídeo no YouTube",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "Vídeo ~${item.durationMinutes} min • ${matchedVideo.durationBadge}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(
                                                            text = matchedVideo.title,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        } else if (isSlotLoading) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                                Text(
                                                    text = "Buscando vídeo católico de ${item.durationMinutes} min relacionado...",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AltarSectionIds.SANTO_DIA -> {
                        val saint = state.saintOfDay
                        val isDone = state.completedItemIdsToday.contains(HomeActionIds.SANTO_DIA)
                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF241914)),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenSaint() }
                                .testTag("home_card_saint")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(116.dp)
                                        .fillMaxHeight()
                                ) {
                                    if (!saint?.imageUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = saint?.imageUrl,
                                            contentDescription = saint?.name ?: "Santo do dia",
                                            contentScale = ContentScale.Crop,
                                            error = painterResource(id = R.drawable.img_card_joseph_sacred_1796928326148),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_card_joseph_sacred_1796928326148),
                                            contentDescription = "Santo do dia",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "SANTO DO DIA",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE7B657)
                                        )
                                        OverlayCompletionBadge(
                                            isCompleted = isDone,
                                            onClick = { viewModel.toggleItemCompletion(HomeActionIds.SANTO_DIA) }
                                        )
                                    }
                                    Text(
                                        text = saint?.name ?: "Carregando santo do dia...",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = CormorantFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = saint?.bioTitle ?: "História, foto e oração católica",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE5D7C6),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFE7B657).copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, Color(0xFFE7B657).copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "Ler história e oração ›",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFFFFE0A3),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AltarSectionIds.HOMILIA_DIA -> {
                        val gospel = state.dailyLiturgy?.readings?.lastOrNull()
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            HeroDevotionBannerCard(
                                overline = gospel?.let { "HOMILIA DO DIA • ${it.reference.uppercase()}" } ?: "HOMILIA DO DIA",
                                title = gospel?.title?.ifBlank { "Evangelho e Reflexão de Hoje" } ?: "Evangelho e Reflexão de Hoje",
                                subtitle = "Leia o Evangelho completo, medite a reflexão e assista 3 homilias em vídeo.",
                                ctaLabel = "Meditar",
                                artworkRes = R.drawable.img_liturgy_banner_1796920010214,
                                isCompleted = state.completedItemIdsToday.contains(HomeActionIds.HOMILIA_DIA),
                                onCardClick = onOpenHomily,
                                onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.HOMILIA_DIA) },
                                testTag = "home_card_homily"
                            )
                        }
                    }

                    AltarSectionIds.PRATICAS_GRID -> {
                        val mainNovena = state.monthNovenas.firstOrNull()
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Práticas & Formação",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VisualPracticeGridCard(
                                    title = "Novena de ${state.currentMonthName}",
                                    subtitle = mainNovena?.title ?: "Novenas deste mês",
                                    badge = "9 dias",
                                    artworkRes = R.drawable.img_hero_novena_1796928326692,
                                    isCompleted = state.completedItemIdsToday.contains(HomeActionIds.NOVENA_MES),
                                    onClick = { if (mainNovena != null) onOpenNovena(mainNovena.id) },
                                    onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.NOVENA_MES) },
                                    testTag = "home_card_month_novena",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                VisualPracticeGridCard(
                                    title = "Exame de Consciência",
                                    subtitle = "Venial ou mortal pelo Catecismo",
                                    badge = "Confissão",
                                    artworkRes = R.drawable.img_hero_confession_1796928327072,
                                    isCompleted = state.completedItemIdsToday.contains(HomeActionIds.EXAME_CONSCIENCIA),
                                    onClick = onOpenConscience,
                                    onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.EXAME_CONSCIENCIA) },
                                    testTag = "home_card_conscience",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }

                            VisualPracticeGridCard(
                                title = "Bíblia Infantil 3D",
                                subtitle = "${state.kidsBibleStories.size} vídeos em animação 3D",
                                badge = "3D",
                                artworkRes = R.drawable.img_kids_bible_banner_1796922269181,
                                isCompleted = state.completedItemIdsToday.contains(HomeActionIds.BIBLIA_INFANTIL),
                                onClick = onOpenKidsBible,
                                onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.BIBLIA_INFANTIL) },
                                testTag = "home_card_kids_bible",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    AltarSectionIds.ORACOES_OCASIAO -> {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            HeroDevotionBannerCard(
                                overline = "VIDA COTIDIANA",
                                title = "Orações por Ocasião",
                                subtitle = "Viagens • Refeições • Descanso • Provas • Momentos de Preocupação",
                                ctaLabel = "Escolher ocasião",
                                artworkRes = R.drawable.img_occasion_travel_1796991052343,
                                isCompleted = state.completedItemIdsToday.contains(HomeActionIds.ORACOES_OCASIAO),
                                onCardClick = onOpenOccasionPrayers,
                                onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.ORACOES_OCASIAO) },
                                testTag = "home_card_occasion_prayers"
                            )
                        }
                    }

                    AltarSectionIds.GUIA_CONFISSAO -> {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            HeroDevotionBannerCard(
                                overline = "SACRAMENTO DA RECONCILIAÇÃO",
                                title = "Guia Prático da Confissão",
                                subtitle = "O que fazer ao chegar, como começar e o sentido de cumprir a penitência",
                                ctaLabel = "Ver guia passo a passo",
                                artworkRes = R.drawable.img_confession_guide_1796991054099,
                                isCompleted = state.completedItemIdsToday.contains(HomeActionIds.GUIA_CONFISSAO),
                                onCardClick = onOpenConfessionGuide,
                                onToggleComplete = { viewModel.toggleItemCompletion(HomeActionIds.GUIA_CONFISSAO) },
                                testTag = "home_card_confession_guide"
                            )
                        }
                    }

                    AltarSectionIds.VIDEOS_DIA -> {
                        val isDone = state.completedItemIdsToday.contains(HomeActionIds.VIDEOS_DIA)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Vídeos do Dia",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = CormorantFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "3 vídeos católicos (~3 min, ~5 min e ~10 min)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                CompletionToggleIcon(
                                    isCompleted = isDone,
                                    onClick = { viewModel.toggleItemCompletion(HomeActionIds.VIDEOS_DIA) }
                                )
                            }

                            if (state.isLoadingVideos) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text("Selecionando os 3 vídeos católicos de hoje...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.dailyVideos, key = { it.watchUrl }) { video ->
                                        DailyVideoCarouselCard(
                                            video = video,
                                            onClick = {
                                                viewModel.markCompletedIfNotYet(HomeActionIds.VIDEOS_DIA)
                                                openExternalUrl(video.watchUrl)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AltarSectionIds.CALENDARIO -> {
                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = "Calendário Litúrgico",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = CormorantFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Text(
                                                text = state.calendarMonthYearLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { viewModel.shiftCalendarMonth(-1) }) {
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mês anterior")
                                        }
                                        IconButton(onClick = { viewModel.shiftCalendarMonth(1) }) {
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Próximo mês")
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    state.calendarDays.forEach { calDay ->
                                        val isSelected = state.selectedCalendarDay?.dateIso == calDay.dateIso
                                        val dotColor = liturgicalColorToCompose(calDay.color)
                                        val isWhite = calDay.color == LiturgicalColor.WHITE

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                calDay.isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            },
                                            border = if (calDay.isToday || isSelected) {
                                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                            } else null,
                                            modifier = Modifier
                                                .size(width = 44.dp, height = 46.dp)
                                                .clickable {
                                                    legendSelectedColor = null
                                                    viewModel.selectCalendarDay(calDay)
                                                }
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "${calDay.dayOfMonth}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (calDay.isSunday || calDay.isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                        .then(
                                                            if (isWhite) Modifier.border(1.dp, LiturgicalWhiteBorder, CircleShape)
                                                            else Modifier
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }

                                state.selectedCalendarDay?.let { sel ->
                                    val isWhite = sel.color == LiturgicalColor.WHITE
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(liturgicalColorToCompose(sel.color))
                                                .then(
                                                    if (isWhite) Modifier.border(1.dp, LiturgicalWhiteBorder, CircleShape)
                                                    else Modifier
                                                )
                                        )
                                        Column {
                                            Text(
                                                text = "Dia ${sel.dayOfMonth} • Cor litúrgica: ${sel.color.labelPt}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = sel.celebrationName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                val activeMeaningColor = legendSelectedColor ?: state.selectedCalendarDay?.color ?: LiturgicalColor.GREEN
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LiturgicalColor.entries.forEach { c ->
                                        val isWhite = c == LiturgicalColor.WHITE
                                        val isActive = c == activeMeaningColor
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isActive) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            },
                                            border = if (isActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable { legendSelectedColor = c }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(liturgicalColorToCompose(c))
                                                        .then(
                                                            if (isWhite) Modifier.border(0.9.dp, LiturgicalWhiteBorder, CircleShape)
                                                            else Modifier
                                                        )
                                                )
                                                Text(
                                                    text = c.labelPt,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                AnimatedContent(
                                    targetState = activeMeaningColor,
                                    label = "liturgical_color_meaning"
                                ) { color ->
                                    val isWhite = color == LiturgicalColor.WHITE
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 3.dp)
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(liturgicalColorToCompose(color))
                                                    .then(
                                                        if (isWhite) Modifier.border(1.dp, LiturgicalWhiteBorder, CircleShape)
                                                        else Modifier
                                                    )
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "Significado do ${color.labelPt}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = color.meaningPt,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "altar_bottom_spacer") {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showCustomizeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Personalizar Altar",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Escolha quais cartões aparecem e ajuste a ordem ideal para você.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { viewModel.resetAltarCustomization() }) {
                        Text("Restaurar")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                state.altarSectionOrder.forEachIndexed { index, id ->
                    val isVisible = id !in state.hiddenAltarSectionIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isVisible) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.moveAltarSectionUp(id) },
                                enabled = index > 0,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Subir cartão")
                            }
                            IconButton(
                                onClick = { viewModel.moveAltarSectionDown(id) },
                                enabled = index < state.altarSectionOrder.lastIndex,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Descer cartão")
                            }
                            Text(
                                text = AltarSectionIds.labelFor(id),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isVisible) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isVisible) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = isVisible,
                                onCheckedChange = { viewModel.toggleAltarSectionVisibility(id) },
                                modifier = Modifier.testTag("altar_toggle_$id")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroDevotionBannerCard(
    overline: String,
    title: String,
    subtitle: String,
    ctaLabel: String,
    @DrawableRes artworkRes: Int,
    isCompleted: Boolean,
    onCardClick: () -> Unit,
    onToggleComplete: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCardClick)
            .testTag(testTag)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xEC21140E),
                        0.60f to Color(0xBC321E15),
                        1.0f to Color(0x2A000000)
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            OverlayCompletionBadge(
                isCompleted = isCompleted,
                onClick = onToggleComplete
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
                .fillMaxWidth(0.84f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = overline,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD98E),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = CormorantFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF1E3D2),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onCardClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9C2E2E),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(ctaLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun VisualPracticeGridCard(
    title: String,
    subtitle: String,
    badge: String,
    @DrawableRes artworkRes: Int,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isCompleted) 4.dp else 2.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
            ) {
                Image(
                    painter = painterResource(id = artworkRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFE0A3),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    OverlayCompletionBadge(
                        isCompleted = isCompleted,
                        onClick = onToggleComplete
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DailyVideoCarouselCard(
    video: YouTubeVideoItem,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(246.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .background(Color(0xFF1F1612)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_liturgy_banner_1796920010214),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (!video.thumbnailUrl.isNullOrBlank()) {
                    val thumbContext = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(thumbContext)
                            .data(video.thumbnailUrl)
                            .addHeader(
                                "User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0.0.0 Safari/537.36"
                            )
                            .crossfade(true)
                            .build(),
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC9B2C2C),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircleFilled,
                            contentDescription = "Assistir vídeo",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = video.durationBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = video.channelName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OverlayCompletionBadge(
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (isCompleted) LiturgicalGreen.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.48f),
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (isCompleted) "Desmarcar concluído" else "Marcar como concluído",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CompletionToggleIcon(
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = if (isCompleted) "Desmarcar concluído" else "Marcar como concluído",
            tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun YouTubeVideoRow(
    video: YouTubeVideoItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 114.dp, height = 68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF211612)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_liturgy_banner_1796920010214),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (!video.thumbnailUrl.isNullOrBlank()) {
                    val rowContext = LocalContext.current
                    AsyncImage(
                        model = ImageRequest.Builder(rowContext)
                            .data(video.thumbnailUrl)
                            .addHeader(
                                "User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0.0.0 Safari/537.36"
                            )
                            .crossfade(true)
                            .build(),
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.22f))
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC9B2C2C),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircleFilled,
                            contentDescription = "Assistir vídeo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = video.durationBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.channelName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VigilCandleGlyph(
    isLit: Boolean,
    liturgicalColor: LiturgicalColor,
    phaseOffset: Float,
    width: Dp = 34.dp,
    height: Dp = 52.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "candle_3d_flame")
    val sway by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1280, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_sway"
    )
    val flickerPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 860, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_pulse"
    )
    val sparkProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spark_rise"
    )

    val phaseShift = kotlin.math.sin((sway * 1.45f + phaseOffset).toDouble()).toFloat()
    val secondaryShift = kotlin.math.cos((sway * 2.1f + phaseOffset).toDouble()).toFloat()

    val baseColor = when (liturgicalColor) {
        LiturgicalColor.GREEN -> LiturgicalGreen
        LiturgicalColor.WHITE -> Color(0xFFFDFBF6)
        LiturgicalColor.PURPLE -> LiturgicalPurple
        LiturgicalColor.RED -> LiturgicalRed
        LiturgicalColor.ROSE -> LiturgicalRose
    }
    val effectiveWax = if (isLit) baseColor else lerp(baseColor, Color(0xFF9C948A), 0.38f)
    val waxHighlight = lerp(effectiveWax, Color.White, if (liturgicalColor == LiturgicalColor.WHITE) 0.72f else 0.48f)
    val waxMid = effectiveWax
    val waxShadow = lerp(effectiveWax, Color(0xFF1A1410), if (liturgicalColor == LiturgicalColor.WHITE) 0.16f else 0.36f)
    val waxRimBounce = lerp(effectiveWax, Color.White, 0.14f)

    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val pillarLeft = w * 0.25f
        val pillarRight = w * 0.75f
        val pillarW = pillarRight - pillarLeft
        val pillarTop = h * 0.42f
        val pillarBottom = h * 0.85f
        val ellipseH = h * 0.082f

        // 1. Sombra projetada suave sob o castiçal 3D
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = if (isLit) 0.34f else 0.24f), Color.Transparent),
                center = Offset(cx, h * 0.945f),
                radius = w * 0.46f
            ),
            topLeft = Offset(w * 0.08f, h * 0.90f),
            size = Size(w * 0.84f, h * 0.10f)
        )

        // 2. Halo volumétrico e brilho de luz atrás da chama
        if (isLit) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE082).copy(alpha = 0.52f * flickerPulse),
                        Color(0xFFFF8F00).copy(alpha = 0.22f * flickerPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx + phaseShift * w * 0.04f, h * 0.25f),
                    radius = w * 0.56f * flickerPulse
                ),
                radius = w * 0.56f * flickerPulse,
                center = Offset(cx + phaseShift * w * 0.04f, h * 0.25f)
            )
        }

        // 3. Base metálica 3D (Castiçal em latão dourado)
        val brassBrush = Brush.horizontalGradient(
            0.0f to Color(0xFF6B4B19),
            0.28f to Color(0xFFD6A345),
            0.44f to Color(0xFFFFEFA8),
            0.72f to Color(0xFFB37E26),
            1.0f to Color(0xFF533912),
            startX = w * 0.16f,
            endX = w * 0.84f
        )
        drawOval(
            brush = brassBrush,
            topLeft = Offset(w * 0.16f, h * 0.855f),
            size = Size(w * 0.68f, h * 0.10f)
        )
        drawOval(
            color = Color(0xFFFFECB3).copy(alpha = 0.55f),
            topLeft = Offset(w * 0.20f, h * 0.838f),
            size = Size(w * 0.60f, h * 0.065f)
        )
        drawOval(
            brush = brassBrush,
            topLeft = Offset(w * 0.21f, h * 0.822f),
            size = Size(w * 0.58f, h * 0.065f)
        )

        // 4. Corpo cilíndrico 3D da vela (cera sombreada + curva inferior elíptica)
        val cylinderBrush = Brush.horizontalGradient(
            0.0f to lerp(waxShadow, waxMid, 0.25f),
            0.26f to waxHighlight,
            0.52f to waxMid,
            0.84f to waxShadow,
            1.0f to waxRimBounce,
            startX = pillarLeft,
            endX = pillarRight
        )
        val bodyPath = Path().apply {
            moveTo(pillarLeft, pillarTop)
            lineTo(pillarLeft, pillarBottom)
            cubicTo(
                pillarLeft, pillarBottom + ellipseH * 0.72f,
                pillarRight, pillarBottom + ellipseH * 0.72f,
                pillarRight, pillarBottom
            )
            lineTo(pillarRight, pillarTop)
            close()
        }
        drawPath(bodyPath, brush = cylinderBrush)

        // Subsurface glow (luz atravessando a cera de cima para baixo quando acesa)
        if (isLit) {
            val subsurfacePath = Path().apply {
                moveTo(pillarLeft, pillarTop)
                lineTo(pillarLeft, pillarTop + (pillarBottom - pillarTop) * 0.45f)
                lineTo(pillarRight, pillarTop + (pillarBottom - pillarTop) * 0.45f)
                lineTo(pillarRight, pillarTop)
                close()
            }
            drawPath(
                path = subsurfacePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFCC4D).copy(alpha = 0.50f * flickerPulse),
                        Color(0xFFFF8F00).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    startY = pillarTop,
                    endY = pillarTop + (pillarBottom - pillarTop) * 0.45f
                )
            )
        }

        // Contorno sutil no branco litúrgico para destacar no cartão claro
        drawPath(
            path = bodyPath,
            color = if (liturgicalColor == LiturgicalColor.WHITE) {
                LiturgicalWhiteBorder.copy(alpha = 0.65f)
            } else {
                Color.Black.copy(alpha = 0.16f)
            },
            style = Stroke(width = 1.2f)
        )

        // Faixa dourada curva acompanhando o volume 3D do cilindro
        val bandTop = pillarTop + (pillarBottom - pillarTop) * 0.22f
        val bandHeight = (pillarBottom - pillarTop) * 0.11f
        val bandCurve = ellipseH * 0.36f
        val goldBandPath = Path().apply {
            moveTo(pillarLeft, bandTop)
            quadraticTo(cx, bandTop + bandCurve, pillarRight, bandTop)
            lineTo(pillarRight, bandTop + bandHeight)
            quadraticTo(cx, bandTop + bandHeight + bandCurve, pillarLeft, bandTop + bandHeight)
            close()
        }
        drawPath(
            path = goldBandPath,
            brush = Brush.horizontalGradient(
                0.0f to Color(0xFF9E7522),
                0.30f to Color(0xFFFFF0A8),
                0.65f to Color(0xFFD4A43E),
                1.0f to Color(0xFF835E18),
                startX = pillarLeft,
                endX = pillarRight
            ),
            alpha = if (isLit) 0.92f else 0.55f
        )

        // Gotas realistas de parafina 3D escorrendo pela lateral quando a vela está acesa
        val specColor = Color.White.copy(alpha = if (liturgicalColor == LiturgicalColor.WHITE) 0.95f else 0.72f)
        val dripShade = lerp(waxMid, waxShadow, 0.42f)

        // Colar de parafina aquecida e derretida na borda superior
        if (isLit) {
            val collarPath = Path().apply {
                moveTo(pillarLeft, pillarTop)
                quadraticTo(
                    pillarLeft - pillarW * 0.04f,
                    pillarTop + ellipseH * 0.55f,
                    pillarLeft + pillarW * 0.14f,
                    pillarTop + ellipseH * 0.72f
                )
                quadraticTo(cx, pillarTop + ellipseH * 0.92f, pillarRight - pillarW * 0.12f, pillarTop + ellipseH * 0.68f)
                quadraticTo(
                    pillarRight + pillarW * 0.04f,
                    pillarTop + ellipseH * 0.50f,
                    pillarRight,
                    pillarTop
                )
                close()
            }
            drawPath(
                path = collarPath,
                brush = Brush.verticalGradient(
                    colors = listOf(waxHighlight, waxMid.copy(alpha = 0.85f)),
                    startY = pillarTop,
                    endY = pillarTop + ellipseH
                )
            )

            // Gota esquerda escorrendo fora da silhueta lateral + sombra projetada + brilho especular
            val dripPulse = (flickerPulse - 0.88f) * 0.45f
            val leftDripLen = ellipseH * (2.8f + dripPulse)
            val leftEdgeDrip = Path().apply {
                moveTo(pillarLeft, pillarTop + ellipseH * 0.15f)
                cubicTo(
                    pillarLeft - pillarW * 0.11f, pillarTop + ellipseH * 0.9f,
                    pillarLeft - pillarW * 0.09f, pillarTop + leftDripLen * 0.86f,
                    pillarLeft + pillarW * 0.01f, pillarTop + leftDripLen
                )
                cubicTo(
                    pillarLeft + pillarW * 0.08f, pillarTop + leftDripLen * 0.92f,
                    pillarLeft + pillarW * 0.06f, pillarTop + ellipseH * 1.1f,
                    pillarLeft + pillarW * 0.09f, pillarTop + ellipseH * 0.48f
                )
                close()
            }
            drawPath(leftEdgeDrip, color = lerp(waxHighlight, Color(0xFFFFE6A8), 0.25f))
            drawOval(
                color = specColor,
                topLeft = Offset(pillarLeft - pillarW * 0.03f, pillarTop + leftDripLen * 0.68f),
                size = Size(pillarW * 0.045f, ellipseH * 0.42f)
            )

            // Fio frontal principal de parafina derretida com bulbo na ponta
            val frontDripLen = ellipseH * (3.35f + dripPulse * 0.7f)
            val frontDripShadow = Path().apply {
                moveTo(pillarLeft + pillarW * 0.18f, pillarTop + ellipseH * 0.48f)
                lineTo(pillarLeft + pillarW * 0.31f, pillarTop + ellipseH * 0.56f)
                lineTo(pillarLeft + pillarW * 0.33f, pillarTop + frontDripLen)
                cubicTo(
                    pillarLeft + pillarW * 0.34f, pillarTop + frontDripLen + ellipseH * 0.65f,
                    pillarLeft + pillarW * 0.17f, pillarTop + frontDripLen + ellipseH * 0.65f,
                    pillarLeft + pillarW * 0.18f, pillarTop + frontDripLen
                )
                close()
            }
            drawPath(frontDripShadow, color = dripShade.copy(alpha = 0.55f))

            val frontDrip = Path().apply {
                moveTo(pillarLeft + pillarW * 0.17f, pillarTop + ellipseH * 0.42f)
                lineTo(pillarLeft + pillarW * 0.29f, pillarTop + ellipseH * 0.48f)
                lineTo(pillarLeft + pillarW * 0.30f, pillarTop + frontDripLen * 0.94f)
                cubicTo(
                    pillarLeft + pillarW * 0.32f, pillarTop + frontDripLen + ellipseH * 0.52f,
                    pillarLeft + pillarW * 0.15f, pillarTop + frontDripLen + ellipseH * 0.52f,
                    pillarLeft + pillarW * 0.17f, pillarTop + frontDripLen * 0.94f
                )
                close()
            }
            drawPath(frontDrip, color = lerp(waxHighlight, Color(0xFFFFECB3), 0.22f))
            drawOval(
                color = specColor,
                topLeft = Offset(pillarLeft + pillarW * 0.20f, pillarTop + frontDripLen * 0.76f),
                size = Size(pillarW * 0.055f, ellipseH * 0.52f)
            )

            // Gota direita escorrendo pela lateral oposta
            val rightDripLen = ellipseH * (2.25f + dripPulse * 0.5f)
            val rightDrip = Path().apply {
                moveTo(pillarRight - pillarW * 0.11f, pillarTop + ellipseH * 0.42f)
                lineTo(pillarRight + pillarW * 0.02f, pillarTop + ellipseH * 0.20f)
                cubicTo(
                    pillarRight + pillarW * 0.08f, pillarTop + rightDripLen * 0.72f,
                    pillarRight + pillarW * 0.05f, pillarTop + rightDripLen + ellipseH * 0.28f,
                    pillarRight - pillarW * 0.05f, pillarTop + rightDripLen
                )
                cubicTo(
                    pillarRight - pillarW * 0.12f, pillarTop + rightDripLen * 0.76f,
                    pillarRight - pillarW * 0.09f, pillarTop + ellipseH * 0.95f,
                    pillarRight - pillarW * 0.11f, pillarTop + ellipseH * 0.42f
                )
                close()
            }
            drawPath(rightDrip, color = lerp(waxMid, waxHighlight, 0.35f))
            drawOval(
                color = specColor.copy(alpha = 0.6f),
                topLeft = Offset(pillarRight - pillarW * 0.02f, pillarTop + rightDripLen * 0.62f),
                size = Size(pillarW * 0.04f, ellipseH * 0.36f)
            )
        } else {
            val smallDrip = Path().apply {
                moveTo(pillarLeft + pillarW * 0.18f, pillarTop + ellipseH * 0.36f)
                lineTo(pillarLeft + pillarW * 0.26f, pillarTop + ellipseH * 0.40f)
                lineTo(pillarLeft + pillarW * 0.26f, pillarTop + ellipseH * 1.45f)
                quadraticTo(
                    pillarLeft + pillarW * 0.22f,
                    pillarTop + ellipseH * 1.78f,
                    pillarLeft + pillarW * 0.18f,
                    pillarTop + ellipseH * 1.38f
                )
                close()
            }
            drawPath(smallDrip, color = dripShade.copy(alpha = 0.65f))
        }

        // 5. Topo elíptico 3D e cavidade da cera derretida
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(waxHighlight, waxMid),
                startY = pillarTop - ellipseH * 0.55f,
                endY = pillarTop + ellipseH * 0.55f
            ),
            topLeft = Offset(pillarLeft, pillarTop - ellipseH * 0.52f),
            size = Size(pillarW, ellipseH)
        )
        drawOval(
            color = if (liturgicalColor == LiturgicalColor.WHITE) {
                LiturgicalWhiteBorder.copy(alpha = 0.7f)
            } else {
                waxHighlight.copy(alpha = 0.6f)
            },
            topLeft = Offset(pillarLeft, pillarTop - ellipseH * 0.52f),
            size = Size(pillarW, ellipseH),
            style = Stroke(width = 1.1f)
        )
        // Piscina interna de cera derretida
        drawOval(
            brush = Brush.radialGradient(
                colors = if (isLit) {
                    listOf(Color(0xFFFFD54F), Color(0xFFFF9800).copy(alpha = 0.75f), waxShadow.copy(alpha = 0.7f))
                } else {
                    listOf(waxShadow.copy(alpha = 0.55f), waxMid)
                },
                center = Offset(cx, pillarTop),
                radius = pillarW * 0.36f
            ),
            topLeft = Offset(pillarLeft + pillarW * 0.16f, pillarTop - ellipseH * 0.28f),
            size = Size(pillarW * 0.68f, ellipseH * 0.56f)
        )

        // 6. Pavio curvo 3D
        val wickTopY = pillarTop - h * 0.065f
        val wickPath = Path().apply {
            moveTo(cx, pillarTop)
            quadraticTo(cx + w * 0.025f, pillarTop - h * 0.035f, cx, wickTopY)
        }
        drawPath(
            path = wickPath,
            color = if (isLit) Color(0xFF2D211B) else Color(0xFF6B5E53),
            style = Stroke(width = w * 0.048f, cap = StrokeCap.Round)
        )

        // 7. Chama 3D multicamadas com balanço orgânico e centelha subindo
        if (isLit) {
            val flameBaseY = wickTopY + h * 0.015f
            val tipX = cx + phaseShift * (w * 0.09f)
            val tipY = h * (0.04f + (1.15f - flickerPulse) * 0.05f)
            val flameMidY = (tipY + flameBaseY) * 0.54f
            val flameHalfW = w * 0.19f * (0.94f + (flickerPulse - 1f) * 0.45f)

            // Camada externa (âmbar alaranjado)
            val outerFlame = Path().apply {
                moveTo(tipX, tipY)
                cubicTo(
                    cx + flameHalfW * 1.18f + secondaryShift * 1.2f, flameMidY * 0.86f,
                    cx + flameHalfW, flameBaseY - h * 0.02f,
                    cx, flameBaseY
                )
                cubicTo(
                    cx - flameHalfW, flameBaseY - h * 0.02f,
                    cx - flameHalfW * 1.18f + secondaryShift * 1.2f, flameMidY * 0.86f,
                    tipX, tipY
                )
                close()
            }
            drawPath(
                path = outerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF6D00),
                        Color(0xFFFF9E00),
                        Color(0xFFFFC107)
                    ),
                    startY = tipY,
                    endY = flameBaseY
                )
            )

            // Base azulada realista junto ao pavio
            drawOval(
                color = Color(0xFF3B82F6).copy(alpha = 0.65f),
                topLeft = Offset(cx - flameHalfW * 0.42f, flameBaseY - h * 0.065f),
                size = Size(flameHalfW * 0.84f, h * 0.075f)
            )

            // Camada média dourada brilhante
            val midTipY = tipY + (flameBaseY - tipY) * 0.24f
            val midFlame = Path().apply {
                moveTo(cx + phaseShift * w * 0.055f, midTipY)
                cubicTo(
                    cx + flameHalfW * 0.68f, flameMidY,
                    cx + flameHalfW * 0.56f, flameBaseY - h * 0.02f,
                    cx, flameBaseY - h * 0.015f
                )
                cubicTo(
                    cx - flameHalfW * 0.56f, flameBaseY - h * 0.02f,
                    cx - flameHalfW * 0.68f, flameMidY,
                    cx + phaseShift * w * 0.055f, midTipY
                )
                close()
            }
            drawPath(midFlame, color = Color(0xFFFFF176))

            // Núcleo branco incandescente
            val coreTipY = tipY + (flameBaseY - tipY) * 0.48f
            val coreFlame = Path().apply {
                moveTo(cx + phaseShift * w * 0.03f, coreTipY)
                quadraticTo(cx + flameHalfW * 0.34f, flameBaseY - h * 0.07f, cx, flameBaseY - h * 0.025f)
                quadraticTo(cx - flameHalfW * 0.34f, flameBaseY - h * 0.07f, cx + phaseShift * w * 0.03f, coreTipY)
                close()
            }
            drawPath(coreFlame, color = Color(0xFFFFFDE7))

            // Pequena centelha de luz subindo acima da chama
            val sparkAlpha = (1f - sparkProgress) * 0.85f
            val sparkY = tipY - sparkProgress * (h * 0.09f)
            val sparkX = tipX + kotlin.math.sin((sparkProgress * 6.28 + phaseOffset)).toFloat() * (w * 0.045f)
            if (sparkY > 1f) {
                drawCircle(
                    color = Color(0xFFFFE082).copy(alpha = sparkAlpha),
                    radius = (w * 0.024f).coerceAtLeast(1.2f),
                    center = Offset(sparkX, sparkY)
                )
            }
        }
    }
}

private fun liturgicalColorToCompose(color: LiturgicalColor): Color {
    return when (color) {
        LiturgicalColor.GREEN -> LiturgicalGreen
        LiturgicalColor.WHITE -> LiturgicalWhite
        LiturgicalColor.PURPLE -> LiturgicalPurple
        LiturgicalColor.RED -> LiturgicalRed
        LiturgicalColor.ROSE -> LiturgicalRose
    }
}
