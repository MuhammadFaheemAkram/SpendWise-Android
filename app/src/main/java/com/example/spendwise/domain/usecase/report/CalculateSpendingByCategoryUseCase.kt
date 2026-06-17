package com.example.spendwise.domain.usecase.report

import com.example.spendwise.domain.model.CategorySpending
import com.example.spendwise.domain.repository.ReportRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class CalculateSpendingByCategoryUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
) {
    operator fun invoke(month: String): Flow<List<CategorySpending>> =
        reportRepository.observeSpendingByCategory(month)
}
