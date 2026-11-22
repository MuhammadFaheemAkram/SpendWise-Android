package co.bitfuse.spendwise.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Phase 8B: "the user's data changed on the server".
 *
 * Dashboard, reports, budget progress and account balances are CALCULATED
 * by the server, so after the user adds a transaction those screens must ask
 * again. Every successful write bumps a version number; those screens
 * refresh when it changes. (Same idea as observeCatalogVersion in the
 * MovieExplorer app.)
 */
interface DataChangesRepository {
    fun observeVersion(): Flow<Long>
}
