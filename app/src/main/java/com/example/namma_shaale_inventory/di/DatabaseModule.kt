package com.example.namma_shaale_inventory.di

import android.content.Context
import androidx.room.Room
import com.example.namma_shaale_inventory.data.AppDatabase
import com.example.namma_shaale_inventory.data.AssetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "namma_shaale_inventory.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideAssetDao(database: AppDatabase): AssetDao {
        return database.assetDao()
    }
}
