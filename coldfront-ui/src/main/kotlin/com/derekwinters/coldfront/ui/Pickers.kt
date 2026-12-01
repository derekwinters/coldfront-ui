package com.derekwinters.coldfront.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Date entry (COMP-240 to COMP-242, COMP-245 to COMP-247, docs/spec/components.md): [date] written
 * out in full over three drums — day, month and year, in the order the locale writes them — each as
 * `DurationScrollPicker`'s drums behave. A drum reports to [onDateChange] only once the user has
 * scrolled it and it has settled, with the other two units as shown; a day past the end of the new
 * month becomes its last, and a date before [minDate] or after [maxDate] becomes that end. A [date]
 * outside them is shown at the nearer end. Each drum is one adjustable node for a screen reader,
 * named [dayDescription], [monthDescription] or [yearDescription]; none may be blank.
 *
 * It is content, not a dialog: to choose a date in a dialog, put it in `AlertDialog`'s `content`,
 * keep what it reports in your own state, and commit that in `onConfirm`.
 */
@Composable
public fun DatePicker(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    dayDescription: String,
    monthDescription: String,
    yearDescription: String,
    modifier: Modifier = Modifier,
    minDate: LocalDate = LocalDate.of(1900, 1, 1),
    maxDate: LocalDate = LocalDate.of(2100, 12, 31),
    enabled: Boolean = true,
) {
    requireLabel(dayDescription, "a date picker drum's description")
    requireLabel(monthDescription, "a date picker drum's description")
    requireLabel(yearDescription, "a date picker drum's description")
    require(!maxDate.isBefore(minDate)) { "a date picker's maxDate $maxDate is before its minDate $minDate" }
    val locale = LocalConfiguration.current.locales[0]
    val shown = date.within(minDate, maxDate)
    // COMP-241: the date a drum's row makes, kept to the month's length and the bounds, reported
    // only when it is not the date on show.
    val pick = { year: Int, month: Int, day: Int ->
        val yearMonth = YearMonth.of(year, month)
        val picked = yearMonth.atDay(day.coerceAtMost(yearMonth.lengthOfMonth())).within(minDate, maxDate)
        if (picked != shown) onDateChange(picked)
    }
    val spacing = ColdfrontTheme.spacing
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AppText(
            text = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(shown),
            color = ColdfrontTheme.colors.fg.forState(enabled),
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            for (unit in dateOrder(locale)) {
                when (unit) {
                    DateUnit.Day -> ScrollDrum(
                        count = YearMonth.from(shown).lengthOfMonth(),
                        index = shown.dayOfMonth - 1,
                        first = 1,
                        label = { (it + 1).toString().padStart(2, '0') },
                        spoken = { (it + 1).toString() },
                        description = dayDescription,
                        enabled = enabled,
                        width = SIZE_PICKER_DRUM_WIDTH.dp,
                        onIndexChange = { pick(shown.year, shown.monthValue, it + 1) },
                    )
                    DateUnit.Month -> ScrollDrum(
                        count = 12,
                        index = shown.monthValue - 1,
                        first = 1,
                        label = { Month.of(it + 1).getDisplayName(TextStyle.SHORT, locale) },
                        spoken = { Month.of(it + 1).getDisplayName(TextStyle.FULL, locale) },
                        description = monthDescription,
                        enabled = enabled,
                        width = SIZE_PICKER_WORD_DRUM_WIDTH.dp,
                        onIndexChange = { pick(shown.year, it + 1, shown.dayOfMonth) },
                    )
                    DateUnit.Year -> ScrollDrum(
                        count = maxDate.year - minDate.year + 1,
                        index = shown.year - minDate.year,
                        first = minDate.year,
                        label = { (minDate.year + it).toString() },
                        spoken = { (minDate.year + it).toString() },
                        description = yearDescription,
                        enabled = enabled,
                        width = SIZE_PICKER_DRUM_WIDTH.dp,
                        onIndexChange = { pick(minDate.year + it, shown.monthValue, shown.dayOfMonth) },
                    )
                }
            }
        }
    }
}

