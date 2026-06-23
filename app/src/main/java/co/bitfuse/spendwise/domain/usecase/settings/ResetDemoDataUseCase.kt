package co.bitfuse.spendwise.domain.usecase.settings

import co.bitfuse.spendwise.domain.repository.DemoDataRepository
import co.bitfuse.spendwise.domain.repository.SettingsRepository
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
