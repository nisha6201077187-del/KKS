package com.example.util

import java.util.Locale

data class ParsedFastQuery(
    val qty: Int,
    val term: String,
    val targetTableId: String? = null
)

object SmartQueryParser {
    private val wordNumbers = mapOf(
        "one" to 1, "ek" to 1, "a" to 1, "single" to 1,
        "two" to 2, "do" to 2, "to" to 2, "double" to 2,
        "three" to 3, "teen" to 3, "tin" to 3,
        "four" to 4, "char" to 4, "chaar" to 4,
        "five" to 5, "paanch" to 5, "panch" to 5,
        "six" to 6, "chhe" to 6, "che" to 6,
        "seven" to 7, "saat" to 7, "sat" to 7,
        "eight" to 8, "aath" to 8, "ath" to 8,
        "nine" to 9, "nau" to 9,
        "ten" to 10, "das" to 10
    )

    private val validTableSet = buildSet {
        (1..6).forEach { add("D$it") }
        (1..5).forEach { add("DJ$it") }
        (1..4).forEach { add("PDR$it") }
        (1..5).forEach { add("C$it") }
        (1..5).forEach { add("CT$it") }
        (1..5).forEach { add("BC$it") }
        (1..4).forEach { add("E$it") }
    }

    fun parse(rawInput: String): ParsedFastQuery {
        val cleaned = rawInput.trim().lowercase(Locale.US)
            .replace(Regex("\\s+"), " ")
        if (cleaned.isEmpty()) return ParsedFastQuery(qty = 1, term = "")

        // Check voice/text table switch command: "table d3", "dj 2", "pdr1"
        val tableRegex = Regex("^(?:table\\s+)?(pdr|dj|ct|bc|d|c|e)\\s*(\\d)$")
        val tableMatch = tableRegex.matchEntire(cleaned)
        if (tableMatch != null) {
            val candidate = (tableMatch.groupValues[1] + tableMatch.groupValues[2]).uppercase(Locale.US)
            if (candidate in validTableSet) {
                return ParsedFastQuery(qty = 1, term = "", targetTableId = candidate)
            }
        }

        val tokens = cleaned.split(" ")
        if (tokens.size >= 2) {
            val first = tokens.first()
            val numFromDigits = first.removeSuffix("x").toIntOrNull()
            val numFromWord = wordNumbers[first]
            val parsedQty = numFromDigits ?: numFromWord
            if (parsedQty != null && parsedQty in 1..50) {
                val rest = tokens.drop(1).joinToString(" ").trim()
                return ParsedFastQuery(qty = parsedQty, term = rest)
            }
        }

        return ParsedFastQuery(qty = 1, term = cleaned)
    }

    /**
     * Checks if spoken voice result mentions "add" / "Add" or quantity prefix like
     * "2 butter naan" / "do kingfisher 650" and extracts clean searchable text.
     */
    fun cleanVoiceText(spoken: String): String {
        return spoken
            .trim()
            .replace(Regex("^(add|order|send|please|give me|ek|search)\\s+", RegexOption.IGNORE_CASE)) { match ->
                if (match.groupValues[1].equals("ek", ignoreCase = true)) "1 " else ""
            }
            .trim()
    }
}
