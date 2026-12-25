package com.mahmoud.dailygoals

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun String.arabicDigits(): String =
    map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun Int.ar(): String = toString().arabicDigits()

fun LocalDate.arabicDate(): String =
    format(DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale("ar"))).arabicDigits()

fun LocalDate.arabicFullDate(): String =
    format(DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", Locale("ar"))).arabicDigits()
