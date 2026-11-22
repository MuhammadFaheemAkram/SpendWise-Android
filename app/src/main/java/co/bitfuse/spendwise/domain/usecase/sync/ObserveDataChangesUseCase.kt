package co.bitfuse.spendwise.domain.usecase.sync

import co.bitfuse.spendwise.domain.repository.DataChangesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveDataChangesUseCase @Inject constructor(
    private val dataChangesRepository: DataChangesRepository,
) {
    operator fun invoke(): Flow<Long> = dataChangesRepository.observeVersion()
}
