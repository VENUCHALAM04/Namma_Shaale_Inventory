package com.example.namma_shaale_inventory.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = Asset::class,
            parentColumns = ["id"],
            childColumns = ["assetId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0,
    val assetId: Long,
    val status: AssetStatus,
    val remarks: String?,
    val timestamp: Long = System.currentTimeMillis()
)
