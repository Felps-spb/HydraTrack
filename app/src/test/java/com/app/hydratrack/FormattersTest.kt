package com.hydratrack

import com.hydratrack.utils.DateUtils
import com.hydratrack.utils.formatMl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersTest {

    @Test
    fun `formatMl below one liter shows ml`() {
        assertEquals("500 ml", formatMl(500))
        assertEquals("999 ml", formatMl(999))
    }

    @Test
    fun `formatMl whole liters shows integer`() {
        assertEquals("2 L", formatMl(2000))
        assertEquals("1 L", formatMl(1000))
    }

    @Test
    fun `formatMl fraction shows one decimal`() {
        assertEquals("1.5 L", formatMl(1500))
        assertEquals("2.3 L", formatMl(2300))
    }

    @Test
    fun `formatDateShort converts iso date`() {
        assertEquals("17/07/2026", DateUtils.formatDateShort("2026-07-17"))
    }

    @Test
    fun `timeAgo recent returns agora`() {
        val now = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(java.util.Date())
        assertEquals("agora", DateUtils.timeAgo(now))
    }

    @Test
    fun `timeAgo minutes ago`() {
        val past = java.util.Date(System.currentTimeMillis() - 10 * 60 * 1000)
        val formatted = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(past)
        assertTrue(DateUtils.timeAgo(formatted).contains("min"))
    }
}
