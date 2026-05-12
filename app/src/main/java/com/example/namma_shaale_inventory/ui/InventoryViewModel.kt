package com.example.namma_shaale_inventory.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_shaale_inventory.data.Asset
import com.example.namma_shaale_inventory.data.AssetRepository
import com.example.namma_shaale_inventory.data.AssetStatus
import com.example.namma_shaale_inventory.data.AssetWithLogs
import com.example.namma_shaale_inventory.data.AuditLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: AssetRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    val assets: StateFlow<List<Asset>> = combine(
        repository.getAllAssets(),
        _searchQuery,
        _selectedCategory
    ) { assets, query, category ->
        assets.filter { asset ->
            (category == "All" || asset.category == category) &&
                    (asset.name.contains(query, ignoreCase = true) || asset.uid.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val needsRepairAssets: StateFlow<List<Asset>> = repository.getAllAssets()
        .map { assets -> assets.filter { it.currentStatus != AssetStatus.GREEN } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overdueAuditCount: StateFlow<Int> = repository.getAllAssets()
        .map { assets ->
            val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            assets.count { it.lastAuditTimestamp < thirtyDaysAgo }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addAsset(name: String, uid: String, category: String, imagePath: String?, value: Double) {
        viewModelScope.launch {
            val asset = Asset(
                name = name,
                uid = uid,
                category = category,
                imagePath = imagePath,
                estimatedValue = value,
                currentStatus = AssetStatus.GREEN,
                lastAuditTimestamp = System.currentTimeMillis()
            )
            repository.insertAsset(asset)
        }
    }

    suspend fun isUidUnique(uid: String, category: String): Boolean {
        return repository.getAssetByUidAndCategory(uid, category) == null
    }

    fun decommissionAsset(asset: Asset, reason: String) {
        viewModelScope.launch {
            repository.updateAsset(asset.copy(isDecommissioned = true, decommissionReason = reason))
        }
    }

    fun getAssetWithLogs(assetId: Long): Flow<AssetWithLogs> {
        return repository.getAssetWithLogs(assetId)
    }

    fun commitBulkAudit(auditStates: Map<Long, AssetStatus>, remarks: Map<Long, String>) {
        viewModelScope.launch {
            val logs = auditStates.map { (assetId, status) ->
                AuditLog(
                    assetId = assetId,
                    status = status,
                    remarks = remarks[assetId],
                    timestamp = System.currentTimeMillis()
                )
            }
            repository.performBulkAudit(logs)
        }
    }
}
