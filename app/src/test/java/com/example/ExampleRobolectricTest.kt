package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appNameMatchesAlifsIqTest() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Alif's IQ Test", appName)
    }

    @Test
    fun homeScreenDisplaysActionsAndNavigatesToQuiz() {
        composeTestRule.onNodeWithTag("play_now_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("continue_game_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_adventure_map").assertIsDisplayed()
        composeTestRule.onNodeWithTag("menu_practice_zone").assertIsDisplayed()

        composeTestRule.onNodeWithTag("play_now_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quiz_level_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("question_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("answer_option_0").assertIsDisplayed()
    }
}
