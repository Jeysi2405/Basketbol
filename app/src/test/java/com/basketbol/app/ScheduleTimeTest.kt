package com.basketbol.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScheduleTimeTest {

    @Test
    fun `formatPhScheduleTime converts UTC tipoff to Asia Manila PHT`() {
        assertEquals("8:00 AM", formatPhScheduleTime("2026-12-05T00:00Z"))
        assertEquals("10:30 AM", formatPhScheduleTime("2026-12-05T02:30Z"))
        assertEquals("4:30 AM", formatPhScheduleTime("2026-12-06T20:30:00"))
    }

    @Test
    fun `formatPhDateHeader labels yesterday today tomorrow in PHT`() {
        val nowMillis = parseEspnIsoDateMillis("2026-12-05T04:00Z")
        assertNotNull(nowMillis)
        assertEquals("TODAY", formatPhDateHeader("2026-12-05T00:00Z", nowMillis!!))
        assertEquals("TOMORROW", formatPhDateHeader("2026-12-06T00:00Z", nowMillis))
        assertEquals("YESTERDAY", formatPhDateHeader("2026-12-04T00:00Z", nowMillis))
    }
}
