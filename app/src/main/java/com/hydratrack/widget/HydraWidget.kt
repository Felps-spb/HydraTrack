package com.hydratrack.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.hydratrack.HydraTrackApp
import com.hydratrack.MainActivity
import com.hydratrack.utils.formatMl

class HydraWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HydraWidget()
}

class HydraWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? HydraTrackApp
        val (todayMl, goalMl) = app?.container?.tokenManager?.getTodayProgress() ?: (0 to 2000)

        provideContent {
            GlanceTheme {
                WidgetContent(todayMl = todayMl, goalMl = goalMl)
            }
        }
    }

    companion object {
        suspend fun refresh(context: Context) {
            HydraWidget().updateAll(context)
        }
    }
}

@Composable
private fun WidgetContent(todayMl: Int, goalMl: Int) {
    val progress = if (goalMl > 0) (todayMl.toFloat() / goalMl).coerceIn(0f, 1f) else 0f
    val blue = Color(0xFF3B82F6)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(Color(0xFF1C1C1E))
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "💧 HydraTrack",
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = "${(progress * 100).toInt()}%",
            style = TextStyle(
                color = ColorProvider(blue),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            ),
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = "${formatMl(todayMl)} de ${formatMl(goalMl)}",
            style = TextStyle(
                color = ColorProvider(Color(0xFF8E8E93)),
                fontSize = 12.sp,
            ),
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(8.dp),
            color = ColorProvider(blue),
            backgroundColor = ColorProvider(Color(0xFF2C2C2E)),
        )
    }
}
