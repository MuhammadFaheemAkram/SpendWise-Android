package co.bitfuse.spendwise.data.repository

import co.bitfuse.spendwise.domain.repository.DemoDataRepository
import javax.inject.Inject

class DemoDataRepositoryImpl @Inject constructor(
    private val demoDataSeeder: DemoDataSeeder,
) : DemoDataRepository {
    override suspend fun resetDemoData() {
        demoDataSeeder.resetDemoData()
    }
}
