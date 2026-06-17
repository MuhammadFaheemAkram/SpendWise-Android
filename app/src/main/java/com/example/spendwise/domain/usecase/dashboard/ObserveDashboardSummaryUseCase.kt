package com.example.spendwise.domain.usecase.dashboard

import com.example.spendwise.domain.model.DashboardSummary
import com.example.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveDashboardSummaryUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    operator fun invoke(month: String): Flow<DashboardSummary> =
        dashboardRepository.observeDashboardSummary(month)
}
