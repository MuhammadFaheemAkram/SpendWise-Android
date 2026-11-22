package co.bitfuse.spendwise.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Phase 8B: the LAST answer the server gave for a calculated screen, kept
 * so it still shows offline (the "read offline" decision).
 *
 *   key  = "dashboard:2026-11", "report:2026-11"
 *   json = the response body, exactly as received
 *
 * Dashboard and report numbers are CALCULATED by the server. Splitting them
 * into tables of their own would mean re-creating the server's maths in
 * SQLite; storing the response works like an HTTP cache (store the answer,
 * show it until a fresher one arrives) without any extra columns.
 */
@Entity(tableName = "api_snapshots")
data class ApiSnapshotEntity(
    @PrimaryKey val key: String,
    val json: String,
    val savedAt: Long,
)
