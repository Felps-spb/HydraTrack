package com.hydratrack.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydratrack.ui.theme.HydraOnMotivationCard
import com.hydratrack.ui.theme.HydraWaterLight
import com.hydratrack.ui.theme.HydraMotivationCard
import com.hydratrack.ui.theme.HydraPrimary
import java.util.Calendar

enum class DayStatus {
    GOAL_MET,
    LOGGED,
    EMPTY,
    CURRENT,
}

private val monthNames = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
)

private val dayLabels = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

@Composable
fun StreakCalendar(modifier: Modifier = Modifier) {
    val calendar = remember { Calendar.getInstance() }
    var displayYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH) + 1) }

    val daysInMonth = getDaysInMonth(displayYear, displayMonth)
    val firstDayOffset = getFirstDayOffset(displayYear, displayMonth)

    val mockDays = remember(displayYear, displayMonth) {
        generateMockDays(displayYear, displayMonth, daysInMonth)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (displayMonth == 1) {
                            displayMonth = 12
                            displayYear--
                        } else {
                            displayMonth--
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Mês anterior",
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$displayYear",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = monthNames[displayMonth - 1],
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                IconButton(
                    onClick = {
                        if (displayMonth == 12) {
                            displayMonth = 1
                            displayYear++
                        } else {
                            displayMonth++
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Próximo mês",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                dayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(36.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalCells = firstDayOffset + daysInMonth
            val weeks = (totalCells + 6) / 7

            for (week in 0 until weeks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (dayOfWeek in 0..6) {
                        val cellIndex = week * 7 + dayOfWeek
                        val day = cellIndex - firstDayOffset + 1

                        if (day in 1..daysInMonth) {
                            DayCircle(
                                day = day,
                                status = mockDays[day] ?: DayStatus.EMPTY,
                            )
                        } else {
                            Spacer(modifier = Modifier.size(36.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StreakStat(label = "Sequência atual", value = "22 dias", emoji = "\uD83D\uDD25")
                StreakStat(label = "Melhor sequência", value = "37 dias", emoji = "\uD83C\uDFC6")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StreakStat(label = "Total hidratados", value = "145 dias", emoji = "\uD83D\uDCA7")
                StreakStat(label = "Dias ativos/mês", value = "26", emoji = "\uD83D\uDCC5")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = HydraMotivationCard,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "\uD83D\uDD25",
                        fontSize = 24.sp,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Você está em uma sequência de 22 dias!\nContinue registrando sua hidratação para manter a streak ativa.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HydraOnMotivationCard,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCircle(
    day: Int,
    status: DayStatus,
    cellSize: Dp = 40.dp,
) {
    val bgColor by animateColorAsState(
        targetValue = when (status) {
            DayStatus.GOAL_MET -> HydraPrimary
            DayStatus.LOGGED -> HydraWaterLight
            DayStatus.EMPTY -> MaterialTheme.colorScheme.surfaceVariant
            DayStatus.CURRENT -> HydraPrimary
        },
        animationSpec = tween(300),
        label = "dayColor",
    )

    val emoji = when (status) {
        DayStatus.GOAL_MET -> "\uD83D\uDD25"
        DayStatus.LOGGED -> "\uD83D\uDCA7"
        DayStatus.EMPTY -> ""
        DayStatus.CURRENT -> "\u2B50"
    }

    val textColor = when (status) {
        DayStatus.GOAL_MET -> Color.White
        DayStatus.LOGGED -> HydraPrimary
        DayStatus.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
        DayStatus.CURRENT -> Color.White
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(cellSize.plus(4.dp)),
    ) {
        Box(
            modifier = Modifier
                .size(cellSize)
                .clip(CircleShape)
                .background(bgColor)
                .then(
                    if (status == DayStatus.CURRENT) {
                        Modifier.border(2.dp, MaterialTheme.colorScheme.onPrimary, CircleShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$day",
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        if (emoji.isNotEmpty()) {
            Text(
                text = emoji,
                fontSize = 10.sp,
            )
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StreakStat(
    label: String,
    value: String,
    emoji: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(140.dp),
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Text(
            text = value.split(" ")[0],
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun getDaysInMonth(year: Int, month: Int): Int {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

private fun getFirstDayOffset(year: Int, month: Int): Int {
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, 1)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    return (dayOfWeek - Calendar.MONDAY + 7) % 7
}

private fun generateMockDays(year: Int, month: Int, daysInMonth: Int): Map<Int, DayStatus> {
    val todayCal = Calendar.getInstance()
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
    val todayMonth = todayCal.get(Calendar.MONTH) + 1
    val todayYear = todayCal.get(Calendar.YEAR)

    val seed = year * 10000L + month * 100L
    val random = java.util.Random(seed)
    val map = mutableMapOf<Int, DayStatus>()

    for (day in 1..daysInMonth) {
        val isCurrentDay = (day == todayDay && month == todayMonth && year == todayYear)
        map[day] = when {
            isCurrentDay -> DayStatus.CURRENT
            random.nextFloat() < 0.55f -> DayStatus.GOAL_MET
            random.nextFloat() < 0.75f -> DayStatus.LOGGED
            else -> DayStatus.EMPTY
        }
    }
    return map
}
