package co.bitfuse.spendwise.domain.usecase.report

import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class CalculateSpendingByCategoryUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    operator fun invoke(month: String): Flow<List<CategorySpending>> =
        reportRepository.observeSpendingByCategory(month)
}
