package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SaintAndContentRepository
import com.example.model.LiturgicalColor
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LiturgicalGreen
import com.example.ui.theme.LiturgicalPurple
import com.example.ui.theme.LiturgicalRed
import com.example.ui.theme.LiturgicalRose
import com.example.ui.theme.LiturgicalWhite
import com.example.ui.theme.LiturgicalWhiteBorder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val HeaderForestGreen = Color(0xFF1D3A2D)
private val HeaderForestTile = Color(0xFF2B4B3C)
private val HeaderSelectedGold = Color(0xFFEBD29A)
private val HeaderSelectedInk = Color(0xFF19261E)
private val HeaderLightText = Color(0xFFF6F1E6)

@Composable
fun LiturgicalWeekHeader(
    title: String,
    selectedDate: Calendar,
    onSelectDate: (Calendar) -> Unit,
    onShiftWeek: (Int) -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier,
    showLiturgicalDots: Boolean = true
) {
    val contentRepository = remember { SaintAndContentRepository() }

    val selectedLitColor = remember(selectedDate.timeInMillis) {
        contentRepository.getLiturgicalInfoForDate(selectedDate).first
    }

    val headerContainerColor = when (selectedLitColor) {
        LiturgicalColor.GREEN -> Color(0xFF19422F)
        LiturgicalColor.WHITE -> Color(0xFF473717)
        LiturgicalColor.PURPLE -> Color(0xFF3E1F54)
        LiturgicalColor.RED -> Color(0xFF5D161D)
        LiturgicalColor.ROSE -> Color(0xFF662441)
    }
    val headerTileColor = Color.White.copy(alpha = 0.13f)

    val monthYearLabel = remember(selectedDate.timeInMillis) {
        SimpleDateFormat("MMMM 'de' yyyy", Locale("pt", "BR"))
            .format(selectedDate.time)
            .replaceFirstChar { it.uppercase() }
    }

    val weekDays = remember(selectedDate.timeInMillis) {
        val monday = (selectedDate.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            val dow = get(Calendar.DAY_OF_WEEK)
            val diffFromMonday = if (dow == Calendar.SUNDAY) 6 else (dow - Calendar.MONDAY)
            add(Calendar.DAY_OF_YEAR, -diffFromMonday)
        }
        val shortLabels = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
        (0..6).map { offset ->
            val cal = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val (litColor, _) = contentRepository.getLiturgicalInfoForDate(cal)
            WeekStripDay(
                calendar = cal,
                shortLabel = shortLabels[offset],
                dayNumber = cal.get(Calendar.DAY_OF_MONTH),
                liturgicalColor = litColor,
                isSelected = isSameCalendarDay(cal, selectedDate)
            )
        }
    }

    Surface(
        color = headerContainerColor,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Linha 1: Título + botão Hoje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = HeaderLightText
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = headerTileColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onTodayClick)
                        .testTag("week_header_today_button")
                ) {
                    Text(
                        text = "Hoje",
                        style = MaterialTheme.typography.labelLarge,
                        color = HeaderLightText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }

            // Linha 2: < Mês de Ano >
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = headerTileColor,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onShiftWeek(-1) }
                        .testTag("week_header_prev_week")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Semana anterior",
                            tint = HeaderLightText
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = headerTileColor,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .height(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = monthYearLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = HeaderLightText,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = headerTileColor,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onShiftWeek(1) }
                        .testTag("week_header_next_week")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Próxima semana",
                            tint = HeaderLightText
                        )
                    }
                }
            }

            // Linha 3: Dias da semana (Seg - Dom)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDays.forEach { day ->
                    val bgColor = if (day.isSelected) HeaderSelectedGold else headerTileColor
                    val textColor = if (day.isSelected) HeaderSelectedInk else HeaderLightText
                    val dotColor = liturgicalColorBadgeFill(day.liturgicalColor)

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = if (day.isSelected) {
                            BorderStroke(1.dp, Color(0xFFFFF4D2))
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectDate(day.calendar.clone() as Calendar) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor.copy(alpha = 0.85f),
                                fontWeight = if (day.isSelected) FontWeight.SemiBold else FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = day.dayNumber.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            if (showLiturgicalDots) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                        .then(
                                            if (day.liturgicalColor == LiturgicalColor.WHITE) {
                                                Modifier.border(0.8.dp, LiturgicalWhiteBorder, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class WeekStripDay(
    val calendar: Calendar,
    val shortLabel: String,
    val dayNumber: Int,
    val liturgicalColor: LiturgicalColor,
    val isSelected: Boolean
)

private fun isSameCalendarDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

fun liturgicalColorBadgeFill(color: LiturgicalColor): Color {
    return when (color) {
        LiturgicalColor.GREEN -> LiturgicalGreen
        LiturgicalColor.WHITE -> LiturgicalWhite
        LiturgicalColor.PURPLE -> LiturgicalPurple
        LiturgicalColor.RED -> LiturgicalRed
        LiturgicalColor.ROSE -> LiturgicalRose
    }
}
