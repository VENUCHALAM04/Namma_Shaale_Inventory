package com.example.namma_shaale_inventory.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets WHERE isDecommissioned = 0")
    fun getAllAssets(): Flow<List<Asset>>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun getAssetById(id: Long): Asset?

    @Query("SELECT * FROM assets WHERE uid = :uid AND category = :category LIMIT 1")
    suspend fun getAssetByUidAndCategory(uid: String, category: String): Asset?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: Asset): Long

    @Update
    suspend fun updateAsset(asset: Asset)

    @Delete
    suspend fun deleteAsset(asset: Asset)

    @Transaction
    @Query("SELECT * FROM assets WHERE id = :assetId")
    fun getAssetWithLogs(assetId: Long): Flow<AssetWithLogs>

    @Insert
    suspend fun insertAuditLog(log: AuditLog)

    @Query("SELECT * FROM audit_logs WHERE assetId = :assetId ORDER BY timestamp DESC")
    fun getAuditLogsForAsset(assetId: Long): Flow<List<AuditLog>>

    @Transaction
    suspend fun performBulkAudit(logs: List<AuditLog>) {
        val currentTime = System.currentTimeMillis()
        logs.forEach { log ->
            insertAuditLog(log)
            val asset = getAssetById(log.assetId)
            asset?.let {
                updateAsset(it.copy(
                    currentStatus = log.status,
                    lastAuditTimestamp = currentTime
                ))
            }
        }
    }
}

data class AssetWithLogs(
    @Embedded val asset: Asset,
    @Relation(
        parentColumn = "id",
        entityColumn = "assetId"
    )
    val logs: List<AuditLog>
)
