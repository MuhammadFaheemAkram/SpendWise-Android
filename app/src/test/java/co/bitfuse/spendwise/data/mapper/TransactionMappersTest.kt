package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.data.transaction.TransactionDto
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionMappersTest {
    private val dto = TransactionDto(
        id = "9f1c",
        title = "Grocery market",
        amount = "84.20",
        currency = "USD",
        type = "EXPENSE",
        categoryId = "cat",
        accountId = "acct",
        occurredAt = "2026-11-05T12:00:00Z",
        note = null,
        createdAt = "2026-11-05T12:00:01Z",
        updatedAt = "2026-11-05T12:00:01Z",
    )

    @Test
    fun serverJsonBecomesAnExactDomainModel() {
        val transaction = dto.toEntity().toDomain()

        assertEquals(Money.of("84.20", "USD"), transaction.amount)
        assertEquals(TransactionType.EXPENSE, transaction.type)
        assertEquals(1_793_880_000_000L, transaction.date) // 2026-11-05 12:00 UTC
    }

    @Test
    fun anyOffsetIsTheSameMoment() {
        // 17:00 in Karachi (+05:00) is 12:00 UTC: the same epoch millis.
        assertEquals("2026-11-05T12:00:00Z".isoToEpochMillis(), "2026-11-05T17:00:00+05:00".isoToEpochMillis())
    }

    @Test
    fun requestSendsAStringAmountAndAnIsoTime() {
        val request = dto.toEntity().toDomain().toRequest()

        assertEquals("84.20", request.amount)
        assertEquals("2026-11-05T12:00:00Z", request.occurredAt)
        assertEquals("EXPENSE", request.type)
    }
}
