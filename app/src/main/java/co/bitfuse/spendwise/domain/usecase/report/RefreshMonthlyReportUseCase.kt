package co.bitfuse.spendwise.domain.usecase.report

import co.bitfuse.spendwise.domain.repository.ReportRepository
import javax.inject.Inject

class RefreshMonthlyReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    suspend operator fun invoke(month: String) {
        reportRepository.refreshMonthlyReport(month)
    }
}
