# Namma-Shaale Inventory (NSI)

Namma-Shaale Inventory is a robust, professional digital asset management and auditing tool developed for the Karnataka public school system. It is designed to replace manual paper registers with an offline-capable, mobile-first solution for tracking the health and lifecycle of school assets.

## 📁 File Structure & Descriptions

### Main Components
- **`MainActivity.kt`**: The application's entry point. Manages high-level navigation, the bottom navigation bar, the biometric/PIN security lock screen, and the global offline data status indicator.
- **`NammaShaaleApplication.kt`**: Standard Android Application class, initialized with Hilt (`@HiltAndroidApp`) to manage the dependency injection container.

### Data Layer (`com.example.namma_shaale_inventory.data`)
- **`Asset.kt`**: Primary data entity for Room. Contains unique constraints for `uid` + `category` to prevent duplicate registrations.
- **`AuditLog.kt`**: Entity used to maintain a chronological history of every health check performed on an asset.
- **`AssetDao.kt`**: Defines all database interactions, including high-performance `@Transaction` methods for bulk audits.
- **`AppDatabase.kt`**: The Room database configuration.
- **`AssetRepository.kt`**: Acts as the single source of truth for the app, coordinating between the database and the UI.

### UI Layer (`com.example.namma_shaale_inventory.ui`)
- **`InventoryViewModel.kt`**: The central state manager. It handles search filtering, health score calculations, and 30-day audit alert logic.
- **`DashboardScreen.kt`**: Home screen with real-time stats cards, health index score, and PDF report triggers.
- **`InventoryScreen.kt`**: Comprehensive list of assets with search, category filters, and status indicators.
- **`AddAssetScreen.kt`**: Registration form with strict field validation (UID uniqueness, mandatory photo proof) and CameraX integration.
- **`AuditScreen.kt`**: Specialized bulk-editing interface designed for quick monthly inspections.
- **`AssetDetailScreen.kt`**: Displays full asset info, condition history timeline, and decommissioning options.
- **`RepairRequestsScreen.kt`**: A filtered dashboard for items requiring SDMC attention (Yellow/Red status).
- **`SettingsScreen.kt`**: Configures app security (Biometric Lock) and system settings.
- **`PdfReportGenerator.kt`**: Utility using Android's Graphics and PDF APIs to create shareable A4 documents.
- **`ImageUtils.kt`**: Handles image compression and resizing to 1024x768px to optimize device storage.

## 🧪 Automated Testing

This project is built for testability using Hilt and Clean Architecture.

### 1. Running Unit Tests
Unit tests verify the business logic in the ViewModel and Repository without needing a device.
- **File**: `app/src/test/java/.../InventoryViewModelTest.kt`
- **What it tests**: Search filtering, category selection, and health score calculations.
- **Command**: Run `./gradlew test` in the terminal.

### 2. Running Instrumented UI Tests
These tests run on a real device or emulator to verify the actual user experience.
- **Database Tests (`AssetDaoTest.kt`)**: Verifies data integrity and unique constraints in an in-memory Room DB.
- **Navigation Tests (`AppNavigationTest.kt`)**: Automates tapping through the app to ensure all screens load.
- **Validation Tests**: Automates entering "wrong" data to ensure error messages appear.
- **Command**: Run `./gradlew connectedAndroidTest` in the terminal.

### 3. Automated Validation Criteria
The app includes internal automated checks:
- **UID Uniqueness**: Automated check before every registration.
- **Photo Check**: Automated validation ensures no asset is saved without visual proof.
- **Audit Alert**: Background logic automatically flags items not audited in 30 days.

## 📲 Setup Instructions
1. **Sync**: Perform a Gradle Sync to download Hilt, Room, and CameraX dependencies.
2. **Build**: Build the APK via `Build > Build Bundle(s) / APK(s)`.
3. **Deploy**: Run on an emulator (API 24+) or physical device.

---
*Built as a "Digital Asset Auditor" solution for professional school management.*
