package com.weather.app.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Форматирование дат и значений погоды на русском языке. */
object Formatters {

    private val ruLocale: Locale = Locale("ru")

    /** "2026-12-28T14:15" → "28 декабря, 14:15" */
    fun formatDateTime(isoDateTime: String): String = runCatching {
        LocalDateTime.parse(isoDateTime)
            .format(DateTimeFormatter.ofPattern("d MMMM, HH:mm", ruLocale))
    }.getOrDefault(isoDateTime)

    /** "2026-12-28T14:00" → "14:00" */
    fun formatHour(isoDateTime: String): String = runCatching {
        LocalDateTime.parse(isoDateTime).format(DateTimeFormatter.ofPattern("HH:mm"))
    }.getOrDefault(isoDateTime)

    /** "2026-12-29" → "Пн, 29 дек." (или "Сегодня") */
    fun formatDay(isoDate: String): String = runCatching {
        val date = LocalDate.parse(isoDate)
        if (date == LocalDate.now()) {
            "Сегодня"
        } else {
            date.format(DateTimeFormatter.ofPattern("EEE, d MMM", ruLocale))
                .replaceFirstChar { it.uppercase(ruLocale) }
        }
    }.getOrDefault(isoDate)

    /** 3.4 → "3°" */
    fun temperature(value: Double): String = "${value.roundToInt()}°"

    /** 5.6 → "6 км/ч" */
    fun wind(value: Double): String = "${value.roundToInt()} км/ч"

    /** Давление из гПа в мм рт. ст. */
    fun pressure(value: Double): String = "${(value * 0.750062).roundToInt()} мм рт. ст."

    /** 60 → "60%" */
    fun percent(value: Int): String = "$value%"
}
