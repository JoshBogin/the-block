package com.openlane.theblock.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {

    @Test
    fun `VO-05 zero is accepted`() {
        assertEquals(0L, Money(0).dollars)
        assertEquals(Money.Zero, Money(0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `VO-05 negative is rejected`() {
        Money(-1)
    }

    @Test
    fun `VO-05 addition sums dollars`() {
        assertEquals(Money(21_250), Money(21_000) + Money(250))
    }

    @Test
    fun `VO-05 comparison orders by dollars`() {
        assertTrue(Money(100) < Money(101))
        assertTrue(Money(500) > Money(499))
        assertEquals(0, Money(250).compareTo(Money(250)))
    }
}
