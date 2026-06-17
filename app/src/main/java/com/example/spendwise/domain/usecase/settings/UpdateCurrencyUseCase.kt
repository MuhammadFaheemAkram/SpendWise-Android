package com.example.spendwise.domain.usecase.settings

import com.example.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateCurrencyUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(currencyCode: String) {
        settingsRepository.updateCurrency(currencyCode)
    }
}
