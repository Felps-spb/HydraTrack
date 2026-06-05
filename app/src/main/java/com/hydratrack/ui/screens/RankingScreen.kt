package com.hydratrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.hydratrack.ui.components.RankingCard

private data class RankedUser(
    val name: String,
    val points: Int,
    val color: Color,
)

private val rankings = listOf(
    RankedUser("João", 24300, Color(0xFF1565C0)),
    RankedUser("Maria", 23100, Color(0xFF7B1FA2)),
    RankedUser("Pedro", 21500, Color(0xFF2E7D32)),
    RankedUser("Ana", 19400, Color(0xFFE65100)),
    RankedUser("Lucas", 18200, Color(0xFF006687)),
    RankedUser("Carlos", 17500, Color(0xFF4A148C)),
    RankedUser("Sofia", 16900, Color(0xFFBF360C)),
)

@Composable
fun RankingScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ranking do Desafio",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Text(
                    text = "18 dias restantes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
            ) {
                PodiumColumn(
                    position = "2",
                    medal = "",
                    name = rankings[1].name,
                    points = rankings[1].points,
                    color = rankings[1].color,
                    height = 120.dp,
                    isTop = false,
                )
                PodiumColumn(
                    position = "1",
                    medal = "",
                    name = rankings[0].name,
                    points = rankings[0].points,
                    color = rankings[0].color,
                    height = 160.dp,
                    isTop = true,
                )
                PodiumColumn(
                    position = "3",
                    medal = "",
                    name = rankings[2].name,
                    points = rankings[2].points,
                    color = rankings[2].color,
                    height = 90.dp,
                    isTop = false,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Classificação",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(12.dp))

            rankings.forEachIndexed { index, user ->
                RankingCard(
                    position = index + 1,
                    name = user.name,
                    points = user.points.toString(),
                    avatarColor = user.color,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Como ganhar pontos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    RuleRow(emoji = "\u2705", text = "+100 pontos por atingir a meta diária")
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleRow(emoji = "\uD83D\uDD25", text = "+50 pontos por sequência diária")
                    Spacer(modifier = Modifier.height(8.dp))
                    RuleRow(emoji = "\uD83D\uDCA7", text = "+20 pontos por registro realizado")
                    Spacer(modifier = Modifier.height(12.dp))
                    RuleRow(emoji = "\uD83D\uDE0A", text = "Beba água e suba no ranking!")
                }
            }

            Spacer(modifier = Modifier.height(96.dp))
        }

        FloatingActionButton(
            onClick = { },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Adicionar água",
            )
        }
    }
}

@Composable
private fun PodiumColumn(
    position: String,
    medal: String,
    name: String,
    points: Int,
    color: Color,
    height: androidx.compose.ui.unit.Dp,
    isTop: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp),
    ) {
        Text(
            text = medal,
            fontSize = if (isTop) 32.sp else 24.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "${points / 1000}.${(points % 1000) / 100}K",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(height)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(color),
            contentAlignment = Alignment.TopCenter,
        ) {
            Text(
                text = "$position\u00BA",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun RuleRow(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
