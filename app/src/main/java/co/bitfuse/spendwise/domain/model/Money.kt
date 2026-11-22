package co.bitfuse.spendwise.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * An exact amount of money in one currency (Phase 8: BigDecimal instead of Double).
 *
 * WHY NOT Double: binary floating point can't store most decimal fractions,
 * so `0.1 + 0.2 == 0.30000000000000004`. Sums of many transactions drift by
 * cents. The SpendWise API stores NUMERIC(12,2) and sends amounts as JSON
 * STRINGS ("84.20"), and BigDecimal keeps them exact on the phone too.
 *
 * WHY A CLASS AND NOT A DATA CLASS: `BigDecimal.equals` compares the SCALE as
 * well as the value, so `BigDecimal("1.0") != BigDecimal("1.00")`. A data
 * class would inherit that surprise. Here every amount is stored with exactly
 * 2 decimals (the API's scale), so equal amounts are always equal Money.
 * (`compareTo` ignores scale, `equals` doesn't: a classic Java/Kotlin gotcha.)
 */
class Money(amount: BigDecimal, val currency: String) {

    /** Always 2 decimals: 84.2 -> 84.20, 100 -> 100.00. */
    val amount: BigDecimal = amount.setScale(SCALE, RoundingMode.HALF_EVEN)

    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add money with different currencies." }
        return Money(amount + other.amount, currency)
    }

    operator fun minus(other: Money): Money {
        require(currency == other.currency) { "Cannot subtract money with different currencies." }
        return Money(amount - other.amount, currency)
    }

    operator fun unaryMinus(): Money = Money(amount.negate(), currency)

    fun isZero(): Boolean = amount.signum() == 0

    fun isNegative(): Boolean = amount.signum() < 0

    /** The API's format: "84.20" (plain digits, never "8.42E+1"). */
    fun toApiString(): String = amount.toPlainString()

    fun copy(amount: BigDecimal = this.amount, currency: String = this.currency): Money = Money(amount, currency)

    override fun equals(other: Any?): Boolean =
        other is Money && amount == other.amount && currency == other.currency

    override fun hashCode(): Int = 31 * amount.hashCode() + currency.hashCode()

    override fun toString(): String = "Money(${amount.toPlainString()} $currency)"

    companion object {
        const val SCALE = 2

        fun zero(currency: String = "USD"): Money = Money(BigDecimal.ZERO, currency)

        /** Money.of("84.20", "USD"): from the API's string, or from a form field. */
        fun of(amount: String, currency: String): Money = Money(BigDecimal(amount.trim()), currency)
    }
}

/** Sum a list of Money in one currency (Kotlin's sumOf works on BigDecimal). */
fun List<Money>.sum(currency: String): Money {
    var total = Money.zero(currency)
    for (money in this) {
        total += money
    }
    return total
}

/**
 * Parse an amount typed by the user: "84.2" -> 84.2.
 * null for "", "abc", or more than 2 decimals ("1.999"): the API stores
 * cents, so a third decimal can't be saved.
 */
fun String.toAmountOrNull(): BigDecimal? {
    val parsed = trim().toBigDecimalOrNull() ?: return null
    if (parsed.stripTrailingZeros().scale() > Money.SCALE) return null
    return parsed
}

/**
 * This amount's share of a total, as a Float for a progress bar or pie chart:
 * 25.00 of 100.00 -> 0.25. A Float is fine HERE: it's a picture, not money.
 */
fun BigDecimal.shareOf(total: BigDecimal): Float =
    if (total.signum() > 0) divide(total, 4, RoundingMode.HALF_EVEN).toFloat() else 0f
