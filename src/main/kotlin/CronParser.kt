package uk.co.suskins

import uk.co.suskins.adapters.formatSchedule
import uk.co.suskins.adapters.formatValues
import uk.co.suskins.application.parseSchedule
import uk.co.suskins.application.splitCronLine
import uk.co.suskins.domain.CronField
import uk.co.suskins.domain.expand

fun parse(inputString: String): String = formatSchedule(parseSchedule(inputString))

fun parseInput(inputString: String): Input {
    val parts = splitCronLine(inputString)
    val (minute, hour, dayOfMonth, month, dayOfWeek) = parts
    return Input(minute, hour, dayOfMonth, month, dayOfWeek, parts.last())
}

class Input(
    private val minute: String,
    private val hour: String,
    private val dayOfMonth: String,
    private val month: String,
    private val dayOfWeek: String,
    private val command: String,
) {
    fun parseMinutes() = formatValues(CronField.MINUTE.expand(minute))
    fun parseHours() = formatValues(CronField.HOUR.expand(hour))
    fun parseDayOfMonth() = formatValues(CronField.DAY_OF_MONTH.expand(dayOfMonth))
    fun parseMonth() = formatValues(CronField.MONTH.expand(month))
    fun parseDayOfWeek() = formatValues(CronField.DAY_OF_WEEK.expand(dayOfWeek))
    fun parseCommand() = command
}
