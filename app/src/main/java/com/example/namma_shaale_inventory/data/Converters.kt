package com.example.namma_shaale_inventory.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStatus(status: AssetStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): AssetStatus {
        return AssetStatus.valueOf(value)
    }
}
