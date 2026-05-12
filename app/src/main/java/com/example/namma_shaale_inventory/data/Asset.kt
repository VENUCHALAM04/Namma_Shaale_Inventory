package com.example.namma_shaale_inventory.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assets",
    indices = [Index(value = ["uid", "category"], unique = true)]
)
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val uid: String,
    val category: String,
    val imagePath: String?,
    val currentStatus: AssetStatus = AssetStatus.GREEN,
    val dateReceived: Long = System.currentTimeMillis(),
    val estimatedValue: Double = 0.0,
    val lastAuditTimestamp: Long = System.currentTimeMillis(),
    val isDecommissioned: Boolean = false,
    val decommissionReason: String? = null
)
