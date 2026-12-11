package uk.co.suskins.adapters

import uk.co.suskins.application.Schedule
import uk.co.suskins.domain.CronField

internal fun formatSchedule(schedule: Schedule): String =
    (CronField.entries.map { row(it.label, formatValues(schedule.values(it))) } +
        row("command", schedule.command)).joinToString("\n").trimIndent()

internal fun formatValues(values: List<Int>): String = values.joinToString(" ")

// A newline inside the command can affect the original template's common indentation.
private fun row(label: String, value: String): String = "            " + label.padEnd(15) + value

private val CronField.label: String
    get() = when (this) {
        CronField.MINUTE -> "minute"
        CronField.HOUR -> "hour"
        CronField.DAY_OF_MONTH -> "day of month"
        CronField.MONTH -> "month"
        CronField.DAY_OF_WEEK -> "day of week"
    }
