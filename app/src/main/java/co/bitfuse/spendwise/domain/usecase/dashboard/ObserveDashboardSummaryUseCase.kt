package co.bitfuse.spendwise.domain.usecase.dashboard

import co.bitfuse.spendwise.domain.model.DashboardSummary
import co.bitfuse.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveDashboardSummaryUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    operator fun invoke(month: String): Flow<DashboardSummary> =
        dashboardRepository.observeDashboardSummary(month)
}
