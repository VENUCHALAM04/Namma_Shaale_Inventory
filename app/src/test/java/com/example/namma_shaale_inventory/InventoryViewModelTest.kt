package com.example.namma_shaale_inventory

import com.example.namma_shaale_inventory.data.Asset
import com.example.namma_shaale_inventory.data.AssetRepository
import com.example.namma_shaale_inventory.data.AssetStatus
import com.example.namma_shaale_inventory.ui.InventoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModelTest {

    private lateinit var viewModel: InventoryViewModel
    private val repository: AssetRepository = mock()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        val assets = listOf(
            Asset(id = 1, name = "Microscope", uid = "LAB-001", category = "Lab", imagePath = null, currentStatus = AssetStatus.GREEN),
            Asset(id = 2, name = "Football", uid = "SPT-001", category = "Sports", imagePath = null, currentStatus = AssetStatus.RED)
        )
        whenever(repository.getAllAssets()).thenReturn(flowOf(assets))
        
        viewModel = InventoryViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `assets are filtered by search query`() = runTest {
        viewModel.updateSearchQuery("Micro")
        advanceUntilIdle()
        
        val filteredAssets = viewModel.assets.value
        assertEquals(1, filteredAssets.size)
        assertEquals("Microscope", filteredAssets[0].name)
    }

    @Test
    fun `assets are filtered by category`() = runTest {
        viewModel.updateCategory("Sports")
        advanceUntilIdle()
        
        val filteredAssets = viewModel.assets.value
        assertEquals(1, filteredAssets.size)
        assertEquals("Sports", filteredAssets[0].category)
    }

    @Test
    fun `needs repair assets filter correctly`() = runTest {
        advanceUntilIdle()
        val repairAssets = viewModel.needsRepairAssets.value
        assertEquals(1, repairAssets.size)
        assertEquals(AssetStatus.RED, repairAssets[0].currentStatus)
    }
}
