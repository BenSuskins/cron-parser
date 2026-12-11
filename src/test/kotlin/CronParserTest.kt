import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import uk.co.suskins.Input
import uk.co.suskins.parse
import uk.co.suskins.parseInput
import kotlin.test.assertEquals

class CronParserTest {
    @Test
    fun `formats the complete schedule in CLI order`() {
        assertEquals(
            """
            minute         0 15 30 45
            hour           0
            day of month   1 15
            month          1 2 3 4 5 6 7 8 9 10 11 12
            day of week    1 2 3 4 5
            command        /usr/bin/find
            """.trimIndent(),
            parse("*/15 0 1,15 * 1-5 /usr/bin/find"),
        )
    }

    @Test
    fun `expands literals wildcards steps ranges and lists for every field`() {
        val fields = listOf(
            0..59 to 15,
            0..23 to 12,
            1..31 to 15,
            1..12 to 6,
            1..7 to 3,
        )
        fields.forEachIndexed { index, (bounds, step) ->
            val low = bounds.first
            val high = bounds.last
            val lastInRange = low + 2
            val cases = listOf(
                "$high" to listOf(high),
                "*" to bounds.toList(),
                "*/$step" to (bounds step step).toList(),
                "$low-$lastInRange" to (low..lastInRange).toList(),
                "$high,$low,$high" to listOf(high, low),
            )
            cases.forEach { (expression, expected) ->
                assertEquals(expected.joinToString(" "), fieldValue(index, expression), "field $index: $expression")
            }
        }
    }

    @Test
    fun `rejects numbers outside each field's bounds`() {
        val fields = listOf(0..59, 0..23, 1..31, 1..12, 1..7)
        fields.forEachIndexed { index, bounds ->
            val high = bounds.last + 1
            for (expression in listOf("$high", "${bounds.first}-$high", "${bounds.first},$high")) {
                assertEquals("Invalid argument $high", assertThrows<IllegalArgumentException> {
                    fieldValue(index, expression)
                }.message)
            }
        }
        for (index in 2..4) {
            assertEquals("Invalid argument 0", assertThrows<IllegalArgumentException> {
                fieldValue(index, "0")
            }.message)
        }
    }

    @Test
    fun `keeps the existing grammar edge cases`() {
        assertEquals("", fieldValue(0, "5-1"))
        assertEquals("0 15 30 45", fieldValue(0, "5/15"))
        assertThrows<IllegalArgumentException> { fieldValue(0, "*/0") }
        assertThrows<NumberFormatException> { fieldValue(0, "1,2-4") }
    }

    @Test
    fun `trims outside whitespace and treats the command as text`() {
        val input = "15,15,16,17,18 0 1 1 1 ./hello/world"
        assertEquals(parse(input), parse("   $input    "))
        assertEquals("15 16 17 18", fieldValue(0, "15,15,16,17,18"))
        assertEquals("command        ./hello/world", parse(input).lineSequence().last())
        assertEquals("command        helloworld", parse("1 1 1 1 1 helloworld").lineSequence().last())
    }

    @Test
    fun `requires five time fields and one space delimited command`() {
        for (line in listOf("1 1 1 /bin/find", "1 1 1 1 1 1 /bin/find", "1 1 1 1 1 echo hello", "1  1 1 1 1 echo")) {
            assertEquals("Five time arguments required", assertThrows<IllegalArgumentException> {
                parse(line)
            }.message)
        }
    }

    @Test
    fun `keeps the old formatter's newline behavior for a command token`() {
        val result = parse("1 1 1 1 1 first\r\nsecond")
        assertEquals(
            "            minute         1\n" +
                "            hour           1\n" +
                "            day of month   1\n" +
                "            month          1\n" +
                "            day of week    1\n" +
                "            command        first\nsecond",
            result,
        )
    }

    @Test
    fun `preserves the public Input constructor and per field lazy parsing`() {
        val input = Input("not-a-number", "0", "1,15", "1", "*/3", "run")
        assertEquals("0", input.parseHours())
        assertEquals("1 15", input.parseDayOfMonth())
        assertEquals("1", input.parseMonth())
        assertEquals("1 4 7", input.parseDayOfWeek())
        assertEquals("run", input.parseCommand())
        assertThrows<NumberFormatException> { input.parseMinutes() }

        val split = parseInput("*/15 0 1 1 1 run")
        assertEquals("0 15 30 45", split.parseMinutes())
        assertEquals("run", split.parseCommand())
    }

    private fun fieldValue(index: Int, expression: String): String {
        val fields = MutableList(5) { "1" }.apply { this[index] = expression }
        return parse((fields + "run").joinToString(" ")).lineSequence().elementAt(index).drop(15)
    }
}
