package com.example.spendwise.domain.usecase.settings

import com.example.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateThemeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.updateDarkMode(enabled)
    }
}
