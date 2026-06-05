package com.hydratrack.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

private val BarDark      = Color(0xFF121212)
private val AccentBlue   = Color(0xFF3B82F6)
private val ActiveWhite  = Color(0xFFFFFFFF)
private val InactiveGray = Color(0xFF6B6B6B)

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navItems = listOf(
    BottomNavItem("Desafio", "challenge", Icons.Filled.Home,                Icons.Outlined.Home),
    BottomNavItem("Ranking", "ranking",   Icons.Filled.EmojiEvents,         Icons.Outlined.EmojiEvents),
    BottomNavItem("Streak",  "streak",    Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment),
    BottomNavItem("Perfil",  "profile",   Icons.Filled.Person,              Icons.Outlined.Person),
)

// Altura visível da barra (sem o espaço do FAB acima)
private val BarHeight    = 68.dp
// Quanto o FAB afunda na barra
private val NotchDepth   = 10.dp
// Raio do recorte
private val NotchRadius  = 38.dp
// Raio do próprio FAB (borda externa)
private val FabSize      = 60.dp

@Composable
fun BottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Altura total do Box = barra + metade do FAB acima dela
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(BarHeight + FabSize / 2)
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // ── Barra com recorte curvo ──────────────────────────────
        CurvedBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp),
        ) {
            // Conteúdo da barra: 2 itens + espaçador central + 2 itens
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavItem(navItems[0], currentRoute, navController, Modifier.weight(1f))
                NavItem(navItems[1], currentRoute, navController, Modifier.weight(1f))
                // Espaço central onde fica o FAB
                Spacer(modifier = Modifier.width(FabSize + 16.dp))
                NavItem(navItems[2], currentRoute, navController, Modifier.weight(1f))
                NavItem(navItems[3], currentRoute, navController, Modifier.weight(1f))
            }
        }

        // ── FAB central ─────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(FabSize)
                .clip(CircleShape)
                .background(AccentBlue)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { navController.navigate("photo_proof") },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = "Registrar hidratação",
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

/**
 * Composable que desenha a barra com o recorte circular no centro via Canvas/Path.
 */
@Composable
private fun CurvedBar(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.background(Color.Transparent), ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val notchR  = NotchRadius.toPx()
            val depth   = NotchDepth.toPx()
            val cornerR = h / 2f          // pill shape
            val flatY   = 0f
            val spreadX = notchR + 28.dp.toPx()  // largura da curva de entrada

            val path = Path().apply {
                // canto arredondado esquerdo
                moveTo(cornerR, flatY)
                // linha até a entrada esquerda do recorte
                lineTo(cx - spreadX, flatY)
                // curva cúbica descendo para o círculo esquerdo do notch
                cubicTo(
                    cx - spreadX + notchR * 0.6f, flatY,
                    cx - notchR,                   flatY + depth * 0.3f,
                    cx - notchR,                   flatY + depth,
                )
                // arco inferior do recorte (semicírculo)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        center = Offset(cx, flatY + depth),
                        radius = notchR,
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false,
                )
                // curva cúbica subindo do círculo direito
                cubicTo(
                    cx + notchR,                   flatY + depth * 0.3f,
                    cx + spreadX - notchR * 0.6f,  flatY,
                    cx + spreadX,                  flatY,
                )
                // linha até o canto direito
                lineTo(w - cornerR, flatY)
                // canto arredondado direito
                quadraticTo(w, flatY, w, flatY + cornerR)
                lineTo(w, h)
                lineTo(0f, h)
                lineTo(0f, flatY + cornerR)
                quadraticTo(0f, flatY, cornerR, flatY)
                close()
            }

            drawIntoCanvas { canvas ->
                canvas.drawPath(
                    path = path,
                    paint = Paint().apply {
                        color = BarDark
                        asFrameworkPaint().setShadowLayer(
                            16f, 0f, -6f, android.graphics.Color.argb(80, 0, 0, 0)
                        )
                    },
                )
            }
        }

        content()
    }
}

@Composable
private fun NavItem(
    item: BottomNavItem,
    currentRoute: String?,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val isSelected = currentRoute == item.route
    val iconTint   = if (isSelected) ActiveWhite  else InactiveGray
    val labelColor = if (isSelected) AccentBlue   else InactiveGray

    val scale by animateFloatAsState(
        targetValue    = if (isSelected) 1.12f else 1f,
        animationSpec  = tween(200),
        label          = "navScale",
    )

    Column(
        modifier = modifier
            .clickable(
                indication       = null,
                interactionSource = remember { MutableInteractionSource() },
            ) {
                if (currentRoute != item.route) {
                    navController.navigate(item.route) { launchSingleTop = true }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector    = if (isSelected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint           = iconTint,
            modifier       = Modifier.size(22.dp).scale(scale),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text       = item.label,
            fontSize   = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color      = labelColor,
            textAlign  = TextAlign.Center,
            maxLines   = 1,
        )
    }
}