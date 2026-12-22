package com.sureshift.expenses.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dayFormat = DateTimeFormatter.ofPattern("dd MMM yyyy")
private val shortDayFormat = DateTimeFormatter.ofPattern("dd MMM")
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy")

fun today(): LocalDate = LocalDate.now()

fun Long.asDate(): LocalDate = LocalDate.ofEpochDay(this)

fun LocalDate.day(): Long = toEpochDay()

fun formatDay(epochDay: Long): String = epochDay.asDate().format(dayFormat)

fun formatDayShort(epochDay: Long): String = epochDay.asDate().format(shortDayFormat)

/** A calendar month, used as the window for every report. */
data class MonthKey(val year: Int, val month: Int) {

    val firstDay: Long get() = LocalDate.of(year, month, 1).toEpochDay()

    val lastDay: Long
        get() = LocalDate.of(year, month, 1).plusMonths(1).minusDays(1).toEpochDay()

    val label: String get() = LocalDate.of(year, month, 1).format(monthFormat)

    fun previous(): MonthKey {
        val d = LocalDate.of(year, month, 1).minusMonths(1)
        return MonthKey(d.year, d.monthValue)
    }

    fun next(): MonthKey {
        val d = LocalDate.of(year, month, 1).plusMonths(1)
        return MonthKey(d.year, d.monthValue)
    }

    fun isCurrent(): Boolean = this == current()

    companion object {
        fun current(): MonthKey = today().let { MonthKey(it.year, it.monthValue) }
        fun of(epochDay: Long): MonthKey = epochDay.asDate().let { MonthKey(it.year, it.monthValue) }
    }
}
