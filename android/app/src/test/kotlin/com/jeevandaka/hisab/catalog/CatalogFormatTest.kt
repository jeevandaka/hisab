package com.jeevandaka.hisab.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogFormatTest {

    @Test
    fun `hex gives six upper-case digits`() {
        assertEquals("#4F46E5", Color(0xFF4F46E5).hex())
        assertEquals("#FFFFFF", Color.White.hex())
        // Leading zeros are kept: 0x00000A is "00000A", not "A".
        assertEquals("#00000A", Color(0xFF00000A).hex())
    }

    @Test
    fun `ratios round down, so a fail never looks like a pass`() {
        assertEquals("4.4:1", ratioText(4.4999))
        assertEquals("4.5:1", ratioText(4.5))
        assertEquals("17.7:1", ratioText(17.74))
        assertEquals("21.0:1", ratioText(21.0))
    }

    @Test
    fun `type spec reads the size, line height and weight from the style`() {
        val body = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
        assertEquals("Body · 15/22 · Regular", typeSpec("Body", body))

        val label = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
        assertEquals("Label · 13/18 · Medium", typeSpec("Label", label))
    }

    @Test
    fun `amount styles say they use tabular figures`() {
        val display = TextStyle(
            fontSize = 40.sp,
            lineHeight = 48.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
        )
        assertEquals("Display · 40/48 · Bold · tabular figures", typeSpec("Display", display))
    }

    @Test
    fun `a style without sizes or weight still gives a label`() {
        assertEquals("Plain · ?/? · Regular", typeSpec("Plain", TextStyle()))
    }
}
