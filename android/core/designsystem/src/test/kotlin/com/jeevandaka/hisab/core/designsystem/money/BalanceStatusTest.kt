package com.jeevandaka.hisab.core.designsystem.money

import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceStatusTest {

    @Test
    fun `one paisa above zero means you are owed`() {
        assertEquals(BalanceStatus.YouAreOwed, BalanceStatus.of(1))
        assertEquals(BalanceStatus.YouAreOwed, BalanceStatus.of(Long.MAX_VALUE))
    }

    @Test
    fun `one paisa below zero means you owe`() {
        assertEquals(BalanceStatus.YouOwe, BalanceStatus.of(-1))
        assertEquals(BalanceStatus.YouOwe, BalanceStatus.of(Long.MIN_VALUE))
    }

    @Test
    fun `zero means settled`() {
        assertEquals(BalanceStatus.Settled, BalanceStatus.of(0))
    }
}
