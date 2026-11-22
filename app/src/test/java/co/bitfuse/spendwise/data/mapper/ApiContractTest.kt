package co.bitfuse.spendwise.data.mapper

import co.bitfuse.spendwise.data.account.AccountDto
import co.bitfuse.spendwise.data.budget.BudgetDto
import co.bitfuse.spendwise.data.report.DashboardDto
import co.bitfuse.spendwise.data.report.MonthlyReportDto
import co.bitfuse.spendwise.data.settings.SettingsDto
import co.bitfuse.spendwise.data.sync.DataChangesRepositoryImpl
import co.bitfuse.spendwise.data.transaction.RecurringTransactionDto
import co.bitfuse.spendwise.di.NetworkModule
import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.model.RecurrenceFrequency
import co.bitfuse.spendwise.domain.usecase.budget.CalculateBudgetProgressUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * CONTRACT TESTS (Phase 8B): the JSON files in src/test/resources/api/ are
 * REAL responses recorded from the SpendWise API (demo user, November 2026).
 * Each test decodes one with the app's own Json setup and maps it, so if the
 * API renames a field or changes a type, these tests fail here, not on a
 * user's phone.
 *
 * To re-record: run the API, log in as the demo user, and save the
 * responses of the endpoints named in each test.
 */
class ApiContractTest {
    private val json = NetworkModule.provideJson()

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource("api/$name.json")) { "missing fixture $name" }.readText()

    @Test
    fun dashboard() {
        val dashboard = json.decodeFromString(DashboardDto.serializer(), fixture("dashboard"))
        val summary = dashboard.toDomain()
        val spending = dashboard.spendingDomain()

        assertEquals(Money.of("6200.00", "USD"), summary.totalIncome)
        assertEquals(Money.of("1324.20", "USD"), summary.totalExpense)
        assertEquals(Money.of("4875.80", "USD"), summary.balance)
        // The server's rule: limits (2620.00) minus spending in BUDGETED categories (1324.20).
        assertEquals(Money.of("1295.80", "USD"), summary.remainingBudget)
        assertEquals("Bills", summary.topCategoryName)
        assertEquals(listOf("Bills", "Food", "Transport"), spending.map { it.categoryName })
        assertEquals(5, summary.recentTransactions.size)
    }

    @Test
    fun monthlyReport() {
        val report = json.decodeFromString(MonthlyReportDto.serializer(), fixture("monthly_report")).toDomain()

        assertEquals("2026-11", report.month)
        assertEquals(Money.of("4875.80", "USD"), report.netBalance)
        assertEquals("Monthly salary", report.highestTransaction?.title)
        assertEquals(Money.of("5200.00", "USD"), report.highestTransaction?.amount)
        assertEquals("Bills", report.topSpendingCategory?.categoryName)
    }

    @Test
    fun budgetsWithTheServersSpent() {
        val budgets = json.decodeFromString(
            kotlinx.serialization.builtins.ListSerializer(BudgetDto.serializer()),
            fixture("budgets"),
        ).map { it.toEntity().toDomain() }

        val progress = CalculateBudgetProgressUseCase()(budgets, categories = emptyList())

        assertEquals(4, budgets.size)
        assertEquals(Money.of("1200.00", "USD"), progress.first().spent) // Bills: 1200 of 1450
        assertEquals(0.8276f, progress.first().progress, 0.0001f)
        assertFalse(progress.first().isOverBudget)
    }

    @Test
    fun recurringRuleDatesSurviveTheRoundTrip() {
        val rules = json.decodeFromString(
            kotlinx.serialization.builtins.ListSerializer(RecurringTransactionDto.serializer()),
            fixture("recurring"),
        ).map { it.toEntity().toDomain() }
        val rent = rules.single { it.title == "Apartment rent" }

        assertEquals(RecurrenceFrequency.MONTHLY, rent.frequency)
        assertEquals(Money.of("1200.00", "USD"), rent.amount)
        // A calendar date -> local midnight millis -> back to the same date.
        assertEquals("2026-12-01", rent.nextRunDate.epochMillisToLocalDate())
        // A new rule's first run becomes its startDate...
        assertEquals("2026-12-01", rent.toCreateRequest().startDate)
        // ...but an EDIT sends no date at all, so the server keeps the schedule.
        val updateJson = json.encodeToString(
            co.bitfuse.spendwise.data.transaction.RecurringUpdateRequestDto.serializer(),
            rent.toUpdateRequest(),
        )
        assertNull(json.parseToJsonElement(updateJson).jsonObject["startDate"])
    }

    @Test
    fun accountsCarryTheServersBalances() {
        val accounts = json.decodeFromString(
            kotlinx.serialization.builtins.ListSerializer(AccountDto.serializer()),
            fixture("accounts"),
        ).map { it.toEntity().toBalance() }
        val bank = accounts.single { it.account.name == "Bank" }

        assertEquals(Money.of("3700.00", "USD"), bank.account.balance) // opening balance
        assertEquals(Money.of("6200.00", "USD"), bank.income)
        assertEquals(Money.of("1200.00", "USD"), bank.expenses)
        assertEquals(Money.of("8700.00", "USD"), bank.calculatedBalance) // 3700 + 6200 - 1200
    }

    @Test
    fun settings() {
        val settings = json.decodeFromString(SettingsDto.serializer(), fixture("settings"))

        assertEquals("USD", settings.currency)
        assertEquals(1, settings.budgetStartDay)
    }

    @Test
    fun everyWriteBumpsTheDataVersion() = runTest {
        val changes = DataChangesRepositoryImpl()
        val before = changes.observeVersion().first()

        changes.markChanged()
        changes.markChanged()

        assertEquals(before + 2, changes.observeVersion().first())
    }
}
