package com.hydratrack.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    fun formatTime(isoUtc: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(isoUtc.take(19)) ?: return ""
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            formatter.format(date)
        } catch (_: Exception) {
            ""
        }
    }

    fun formatDate(dateStr: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = parser.parse(dateStr) ?: return dateStr
            val formatter = SimpleDateFormat("EEE, dd 'de' MMMM", Locale("pt", "BR"))
            formatter.format(date).replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            dateStr
        }
    }

    fun formatDateShort(dateStr: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = parser.parse(dateStr) ?: return dateStr
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.format(date)
        } catch (_: Exception) {
            dateStr
        }
    }

    fun timeAgo(isoUtc: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(isoUtc.take(19)) ?: return ""
            val diffMillis = System.currentTimeMillis() - date.time
            val minutes = diffMillis / 60000
            when {
                minutes < 1 -> "agora"
                minutes < 60 -> "há $minutes min"
                minutes < 60 * 24 -> "há ${minutes / 60} h"
                minutes < 60 * 48 -> "ontem"
                else -> {
                    val formatter = SimpleDateFormat("dd/MM", Locale.getDefault())
                    formatter.format(date)
                }
            }
        } catch (_: Exception) {
            ""
        }
    }
}

fun parseHexColor(hex: String): androidx.compose.ui.graphics.Color {
    return try {
        androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        androidx.compose.ui.graphics.Color(0xFF1565C0)
    }
}

fun formatMl(ml: Int): String {
    return if (ml >= 1000) {
        val liters = ml / 1000f
        if (liters % 1f == 0f) "${liters.toInt()} L" else String.format(Locale.US, "%.1f L", liters)
    } else {
        "$ml ml"
    }
}
