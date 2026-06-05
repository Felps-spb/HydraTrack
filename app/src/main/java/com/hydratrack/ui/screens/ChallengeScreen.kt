package com.hydratrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.min

// ── Cores locais ────────────────────────────────────────────
private val AccentBlue   = Color(0xFF3B82F6)
private val AccentBlueDim = Color(0xFF1D4ED8)
private val CardBg       = Color(0xFF1C1C1E)
private val SurfaceDim   = Color(0xFF2C2C2E)
private val TextPrimary  = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFF8E8E93)
private val FireOrange   = Color(0xFFFF6B35)

// ── Dados mock ───────────────────────────────────────────────
private data class FeedPost(
    val id: Int,
    val userName: String,
    val userInitial: String,
    val avatarColor: Color,
    val timeAgo: String,
    val mlDrank: Int,
    val caption: String,
    val likes: Int,
    val comments: Int,
    val streakDays: Int,
    // cor de fundo do "card de prova" (simula foto)
    val cardAccent: Color,
)

private val feedPosts = listOf(
    FeedPost(1, "João Silva", "J", Color(0xFF1565C0), "2min atrás",   1800, "Meta batida antes das 18h! 💧", 14, 3, 12, Color(0xFF0D2E6E)),
    FeedPost(2, "Maria Souza","M", Color(0xFF7B1FA2), "18min atrás",  1700, "Quase lá, falta só 300ml 🔥",   9,  5, 10, Color(0xFF3A0068)),
    FeedPost(3, "Pedro Alves","P", Color(0xFF2E7D32), "1h atrás",     1500, "Dia puxado mas não falhei!",     6,  2,  8, Color(0xFF0A3D0F)),
    FeedPost(4, "Ana Costa",  "A", Color(0xFFE65100), "3h atrás",     1200, "Voltando ao ritmo 💪",           4,  1,  5, Color(0xFF5C1A00)),
)

// ── Tela ─────────────────────────────────────────────────────
@Composable
fun ChallengeScreen(navController: NavController) {
    var consumedMl by remember { mutableStateOf(1200) }
    val goalMl = 2000
    val progress = consumedMl.toFloat() / goalMl

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0F)),
        contentPadding = PaddingValues(bottom = 100.dp),
    ) {
        // ── Header: saudação + badge dias ───────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Bom dia! 👋",
                        fontSize = 13.sp,
                        color = TextSecondary,
                    )
                    Text(
                        text = "Desafio 30 Dias",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                }
                Box(
                    modifier = Modifier
                        .background(AccentBlue.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                        .border(1.dp, AccentBlue.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "18 dias restantes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentBlue,
                    )
                }
            }
        }

        // ── Card de meta diária (anel + botões) ──────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // meta / consumido
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Meta diária", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                text = "2 Litros",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Consumido", fontSize = 12.sp, color = TextSecondary)
                            Text(
                                text = "${"%.1f".format(consumedMl / 1000f)} L",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Anel de progresso centralizado
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center,
                    ) {
                        WaterRing(progress = progress, size = 160.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("💧", fontSize = 22.sp)
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Botão principal
                    Button(
                        onClick = { consumedMl = (consumedMl + 250).coerceAtMost(goalMl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    ) {
                        Text("💧  Adicionar Água", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Botões rápidos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(200, 300, 500).forEach { ml ->
                            OutlinedButton(
                                onClick = { consumedMl = (consumedMl + ml).coerceAtMost(goalMl) },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceDim),
                            ) {
                                Text("+${ml}ml", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // ── Título do feed ────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Comunidade",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Text(
                    text = "Ver todos",
                    fontSize = 13.sp,
                    color = AccentBlue,
                )
            }
        }

        // ── Feed de posts ─────────────────────────────────────
        items(feedPosts) { post ->
            FeedCard(post = post)
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ── Anel de progresso ────────────────────────────────────────
@Composable
private fun WaterRing(progress: Float, size: Dp) {
    val trackColor = Color(0xFF2C2C2E)
    Canvas(modifier = Modifier.size(size)) {
        val stroke = 14.dp.toPx()
        val diameter = min(this.size.width, this.size.height) - stroke
        val topLeft = Offset(stroke / 2, stroke / 2)
        val arcSize = Size(diameter, diameter)

        // trilha
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        // progresso
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(AccentBlue, Color(0xFF60A5FA), AccentBlue),
                center = Offset(this.size.width / 2, this.size.height / 2),
            ),
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

// ── Card de post do feed ──────────────────────────────────────
@Composable
private fun FeedCard(post: FeedPost) {
    var liked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(post.likes) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
    ) {
        Column {
            // ── Header do post ────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(post.avatarColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = post.userInitial,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp,
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(post.userName, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 14.sp)
                    Text(post.timeAgo, color = TextSecondary, fontSize = 12.sp)
                }

                // Badge streak
                Row(
                    modifier = Modifier
                        .background(FireOrange.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("🔥", fontSize = 12.sp)
                    Text(
                        text = "${post.streakDays} dias",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = FireOrange,
                    )
                }
            }

            // ── "Foto" (card colorido com ml) ─────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(post.cardAccent, post.cardAccent.copy(alpha = 0.6f)),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💧", fontSize = 40.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${post.mlDrank} ml",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "hoje",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }
            }

            // ── Caption + ações ───────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = post.caption,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Like
                    Row(
                        modifier = Modifier.clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                        ) {
                            liked = !liked
                            likeCount = if (liked) likeCount + 1 else likeCount - 1
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Curtir",
                            tint = if (liked) Color(0xFFEF4444) else TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "$likeCount",
                            color = if (liked) Color(0xFFEF4444) else TextSecondary,
                            fontSize = 13.sp,
                        )
                    }

                    // Comentários
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = "Comentários",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(text = "${post.comments}", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}