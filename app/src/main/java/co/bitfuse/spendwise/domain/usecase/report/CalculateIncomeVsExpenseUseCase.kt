package co.bitfuse.spendwise.domain.usecase.report

import co.bitfuse.spendwise.domain.model.Money
import co.bitfuse.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class CalculateIncomeVsExpenseUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    operator fun invoke(month: String): Flow<Pair<Money, Money>> =
        reportRepository.observeIncomeVsExpense(month)
}
