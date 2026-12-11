package com.example.ui.liturgy

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LiturgicalColor
import com.example.ui.components.LiturgicalWeekHeader
import com.example.ui.components.liturgicalColorBadgeFill
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LiturgicalWhiteBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiturgyScreen(
    modifier: Modifier = Modifier,
    viewModel: LiturgyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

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
                title = "Liturgia diária",
                selectedDate = selectedDate,
                onSelectDate = viewModel::selectDate,
                onShiftWeek = viewModel::shiftWeek,
                onTodayClick = viewModel::resetToToday,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            when (val state = uiState) {
                is LiturgyUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Carregando a Liturgia do Dia...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is LiturgyUiState.Success -> {
                    val liturgy = state.liturgy
                    val selectedReading = liturgy.readings.getOrNull(state.selectedReadingIndex)
                    val accentColor = liturgicalColorBadgeFill(liturgy.liturgicalColor)

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Cartão de Celebração com barra lateral da cor litúrgica
                        item {
                            OutlinedCard(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .fillMaxHeight()
                                            .background(
                                                if (liturgy.liturgicalColor == LiturgicalColor.WHITE) {
                                                    LiturgicalWhiteBorder
                                                } else {
                                                    accentColor
                                                }
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = liturgy.formattedDate,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { viewModel.refresh() },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("liturgy_refresh_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Refresh,
                                                    contentDescription = "Atualizar liturgia",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = liturgy.celebrationTitle,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = CormorantFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            LiturgicalColorBadge(liturgy.liturgicalColor)
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                            ) {
                                                Text(
                                                    text = if (liturgy.isOnlineSource) "Liturgia atualizada" else "Acervo offline",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = liturgy.liturgicalColor.meaningPt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Seletor de Leituras (1ª Leitura, Salmo, 2ª Leitura, Evangelho)
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                liturgy.readings.forEachIndexed { index, reading ->
                                    val isSelected = index == state.selectedReadingIndex
                                    val isSpeakingThis = ttsState.isPlaying && ttsState.activeReadingId == reading.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.selectReading(index) },
                                        label = { Text(reading.label) },
                                        leadingIcon = if (isSpeakingThis) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.GraphicEq,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("liturgy_reading_chip_${reading.id}")
                                    )
                                }
                            }
                        }

                        // Controles de Áudio da Liturgia (Ouvir esta leitura / Ouvir todas / Parar)
                        item {
                            OutlinedCard(
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.fillMaxWidth()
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
                                                imageVector = if (ttsState.isPlaying) Icons.Filled.GraphicEq else Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Áudio da Liturgia",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        AssistChip(
                                            onClick = { viewModel.cycleSpeechRate() },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Speed,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            label = { Text("${ttsState.speechRate}x") },
                                            modifier = Modifier.testTag("liturgy_audio_speed_button")
                                        )
                                    }

                                    AnimatedVisibility(visible = ttsState.isPlaying && !ttsState.activeReadingLabel.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (ttsState.isPlayingAll) {
                                                    "Narrando sequência completa • ${ttsState.activeReadingLabel}"
                                                } else {
                                                    "Narrando • ${ttsState.activeReadingLabel}"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }

                                    ttsState.errorMessage?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = { viewModel.speakCurrentReading() },
                                            enabled = selectedReading != null,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("liturgy_listen_current_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Ouvir esta leitura")
                                        }

                                        FilledTonalButton(
                                            onClick = { viewModel.speakAllReadings() },
                                            enabled = liturgy.readings.isNotEmpty(),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("liturgy_listen_all_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlaylistPlay,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Ouvir todas")
                                        }

                                        OutlinedButton(
                                            onClick = { viewModel.stopAudio() },
                                            enabled = ttsState.isPlaying,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("liturgy_stop_audio_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Stop,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Parar")
                                        }
                                    }
                                }
                            }
                        }

                        // Texto da Leitura Aberta
                        if (selectedReading != null) {
                            item {
                                androidx.compose.material3.ElevatedCard(
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.elevatedCardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text(
                                            text = selectedReading.label.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (selectedReading.reference.isNotBlank()) {
                                            Text(
                                                text = selectedReading.reference,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = CormorantFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (selectedReading.title.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = selectedReading.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        if (!selectedReading.psalmResponse.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                                ),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Text(
                                                    text = "Refrão: ${selectedReading.psalmResponse}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(14.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                        Spacer(modifier = Modifier.height(14.dp))

                                        Text(
                                            text = selectedReading.text,
                                            fontSize = 18.sp,
                                            lineHeight = 29.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Oração do Dia (Coleta) opcional
                        if (!liturgy.collectPrayer.isNullOrBlank()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = "Oração Coleta",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = liturgy.collectPrayer,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiturgicalColorBadge(color: LiturgicalColor) {
    val isWhite = color == LiturgicalColor.WHITE
    val swatch = liturgicalColorBadgeFill(color)
    val contentColor = if (isWhite) Color(0xFF1F1A17) else Color.White

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = swatch,
        border = if (isWhite) BorderStroke(1.dp, LiturgicalWhiteBorder) else null
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isWhite) Color(0xFF1F1A17) else Color.White)
                    .then(
                        if (isWhite) Modifier.border(0.5.dp, LiturgicalWhiteBorder, CircleShape) else Modifier
                    )
            )
            Text(
                text = "Cor litúrgica • ${color.labelPt}",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}
