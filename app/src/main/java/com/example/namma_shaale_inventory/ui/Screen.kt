package com.example.namma_shaale_inventory.ui

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Inventory : Screen("inventory")
    object Audit : Screen("audit")
    object AddAsset : Screen("add_asset")
    object RepairRequests : Screen("repair_requests")
    object Settings : Screen("settings")
    object AssetDetail : Screen("asset_detail/{assetId}") {
        fun createRoute(assetId: Long) = "asset_detail/$assetId"
    }
}
