package com.hydratrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hydratrack.model.UserDto
import com.hydratrack.network.ApiClient
import com.hydratrack.utils.parseHexColor

@Composable
fun UserAvatar(
    user: UserDto,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val avatarColor = parseHexColor(user.avatarColor)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(avatarColor),
        contentAlignment = Alignment.Center,
    ) {
        if (user.avatarUrl != null) {
            AsyncImage(
                model = ApiClient.BASE_URL.trimEnd('/') + user.avatarUrl,
                contentDescription = "Avatar de ${user.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = user.name.take(1).uppercase(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = (size.value * 0.4f).sp,
            )
        }
    }
}
