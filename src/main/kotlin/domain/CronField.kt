package uk.co.suskins.domain

internal enum class CronField(val bounds: IntRange) {
    MINUTE(0..59),
    HOUR(0..23),
    DAY_OF_MONTH(1..31),
    MONTH(1..12),
    DAY_OF_WEEK(1..7),
}

internal fun CronField.expand(expression: String): List<Int> {
    val candidates: Iterable<Int> = when {
        expression == "*" -> bounds
        "/" in expression -> bounds step expression.split("/")[1].toInt()
        "-" in expression -> {
            val parts = expression.split("-")
            parts[0].toInt()..parts[1].toInt()
        }
        "," in expression -> expression.split(",").map(String::toInt)
        else -> listOf(expression.toInt())
    }

    return candidates.onEach { require(it in bounds) { "Invalid argument $it" } }.distinct()
}
