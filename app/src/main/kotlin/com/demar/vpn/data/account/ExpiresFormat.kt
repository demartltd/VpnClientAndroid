package com.demar.vpn.data.account

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Parity Windows Rust `vpn_account::format_expires` — UTC ISO → device-local label. */
object ExpiresFormat {
  fun parseLocal(iso: String, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime? {
    val t = iso.trim()
    if (t.isEmpty()) return null
    return runCatching { Instant.parse(t).atZone(zone).toLocalDateTime() }
      .recoverCatching { LocalDate.parse(t.take(10)).atStartOfDay() }
      .getOrNull()
  }

  fun dateTime(local: LocalDateTime, months: Array<String>): String {
    val month = months.getOrElse(local.monthValue - 1) { "" }.capFirst()
    return "%d %s %d, %02d:%02d".format(
      local.dayOfMonth, month, local.year, local.hour, local.minute,
    )
  }

  /** Days from [today] to expiry local date; null if free / unparsable. */
  fun daysUntil(iso: String?, today: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): Int? {
    val local = parseLocal(iso ?: return null, zone) ?: return null
    return ChronoUnit.DAYS.between(today, local.toLocalDate()).toInt()
  }

  private fun String.capFirst(): String {
    val t = trim()
    if (t.isEmpty()) return t
    return t.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
  }
}
