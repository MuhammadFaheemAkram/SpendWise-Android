package co.bitfuse.spendwise.data.sync

import co.bitfuse.spendwise.domain.repository.DataChangesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** @Singleton: every repository and ViewModel must share the SAME counter. */
@Singleton
class DataChangesRepositoryImpl @Inject constructor() : DataChangesRepository {
    private val version = MutableStateFlow(0L)

    override fun observeVersion(): Flow<Long> = version.asStateFlow()

    /** Called by repositories after a write the server accepted. */
    fun markChanged() {
        version.update { it + 1 }
    }
}
