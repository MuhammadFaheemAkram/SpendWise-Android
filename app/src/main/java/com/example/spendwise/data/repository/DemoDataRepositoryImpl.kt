package com.example.spendwise.data.repository

import com.example.spendwise.domain.repository.DemoDataRepository
import javax.inject.Inject

class DemoDataRepositoryImpl @Inject constructor(
    private val demoDataSeeder: DemoDataSeeder,
) : DemoDataRepository {
    override suspend fun resetDemoData() {
        demoDataSeeder.resetDemoData()
    }
}
