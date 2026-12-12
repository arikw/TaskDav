package app.taskdav.ui.calendar

import android.content.res.Resources
import androidx.core.text.util.LocalePreferences
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Locale

/**
 * First day of the week, from the phone's region settings: the region of the
 * phone's own locale (Sunday in Israel or the US, Monday in most of Europe),
 * or the "First day of week" choice in Android 14+ regional preferences.
 *
 * Uses the phone's locale rather than the app language, so picking an app
 * language without a region (e.g. "English") does not change the week.
 */
object WeekStart {
    /** A [Calendar] day constant, e.g. [Calendar.SUNDAY]. */
    fun firstDayOfWeek(): Int {
        val system = Resources.getSystem().configuration.locales
        val locale = if (system.isEmpty) Locale.getDefault() else system[0]
        return when (LocalePreferences.getFirstDayOfWeek(locale)) {
            LocalePreferences.FirstDayOfWeek.SUNDAY -> Calendar.SUNDAY
            LocalePreferences.FirstDayOfWeek.TUESDAY -> Calendar.TUESDAY
            LocalePreferences.FirstDayOfWeek.WEDNESDAY -> Calendar.WEDNESDAY
            LocalePreferences.FirstDayOfWeek.THURSDAY -> Calendar.THURSDAY
            LocalePreferences.FirstDayOfWeek.FRIDAY -> Calendar.FRIDAY
            LocalePreferences.FirstDayOfWeek.SATURDAY -> Calendar.SATURDAY
            else -> Calendar.MONDAY
        }
    }
}

/**
 * Short weekday labels for calendar headers: the first two letters of the
 * short name ("Mo", "Tu"), unless that makes them collide, as in Hebrew where
 * every short name starts with "יום"; then the narrow form ("א׳", "ב׳").
 */
object WeekdayLabels {
    /** [calendarDay] is a [Calendar] day constant, e.g. [Calendar.SUNDAY]. */
    fun short(calendarDay: Int, locale: Locale = Locale.getDefault()): String {
        val twoLetters = (Calendar.SUNDAY..Calendar.SATURDAY).map { twoLetters(it, locale) }
        return if (twoLetters.toSet().size == 7) {
            twoLetters(calendarDay, locale)
        } else {
            dayOf(calendarDay).getDisplayName(TextStyle.NARROW, locale)
        }
    }

    private fun twoLetters(calendarDay: Int, locale: Locale): String =
        dayOf(calendarDay).getDisplayName(TextStyle.SHORT, locale).take(2)

    // Calendar: SUNDAY = 1 … SATURDAY = 7; java.time: MONDAY = 1 … SUNDAY = 7.
    private fun dayOf(calendarDay: Int): DayOfWeek = DayOfWeek.of((calendarDay + 5) % 7 + 1)
}
