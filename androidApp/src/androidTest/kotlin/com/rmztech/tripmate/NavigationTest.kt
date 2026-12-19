package com.rmztech.tripmate
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
class NavigationTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()
    @Test fun welcomeAndSettings() {
        val demo=rule.onAllNodesWithText("Explore with demo trips")
        if(demo.fetchSemanticsNodes().isNotEmpty()) demo[0].performClick()
        rule.onNodeWithText("Your adventures").assertIsDisplayed()
        rule.onNodeWithText("Settings").performClick()
        rule.onNodeWithText("Appearance").assertIsDisplayed()
    }
}
