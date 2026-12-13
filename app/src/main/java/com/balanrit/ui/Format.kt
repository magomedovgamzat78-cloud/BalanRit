package com.balanrit.ui

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ru = Locale("ru")

fun dateLabel(date: LocalDate = LocalDate.now()): String {
    val text = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", ru))
    return text.replaceFirstChar { it.titlecase(ru) }
}

fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Доброе утро"
    in 12..17 -> "Добрый день"
    in 18..22 -> "Добрый вечер"
    else -> "Доброй ночи"
}

fun monthLabel(date: LocalDate): String {
    val text = date.format(DateTimeFormatter.ofPattern("LLLL yyyy", ru))
    return text.replaceFirstChar { it.titlecase(ru) }
}
