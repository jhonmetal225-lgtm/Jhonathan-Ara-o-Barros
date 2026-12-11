package com.example.ui.prayer

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.LiturgicalWeekHeader
import com.example.ui.theme.CormorantFontFamily

@Composable
fun DailyPrayerScreen(
    modifier: Modifier = Modifier,
    onCompletedToday: () -> Unit = {},
    viewModel: DailyPrayerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prayer = state.prayer
    val prayerFontSize = state.fontSizeSp.sp
    val prayerLineHeight = (state.fontSizeSp * 1.5f).sp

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
                title = "Oração do dia",
                selectedDate = state.selectedDate,
                onSelectDate = viewModel::selectDate,
                onShiftWeek = viewModel::shiftWeek,
                onTodayClick = viewModel::resetToToday,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Banner Editorial da Oração Diária
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_prayer_banner_1796920010007),
                            contentDescription = "Altar com Bíblia e velas iluminadas pela manhã",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.15f),
                                            Color(0xFF28080D).copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "Oração Diária • Dia ${prayer.dayOfYear}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = prayer.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFFFF8EE)
                            )
                            Text(
                                text = prayer.dateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFEBD9C4)
                            )
                        }
                    }
                }

                // Controles de Tamanho de Letra
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prayer.liturgicalTheme,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Letra",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilledTonalIconButton(
                                    onClick = { viewModel.decreaseFontSize() },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("prayer_font_decrease_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Diminuir letra"
                                    )
                                }
                                Text(
                                    text = "${state.fontSizeSp.toInt()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FilledTonalIconButton(
                                    onClick = { viewModel.increaseFontSize() },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("prayer_font_increase_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Aumentar letra"
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. Sinal da Cruz (Abertura)
                item {
                    PrayerSequenceCard(
                        stepNumber = "1",
                        heading = "Sinal da Cruz",
                        subtitle = "Início da oração",
                        body = prayer.openingSignOfCross,
                        fontSize = prayerFontSize,
                        lineHeight = prayerLineHeight,
                        highlighted = false
                    )
                }

                // 2. Oração do Dia (4 parágrafos)
                item {
                    PrayerSequenceCard(
                        stepNumber = "2",
                        heading = "Oração do Dia",
                        subtitle = prayer.liturgicalTheme,
                        body = prayer.prayerOfTheDay,
                        fontSize = prayerFontSize,
                        lineHeight = prayerLineHeight,
                        highlighted = true,
                        footerNote = "Intenção: ${prayer.intention}"
                    )
                }

                // 3. Pai-Nosso
                item {
                    PrayerSequenceCard(
                        stepNumber = "3",
                        heading = "Pai-Nosso",
                        subtitle = "Oração do Senhor",
                        body = prayer.ourFather,
                        fontSize = prayerFontSize,
                        lineHeight = prayerLineHeight,
                        highlighted = false
                    )
                }

                // 4. Ave-Maria
                item {
                    PrayerSequenceCard(
                        stepNumber = "4",
                        heading = "Ave-Maria",
                        subtitle = "Saudação à Mãe de Deus",
                        body = prayer.hailMary,
                        fontSize = prayerFontSize,
                        lineHeight = prayerLineHeight,
                        highlighted = false
                    )
                }

                // 5. Sinal da Cruz (Encerramento)
                item {
                    PrayerSequenceCard(
                        stepNumber = "5",
                        heading = "Sinal da Cruz",
                        subtitle = "Encerramento",
                        body = prayer.closingSignOfCross,
                        fontSize = prayerFontSize,
                        lineHeight = prayerLineHeight,
                        highlighted = false
                    )
                }

                // Botão Concluir Oração
                item {
                    val containerColor by animateColorAsState(
                        targetValue = if (state.completedToday) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        label = "prayer_done_color"
                    )
                    Button(
                        onClick = {
                            val wasDone = state.completedToday
                            viewModel.toggleCompleted()
                            if (!wasDone) onCompletedToday()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("prayer_complete_button")
                    ) {
                        Icon(
                            imageVector = if (state.completedToday) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.completedToday) "Oração rezada hoje" else "Concluir oração de hoje",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun PrayerSequenceCard(
    stepNumber: String,
    heading: String,
    subtitle: String,
    body: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    highlighted: Boolean,
    footerNote: String? = null
) {
    val containerColor = if (highlighted) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    val borderStroke = if (highlighted) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    }

    OutlinedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
        border = borderStroke,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (highlighted) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = body,
                fontSize = fontSize,
                lineHeight = lineHeight,
                textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = MaterialTheme.typography.bodyLarge.fontFamily
            )

            if (!footerNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = footerNote,
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
