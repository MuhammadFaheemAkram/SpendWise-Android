package com.example.spendwise.domain.usecase.dashboard

import com.example.spendwise.domain.repository.DashboardRepository
import javax.inject.Inject

class RefreshDashboardUseCase @Inject constructor(
    private val dashboardRepository: DashboardRepository,
) {
    suspend operator fun invoke() {
        dashboardRepository.refreshDashboard()
    }
}
