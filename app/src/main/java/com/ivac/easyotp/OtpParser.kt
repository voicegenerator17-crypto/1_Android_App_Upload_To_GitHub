package com.ivac.easyotp

object OtpParser {
    private val WORD_TO_DIGIT = mapOf(
        "zero" to "0", "oh" to "0", "one" to "1", "two" to "2", "three" to "3",
        "four" to "4", "five" to "5", "six" to "6", "seven" to "7", "eight" to "8", "nine" to "9"
    )

    fun isStrictIvacbdMessage(body: String, sender: String = ""): Boolean {
        return body.contains("ivacbd", ignoreCase = true) ||
            sender.contains("ivacbd", ignoreCase = true)
    }

    fun extractOtp(body: String): String? {
        if (body.isBlank()) return null
        val wordPattern = Regex(
            "(?i)\\b(zero|oh|one|two|three|four|five|six|seven|eight|nine)" +
            "(?:[\\s_\\-,.]+(zero|oh|one|two|three|four|five|six|seven|eight|nine)){3,7}\\b"
        )
        wordPattern.find(body)?.let { match ->
            val tokens = Regex("[a-zA-Z]+").findAll(match.value)
                .mapNotNull { WORD_TO_DIGIT[it.value.lowercase()] }.toList()
            if (tokens.size >= 4) return tokens.joinToString("")
        }
        Regex("\\b(\\d{6})\\b").find(body)?.let { return it.groupValues[1] }
        Regex("\\b(\\d(?:[\\s_\\-]+\\d){5})\\b").find(body)?.let {
            return it.groupValues[1].replace(Regex("[^0-9]"), "")
        }
        return Regex("\\b(\\d{4,8})\\b").find(body)?.groupValues?.get(1)
    }
}
