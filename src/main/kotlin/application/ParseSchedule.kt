package uk.co.suskins.application

import uk.co.suskins.domain.CronField
import uk.co.suskins.domain.expand

internal fun splitCronLine(line: String): List<String> {
    val parts = line.trim().split(" ")
    require(parts.size == CronField.entries.size + 1) { "Five time arguments required" }
    return parts
}

internal fun parseSchedule(line: String): Schedule {
    val parts = splitCronLine(line)
    return Schedule(CronField.entries.map { it.expand(parts[it.ordinal]) }, parts.last())
}

internal class Schedule(values: List<List<Int>>, val command: String) {
    private val fields = values.map { it.toList() }

    fun values(field: CronField): List<Int> = fields[field.ordinal].toList()
}
