package com.jeevandaka.hisab.core.designsystem.money

import org.junit.Assert.assertEquals
import org.junit.Test

class InrFormatterTest {

    @Test
    fun `whole rupees have no decimals`() {
        assertEquals("₹0", InrFormatter.format(0))
        assertEquals("₹100", InrFormatter.format(10_000))
        assertEquals("₹1,000", InrFormatter.format(100_000))
        assertEquals("₹13,200", InrFormatter.format(1_320_000))
    }

    @Test
    fun `paise show two decimals`() {
        assertEquals("₹0.05", InrFormatter.format(5))
        assertEquals("₹0.50", InrFormatter.format(50))
        assertEquals("₹333.34", InrFormatter.format(33_334))
    }

    @Test
    fun `digits are grouped the Indian way`() {
        assertEquals("₹99,999", InrFormatter.format(9_999_900))
        assertEquals("₹1,00,000", InrFormatter.format(10_000_000))
        assertEquals("₹12,34,567.89", InrFormatter.format(123_456_789))
        assertEquals("₹1,00,00,000", InrFormatter.format(1_000_000_000))
    }

    @Test
    fun `negative amounts get a real minus sign`() {
        assertEquals("\u2212₹900", InrFormatter.format(-90_000))
        assertEquals("\u2212₹0.01", InrFormatter.format(-1))
    }

    @Test
    fun `without the sign a negative amount shows only its size`() {
        assertEquals("₹900", InrFormatter.format(-90_000, withSign = false))
        assertEquals("₹900", InrFormatter.format(90_000, withSign = false))
    }

    @Test
    fun `the largest and smallest Long do not overflow`() {
        // -Long.MIN_VALUE doesn't fit in a Long. A naive abs() would print a second minus sign.
        assertEquals("₹92,23,37,20,36,85,47,758.07", InrFormatter.format(Long.MAX_VALUE))
        assertEquals("\u2212₹92,23,37,20,36,85,47,758.08", InrFormatter.format(Long.MIN_VALUE))
        assertEquals(
            "₹92,23,37,20,36,85,47,758.08",
            InrFormatter.format(Long.MIN_VALUE, withSign = false)
        )
    }

    @Test
    fun `spoken text uses words, not symbols`() {
        assertEquals("1200 rupees", InrFormatter.spoken(120_000))
        assertEquals("333 rupees 34 paise", InrFormatter.spoken(33_334))
        assertEquals("100000 rupees", InrFormatter.spoken(10_000_000))
        assertEquals("0 rupees", InrFormatter.spoken(0))
    }

    @Test
    fun `spoken text says one rupee and one paisa`() {
        assertEquals("1 rupee", InrFormatter.spoken(100))
        assertEquals("1 paisa", InrFormatter.spoken(1))
        assertEquals("5 paise", InrFormatter.spoken(5))
        assertEquals("1 rupee 1 paisa", InrFormatter.spoken(101))
    }

    @Test
    fun `spoken negative amounts say minus`() {
        assertEquals("minus 900 rupees", InrFormatter.spoken(-90_000))
        assertEquals("900 rupees", InrFormatter.spoken(-90_000, withSign = false))
    }
}
