package co.bitfuse.spendwise.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import co.bitfuse.spendwise.core.database.entity.ApiSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiSnapshotDao {
    /** Emits null until the first answer for this key has been saved. */
    @Query("SELECT * FROM api_snapshots WHERE `key` = :key")
    fun observe(key: String): Flow<ApiSnapshotEntity?>

    /** REPLACE is right here: a snapshot has no children pointing at it. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(snapshot: ApiSnapshotEntity)
}
