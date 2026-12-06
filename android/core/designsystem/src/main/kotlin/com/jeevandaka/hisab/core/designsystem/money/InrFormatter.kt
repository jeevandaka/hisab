package com.jeevandaka.hisab.core.designsystem.money

/**
 * Turns an amount in paise (1 rupee = 100 paise) into text, at the last moment, on screen.
 *
 * Money is always a `Long` of paise, never a `Double`: a `Double` can't hold 0.1 exactly.
 * We don't use Java's `NumberFormat`, because on a laptop's Java, where unit tests run, it
 * groups digits in threes (₹100,000), while a phone groups them the Indian way (₹1,00,000).
 * A test must give the same answer as the phone, so this small object does it by hand.
 *
 * Both functions are pure: the same input always gives the same output.
 */
object InrFormatter {
    private const val RUPEE = "₹"

    // The real minus sign (U+2212). It's longer than a hyphen and lines up with the digits.
    private const val MINUS = "\u2212"

    /**
     * The amount as people read it: "₹13,200", "₹333.34", "₹1,00,000" or "−₹900".
     * Whole rupees show no decimals. With [withSign] false, negative amounts lose their minus
     * sign, for labels whose words already say which way the money goes ("you owe ₹900").
     */
    fun format(paise: Long, withSign: Boolean = true): String {
        val magnitude = paise.magnitude()
        val rupees = groupIndian((magnitude / 100uL).toString())
        val rest = (magnitude % 100uL).toInt()
        val amount = if (rest == 0) {
            "$RUPEE$rupees"
        } else {
            "$RUPEE$rupees.${rest.toString().padStart(2, '0')}"
        }
        return if (withSign && paise < 0) "$MINUS$amount" else amount
    }

    /**
     * The amount as TalkBack should say it: "13200 rupees", "333 rupees 34 paise",
     * "1 rupee" or "minus 900 rupees".
     *
     * The digits have no commas on purpose: every text-to-speech voice reads plain digits
     * correctly, while some read "1,00,000" digit by digit. English only for now; Hindi
     * (Week 25) will move these words into string resources.
     */
    fun spoken(paise: Long, withSign: Boolean = true): String {
        val magnitude = paise.magnitude()
        val rupees = magnitude / 100uL
        val rest = (magnitude % 100uL).toInt()
        val words = when {
            rest == 0 -> rupeeWords(rupees)
            rupees == 0uL -> paiseWords(rest)
            else -> "${rupeeWords(rupees)} ${paiseWords(rest)}"
        }
        return if (withSign && paise < 0) "minus $words" else words
    }

    /** "1234567" becomes "12,34,567": the last three digits, then groups of two. */
    private fun groupIndian(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val pairs = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        return "$pairs,$lastThree"
    }

    private fun rupeeWords(rupees: ULong): String =
        if (rupees == 1uL) "1 rupee" else "$rupees rupees"

    private fun paiseWords(paise: Int): String = if (paise == 1) "1 paisa" else "$paise paise"

    /**
     * The size of the amount without its sign, as an unsigned number. The classic trap:
     * `Long.MIN_VALUE` has no positive `Long` (`-Long.MIN_VALUE` is still negative), but its
     * size fits in a `ULong`.
     */
    private fun Long.magnitude(): ULong = if (this < 0) (-(this + 1)).toULong() + 1uL else toULong()
}
