package com.jeevandaka.hisab.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

/** Plain unit tests for the two small functions behind [Avatar]. No phone needed. */
class AvatarTest {

    @Test
    fun `initial is the first letter, in capitals`() {
        assertEquals("J", initialOf("jeevan"))
        assertEquals("R", initialOf("  Riya Sharma "))
        assertEquals("É", initialOf("élodie"))
    }

    @Test
    fun `an empty name shows a question mark`() {
        assertEquals("?", initialOf(""))
        assertEquals("?", initialOf("   "))
    }

    @Test
    fun `a name that starts with an emoji keeps the whole emoji`() {
        // The emoji takes two Java chars. Taking only the first would show a broken symbol.
        assertEquals("😀", initialOf("😀 Sam"))
    }

    @Test
    fun `the same ID always gets the same colour`() {
        // "a".hashCode() is 97 on every phone, and 97 mod 4 is 1: the indigo avatar.
        assertEquals(1, avatarColorIndex("a", 4))
        assertEquals(avatarColorIndex("jeevan", 4), avatarColorIndex("jeevan", 4))
    }

    @Test
    fun `an ID with a negative hash code still gets a real colour`() {
        // "member-1".hashCode() is -649440834. With % the index would be -2 and crash.
        assertEquals(2, avatarColorIndex("member-1", 4))
        // The one string famous for hashing to Int.MIN_VALUE, where abs() stays negative.
        assertEquals(Int.MIN_VALUE, "polygenelubricants".hashCode())
        assertEquals(0, avatarColorIndex("polygenelubricants", 4))
        assertEquals(1, avatarColorIndex("polygenelubricants", 3))
    }
}
