package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.FridgeMainScreen
import com.example.ui.FridgeViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("冰箱管理", appName)
    }

    @Test
    fun `launch main activity`() {
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.setup().get()
        assertNotNull(activity)
    }

    @Test
    fun `test database and viewmodel interaction`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewmodel = FridgeViewModel(context.applicationContext as Application)
        assertNotNull(viewmodel.fridgeItems.value)
        assertNotNull(viewmodel.shoppingItems.value)
        assertNotNull(viewmodel.statistics.value)
        assertNotNull(viewmodel.recipeRecommendations.value)
    }

    @Test
    fun `test 4-tab navigation and starter sample pack flow`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewmodel = FridgeViewModel(context.applicationContext as Application)

        composeTestRule.setContent {
            MyApplicationTheme {
                FridgeMainScreen(viewModel = viewmodel)
            }
        }
        composeTestRule.waitForIdle()

        // 1. Navigate to new Recipe Chef tab ("靈感食譜")
        composeTestRule.onNodeWithText("靈感食譜").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("小冰的靈感料理室").assertIsDisplayed()

        // 2. Navigate to Spirit & Zero-Waste Insights tab ("溫馨叮嚀")
        composeTestRule.onNodeWithText("溫馨叮嚀").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("🌍 惜食生活儀表板").assertIsDisplayed()

        // 3. Navigate to Shopping List tab ("備忘清單")
        composeTestRule.onNodeWithText("備忘清單").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("智慧採買與自動歸庫助理").assertIsDisplayed()

        // 4. Open Settings Dialog from TopAppBar
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("⚙️ 溫室偏好與 AI 設定").assertIsDisplayed()
        composeTestRule.onNodeWithText("取消").performClick()
        composeTestRule.waitForIdle()

        // 5. Switch back to Fridge tab ("冰箱食材")
        composeTestRule.onNodeWithText("冰箱食材").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("冰箱盤點摘要").assertIsDisplayed()
    }
}
