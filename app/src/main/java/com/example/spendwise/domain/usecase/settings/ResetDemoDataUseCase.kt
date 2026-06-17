package com.example.spendwise.domain.usecase.settings

import com.example.spendwise.domain.repository.DemoDataRepository
import com.example.spendwise.domain.repository.SettingsRepository
import javax.inject.Inject

class ResetDemoDataUseCase @Inject constructor(
    private val demoDataRepository: DemoDataRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        demoDataRepository.resetDemoData()
        settingsRepository.markDemoDataInitialized(true)
    }
}
