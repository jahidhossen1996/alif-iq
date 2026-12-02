package com.example

import android.content.Context
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppLanguage
import com.example.model.BiStrings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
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

    @Test
    fun banglaModeShowsFullLabelsAndSerialCandyLevelsOnHome() {
        composeTestRule.onNodeWithTag("home_language_toggle").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeTestRule.onNodeWithText(BiStrings.playNow(AppLanguage.BANGLA)).fetchSemanticsNode()
                true
            }.getOrDefault(false)
        }

        // Verify all Bangla homepage buttons render without truncation
        composeTestRule.onNodeWithText(BiStrings.playNow(AppLanguage.BANGLA)).assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.continueGame(AppLanguage.BANGLA)).assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.adventureMap(AppLanguage.BANGLA)).assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.practiceZone(AppLanguage.BANGLA)).assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.myProgress(AppLanguage.BANGLA)).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.achievements(AppLanguage.BANGLA)).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.settings(AppLanguage.BANGLA)).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(BiStrings.parentDashboard(AppLanguage.BANGLA)).performScrollTo().assertIsDisplayed()

        // Scroll to the Candy Crush 1–500 trail directly on HomeScreen
        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToKey("home_candy_trail_header")
        composeTestRule.onNodeWithText(BiStrings.candyTrailTitle(AppLanguage.BANGLA)).assertIsDisplayed()

        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToKey("home_level_1")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_level_node_1")
            .assertIsDisplayed()
            .assertContentDescriptionContains(BiStrings.playNowBadge(AppLanguage.BANGLA), substring = true)

        // Answer Level 1 correctly, then verify Level 1 is marked finished and Level 2 is current playable
        val app = composeTestRule.activity.application as AlifIqApplication
        val q1 = app.questionBankRepository.getQuestionForLevel(1)!!

        composeTestRule.onNodeWithTag("home_level_node_1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("answer_option_${q1.correctIndex}").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            runCatching {
                composeTestRule.onNodeWithTag("feedback_card").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        composeTestRule.onNodeWithTag("quiz_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToKey("home_level_1")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_level_node_1")
            .assertIsDisplayed()
            .assertContentDescriptionContains(BiStrings.doneBadge(AppLanguage.BANGLA), substring = true)

        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToKey("home_level_2")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_level_node_2")
            .assertIsDisplayed()
            .assertContentDescriptionContains(BiStrings.playNowBadge(AppLanguage.BANGLA), substring = true)

        composeTestRule.onNodeWithTag("home_lazy_list").performScrollToKey("home_level_3")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_level_node_3")
            .assertIsDisplayed()
            .assertContentDescriptionContains(BiStrings.lockedLabel(AppLanguage.BANGLA), substring = true)
    }

    @Test
    fun adventureMapDisplaysCandyPathUpToLevel500() {
        composeTestRule.onNodeWithTag("menu_adventure_map").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("jump_to_current_level_chip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("world_tab_5").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("map_lazy_list").performScrollToKey("level_500")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("level_node_500").assertIsDisplayed()
    }
}
