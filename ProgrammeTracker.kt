package com.journey1095.leadership.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ProgrammeTracker {
    val START_DATE: LocalDate = LocalDate.of(2026, 11, 12)
    val END_DATE: LocalDate = LocalDate.of(2029, 11, 10)
    const val TOTAL_DAYS: Long = 1095L

    data class ProgressStats(
        val currentDay: Long,
        val remainingDays: Long,
        val percentComplete: Float,
        val currentMonth: Long,
        val currentYear: Long
    )

    fun calculateStats(today: LocalDate = LocalDate.now()): ProgressStats {
        val elapsed = ChronoUnit.DAYS.between(START_DATE, today).coerceIn(1L, TOTAL_DAYS)
        val remaining = (TOTAL_DAYS - elapsed).coerceAtLeast(0L)
        val pct = (elapsed.toFloat() / TOTAL_DAYS.toFloat()).coerceIn(0f, 1f)
        val month = ((elapsed - 1) / 30L) + 1L
        val year = ((elapsed - 1) / 365L) + 1L
        return ProgressStats(elapsed, remaining, pct, month, year)
    }
}
