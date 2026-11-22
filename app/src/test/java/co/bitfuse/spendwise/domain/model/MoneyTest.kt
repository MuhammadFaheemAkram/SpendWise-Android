package co.bitfuse.spendwise.domain.model

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyTest {
    @Test
    fun decimalsAreExact() {
        // With Double: 0.1 + 0.2 == 0.30000000000000004
        val sum = Money.of("0.10", "USD") + Money.of("0.20", "USD")

        assertEquals(Money.of("0.30", "USD"), sum)
        assertEquals("0.30", sum.toApiString())
    }

    @Test
    fun equalityIgnoresTrailingZeros() {
        // BigDecimal("1.0") != BigDecimal("1.00"), but Money normalizes to 2 decimals.
        assertNotEquals(BigDecimal("1.0"), BigDecimal("1.00"))
        assertEquals(Money(BigDecimal("1.0"), "USD"), Money(BigDecimal("1.00"), "USD"))
        assertEquals(Money(BigDecimal("1.0"), "USD").hashCode(), Money(BigDecimal("1.00"), "USD").hashCode())
    }

    @Test
    fun differentCurrenciesCannotBeAdded() {
        assertThrows(IllegalArgumentException::class.java) {
            Money.of("1", "USD") + Money.of("1", "EUR")
        }
    }

    @Test
    fun apiStringIsPlainDigits() {
        assertEquals("1000000.00", Money(BigDecimal("1E+6"), "USD").toApiString())
        assertEquals("-20.00", (Money.of("100", "USD") - Money.of("120", "USD")).toApiString())
    }

    @Test
    fun parsingUserInput() {
        assertEquals(BigDecimal("84.2"), "  84.2 ".toAmountOrNull())
        assertEquals(BigDecimal("1.50"), "1.50".toAmountOrNull())
        assertEquals(BigDecimal("1.500"), "1.500".toAmountOrNull()) // trailing zero: still 2 real decimals
        assertNull("1.999".toAmountOrNull()) // a third decimal can't be stored
        assertNull("abc".toAmountOrNull())
        assertNull("".toAmountOrNull())
    }

    @Test
    fun shareOfTotal() {
        assertEquals(0.25f, BigDecimal("25.00").shareOf(BigDecimal("100.00")))
        assertEquals(0f, BigDecimal("25.00").shareOf(BigDecimal.ZERO)) // no division by zero
    }
}