/**
 * Time-of-day entry (COMP-243 to COMP-247, docs/spec/components.md): an hour drum and a minute
 * drum joined by a `:`, as `DurationScrollPicker` draws them, and on a 12-hour clock a drum of the
 * locale's two period names. A drum reports to [onTimeChange] only once the user has scrolled it and
 * it has settled, with the others as shown, to the minute; on a 12-hour clock the period keeps the
 * hour's half of the day. [is24Hour] follows the device's setting unless given. Each drum is one
 * adjustable node for a screen reader, named [hourDescription], [minuteDescription] or
 * [periodDescription]; none may be blank, the period's included, since the device's setting can
 * change under the caller.
 *
 * It is content, not a dialog: to choose a time in a dialog, put it in `AlertDialog`'s `content`,
 * keep what it reports in your own state, and commit that in `onConfirm`.
 */
@Composable
public fun TimePicker(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    hourDescription: String,
    minuteDescription: String,
    periodDescription: String,
    modifier: Modifier = Modifier,
    is24Hour: Boolean = DateFormat.is24HourFormat(LocalContext.current),
    enabled: Boolean = true,
) {
    requireLabel(hourDescription, "a time picker drum's description")
    requireLabel(minuteDescription, "a time picker drum's description")
    requireLabel(periodDescription, "a time picker drum's description")
    val shown = time.truncatedTo(ChronoUnit.MINUTES)
    val pick = { picked: LocalTime -> if (picked != shown) onTimeChange(picked) }
    val afternoon = if (shown.hour >= 12) 12 else 0
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (is24Hour) {
            NumberDrum(shown.hour, 0..23, hourDescription, enabled) { pick(shown.withHour(it)) }
        } else {
            // COMP-243: 12, 1 … 11, so row i is hour i of the half day.
            val hourLabel = { row: Int -> if (row == 0) "12" else row.toString() }
            ScrollDrum(
                count = 12,
                index = shown.hour % 12,
                first = 0,
                label = hourLabel,
                spoken = hourLabel,
                description = hourDescription,
                enabled = enabled,
                width = SIZE_PICKER_DRUM_WIDTH.dp,
                onIndexChange = { pick(shown.withHour(it + afternoon)) },
            )
        }
        NumericText(
            text = ":",
            role = NumericRole.Inline,
            modifier = Modifier.width(ColdfrontTheme.spacing.lg),
            color = ColdfrontTheme.colors.fg.forState(enabled),
            textAlign = TextAlign.Center,
        )
        NumberDrum(shown.minute, 0..59, minuteDescription, enabled) { pick(shown.withMinute(it)) }
        if (!is24Hour) {
            val periods = DateFormatSymbols.getInstance(LocalConfiguration.current.locales[0]).amPmStrings
            Spacer(Modifier.width(ColdfrontTheme.spacing.sm))
            ScrollDrum(
                count = 2,
                index = afternoon / 12,
                first = 0,
                label = { periods[it] },
                spoken = { periods[it] },
                description = periodDescription,
                enabled = enabled,
                width = SIZE_PICKER_WORD_DRUM_WIDTH.dp,
                onIndexChange = { pick(shown.withHour(shown.hour % 12 + 12 * it)) },
            )
        }
    }
}

/** A date picker's three drums. */
private enum class DateUnit { Day, Month, Year }

/**
 * The drums in the order [locale]'s medium date pattern names their units (COMP-240): month, day,
 * year in `en-US`; day, month, year in `en-GB`. A unit the pattern does not name goes last.
 */
private fun dateOrder(locale: Locale): List<DateUnit> {
    val pattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(FormatStyle.MEDIUM, null, IsoChronology.INSTANCE, locale)
    fun position(vararg letters: Char) = letters.map { pattern.indexOf(it) }.filter { it >= 0 }.minOrNull() ?: Int.MAX_VALUE
    return listOf(DateUnit.Day to position('d'), DateUnit.Month to position('M', 'L'), DateUnit.Year to position('y', 'u'))
        .sortedBy { it.second }
        .map { it.first }
}

/**
 * This date, or [min] or [max] when it is past that end. Kotlin's `coerceIn` does not apply:
 * `LocalDate` is `Comparable<ChronoLocalDate>`, not `Comparable<LocalDate>`.
 */
private fun LocalDate.within(min: LocalDate, max: LocalDate): LocalDate = when {
    isBefore(min) -> min
    isAfter(max) -> max
    else -> this
}
