package co.bitfuse.spendwise.domain.usecase.dashboard

import co.bitfuse.spendwise.domain.model.CategorySpending
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSpendingByCategoryUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    operator fun invoke(month: String): Flow<List<CategorySpending>> =
        dashboardRepository.observeSpendingByCategory(month)
}
