package co.bitfuse.spendwise.domain.usecase.dashboard

import co.bitfuse.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject

class RefreshDashboardUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    suspend operator fun invoke(month: String) {
        dashboardRepository.refreshDashboard(month)
    }
}
