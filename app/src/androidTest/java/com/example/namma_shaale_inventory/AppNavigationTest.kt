package com.example.namma_shaale_inventory

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testBottomNavigation() {
        // Wait for the app to load (and handle lock screen if enabled in test environment)
        // Note: For real CI/CD, we'd use Hilt to provide a mock repository and 
        // a way to bypass the biometric lock during tests.
        
        // Check if we are on Dashboard
        composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()

        // Navigate to Inventory
        composeTestRule.onNodeWithText("Inventory").performClick()
        composeTestRule.onNodeWithText("Add Asset").assertIsDisplayed()

        // Navigate to Audit
        composeTestRule.onNodeWithText("Audit").performClick()
        composeTestRule.onNodeWithText("Commit Audit").assertIsDisplayed()

        // Navigate back to Dashboard
        composeTestRule.onNodeWithText("Dashboard").performClick()
        composeTestRule.onNodeWithText("Health Score").assertIsDisplayed()
    }

    @Test
    fun testAddAssetFlow() {
        // Navigate to Inventory
        composeTestRule.onNodeWithText("Inventory").performClick()
        
        // Click Add Asset
        composeTestRule.onNodeWithText("Add Asset").performClick()
        
        // Check form fields
        composeTestRule.onNodeWithText("Asset Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Serial Number / UID").assertIsDisplayed()
        
        // Enter data
        composeTestRule.onNodeWithText("Asset Name").performTextInput("Digital Microscope")
        composeTestRule.onNodeWithText("Serial Number / UID").performTextInput("DM-2024-001")
        
        // Note: Camera interaction usually requires UI Automator or Mocking 
        // to fully automate in a CI environment.
    }
}
