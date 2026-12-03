package com.demar.vpn

import com.demar.vpn.data.account.ExpiresFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ExpiresFormatTest {
  private val months = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
  )
  private val zone = ZoneOffset.UTC
  private val today = LocalDate.of(2026, 3, 10)

  @Test
  fun parseLocal_isoAndDateOnly() {
    val dt = ExpiresFormat.parseLocal("2026-03-11T12:04:00Z", zone)!!
    assertEquals(11, dt.dayOfMonth)
    assertEquals(12, dt.hour)
    assertEquals(4, dt.minute)
    assertEquals(0, ExpiresFormat.parseLocal("2026-03-11", zone)!!.hour)
  }

  @Test
  fun dateTime_capitalizesMonth() {
    val dt = ExpiresFormat.parseLocal("2026-03-11T15:04:00Z", zone)!!
    assertEquals("11 March 2026, 15:04", ExpiresFormat.dateTime(dt, months))
    val ru = months.copyOf().also { it[2] = "марта" }
    assertEquals("11 Марта 2026, 15:04", ExpiresFormat.dateTime(dt, ru))
  }

  @Test
  fun daysUntil_relativeWindows() {
    assertEquals(0, ExpiresFormat.daysUntil("2026-03-10T23:00:00Z", today, zone))
    assertEquals(1, ExpiresFormat.daysUntil("2026-03-11T08:00:00Z", today, zone))
    assertEquals(2, ExpiresFormat.daysUntil("2026-03-12T08:00:00Z", today, zone))
    assertEquals(5, ExpiresFormat.daysUntil("2026-03-15T08:00:00Z", today, zone))
    assertEquals(-1, ExpiresFormat.daysUntil("2026-03-09T08:00:00Z", today, zone))
    assertNull(ExpiresFormat.daysUntil(null, today, zone))
    assertNull(ExpiresFormat.daysUntil("not-a-date", today, zone))
  }
}
