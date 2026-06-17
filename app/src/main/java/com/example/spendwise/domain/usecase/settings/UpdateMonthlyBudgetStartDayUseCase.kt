package com.example.spendwise.domain.usecase.settings

import com.example.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateMonthlyBudgetStartDayUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(day: Int) {
        settingsRepository.updateMonthlyBudgetStartDay(day)
    }
}
