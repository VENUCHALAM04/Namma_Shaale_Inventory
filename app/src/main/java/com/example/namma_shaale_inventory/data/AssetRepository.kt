package com.example.namma_shaale_inventory.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetRepository @Inject constructor(
    private val assetDao: AssetDao
) {
    fun getAllAssets(): Flow<List<Asset>> = assetDao.getAllAssets()

    suspend fun getAssetById(id: Long): Asset? = assetDao.getAssetById(id)

    suspend fun getAssetByUidAndCategory(uid: String, category: String): Asset? = 
        assetDao.getAssetByUidAndCategory(uid, category)

    suspend fun insertAsset(asset: Asset): Long = assetDao.insertAsset(asset)

    suspend fun updateAsset(asset: Asset) = assetDao.updateAsset(asset)

    suspend fun deleteAsset(asset: Asset) = assetDao.deleteAsset(asset)

    fun getAssetWithLogs(assetId: Long): Flow<AssetWithLogs> = assetDao.getAssetWithLogs(assetId)

    suspend fun insertAuditLog(log: AuditLog) = assetDao.insertAuditLog(log)

    fun getAuditLogsForAsset(assetId: Long): Flow<List<AuditLog>> = assetDao.getAuditLogsForAsset(assetId)

    suspend fun performBulkAudit(audits: List<AuditLog>) {
        assetDao.performBulkAudit(audits)
    }
}
