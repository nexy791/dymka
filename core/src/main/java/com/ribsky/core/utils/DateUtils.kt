package com.ribsky.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

class DateUtils {

    companion object {

        fun getCurrentDayInMillis(
            timeZone: TimeZone = TimeZone.getDefault(),
        ): Long = Calendar.getInstance(timeZone).apply {
            set(Calendar.MILLISECOND, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.HOUR_OF_DAY, 0)
        }.timeInMillis

        // Rounded, because a day lasts 23 or 25 hours when the clocks change, and a trip shifts the midnight
        fun getDaysAgo(day: Long): Int =
            ((getCurrentDayInMillis() - day) / MILLIS_IN_DAY).roundToInt()

        fun formatDateDDMMMMHHMM(date: Long): String =
            formatDateByPattern("dd MMMM HH:mm", date) ?: "Невизначено"

        fun formatDateDDMMMMYYYY(date: Long): String? = formatDateByPattern("dd MMMM yyyy", date)

        fun formatDateMMSS(date: Long): String = formatDateByPattern("mm:ss", date) ?: "Невизначено"


        fun formatDateByPattern(pattern: String, date: Long): String? = runCatching {
            val formatter = SimpleDateFormat(pattern, Locale.forLanguageTag("uk"))
            formatter.format(date)
        }.getOrNull()

        private const val MILLIS_IN_DAY = 86_400_000.0
    }

}