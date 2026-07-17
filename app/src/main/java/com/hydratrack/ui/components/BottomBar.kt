package com.hydratrack.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.hydratrack.ui.theme.HydraPrimary

private val BarBlack = Color(0xFF1A1A1A)
private val InactiveGray = Color(0xFF8A8A8A)

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val leftItems = listOf(
    BottomNavItem("Home", "home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem("Ranking", "ranking", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    BottomNavItem("Stats", "stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
)

private val rightItems = listOf(
    BottomNavItem("Grupos", "groups", Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomNavItem("Perfil", "profile", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun BottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("?")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(BarBlack)
            .height(64.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        leftItems.forEach { item ->
            NavPill(item, currentRoute, navController)
        }

        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(HydraPrimary)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) { navController.navigate("add_water") { launchSingleTop = true } },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Registrar água",
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        rightItems.forEach { item ->
            NavPill(item, currentRoute, navController)
        }
    }
}

@Composable
private fun NavPill(
    item: BottomNavItem,
    currentRoute: String?,
    navController: NavController,
) {
    val isSelected = currentRoute == item.route

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (isSelected) HydraPrimary else Color.Transparent)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) {
                if (currentRoute != item.route) {
                    navController.navigate(item.route) { launchSingleTop = true }
                }
            }
            .padding(horizontal = if (isSelected) 14.dp else 10.dp, vertical = 10.dp)
            .animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = if (isSelected) Color.White else InactiveGray,
            modifier = Modifier.size(22.dp),
        )
        if (isSelected) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = item.label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
