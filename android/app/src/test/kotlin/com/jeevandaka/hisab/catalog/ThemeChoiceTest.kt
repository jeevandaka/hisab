package com.jeevandaka.hisab.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeChoiceTest {

    @Test
    fun `System follows the phone`() {
        assertTrue(ThemeChoice.System.isDark(systemDark = true))
        assertFalse(ThemeChoice.System.isDark(systemDark = false))
    }

    @Test
    fun `Light and Dark ignore the phone`() {
        for (systemDark in listOf(true, false)) {
            assertFalse(ThemeChoice.Light.isDark(systemDark))
            assertTrue(ThemeChoice.Dark.isDark(systemDark))
        }
    }

    @Test
    fun `the switch lists System, Light and Dark in that order`() {
        // The switch maps a tapped position to a choice by this order.
        val expected = listOf(ThemeChoice.System, ThemeChoice.Light, ThemeChoice.Dark)
        assertEquals(expected, ThemeChoice.entries)
    }
}
