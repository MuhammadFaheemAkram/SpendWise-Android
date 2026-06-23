package co.bitfuse.spendwise.domain.usecase.report

import co.bitfuse.spendwise.domain.model.MonthlyReport
import co.bitfuse.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GenerateMonthlyReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    operator fun invoke(month: String): Flow<MonthlyReport> =
        reportRepository.observeMonthlyReport(month)
}
