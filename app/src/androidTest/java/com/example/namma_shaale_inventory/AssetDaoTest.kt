package com.example.namma_shaale_inventory

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.namma_shaale_inventory.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class AssetDaoTest {
    private lateinit var assetDao: AssetDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        assetDao = db.assetDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeAssetAndReadInList() = runBlocking {
        val asset = Asset(
            name = "Test Asset",
            uid = "12345",
            category = "Lab",
            imagePath = null,
            currentStatus = AssetStatus.GREEN
        )
        assetDao.insertAsset(asset)
        val allAssets = assetDao.getAllAssets().first()
        assertEquals(allAssets[0].name, asset.name)
    }

    @Test
    @Throws(Exception::class)
    fun testUniqueConstraint() = runBlocking {
        val asset1 = Asset(
            name = "Asset 1",
            uid = "SAME_UID",
            category = "Lab",
            imagePath = null
        )
        val asset2 = Asset(
            name = "Asset 2",
            uid = "SAME_UID",
            category = "Lab",
            imagePath = null
        )
        
        assetDao.insertAsset(asset1)
        try {
            assetDao.insertAsset(asset2)
        } catch (e: Exception) {
            // Success: Exception expected due to unique constraint
            return@runBlocking
        }
        assert(false) { "Unique constraint should have failed" }
    }

    @Test
    @Throws(Exception::class)
    fun testCascadeDelete() = runBlocking {
        // Test Case 1: Verify that deleting an asset also cleans up its associated audit_logs
        val asset = Asset(name = "Delete Me", uid = "DEL-001", category = "ICT", imagePath = null)
        val id = assetDao.insertAsset(asset)
        
        val log = AuditLog(assetId = id, status = AssetStatus.YELLOW, remarks = "Initial check")
        assetDao.insertAuditLog(log)
        
        // Verify log exists
        val logsBefore = assetDao.getAuditLogsForAsset(id).first()
        assertEquals(1, logsBefore.size)
        
        // Delete asset
        val assetToDelete = assetDao.getAssetById(id)
        if (assetToDelete != null) {
            assetDao.deleteAsset(assetToDelete)
        }
        
        // Verify logs are gone (cascade)
        val logsAfter = assetDao.getAuditLogsForAsset(id).first()
        assertTrue("Audit logs should be deleted via cascade", logsAfter.isEmpty())
    }
}
