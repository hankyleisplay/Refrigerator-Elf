package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ConsumptionAction
import com.example.data.DateUtils
import com.example.data.FridgeItem
import com.example.data.FridgeRepository
import com.example.data.ShoppingItem
import com.example.ui.FridgeMainScreen
import com.example.ui.FridgeStats
import com.example.ui.FridgeViewModel
import com.example.ui.StatsBanner
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createSeededViewModel(): FridgeViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = FridgeRepository(db.fridgeDao())
        runBlocking {
            repo.insertFridgeItem(
                FridgeItem(
                    name = "牛番茄",
                    category = "蔬果",
                    quantity = 3.0,
                    unit = "顆",
                    expiryDate = DateUtils.addDaysEndOfDay(1),
                    location = "冷藏",
                    notes = "蒂頭朝下保鮮中，適合炒滑蛋",
                    customEmoji = "🍅"
                )
            )
            repo.insertFridgeItem(
                FridgeItem(
                    name = "雞蛋",
                    category = "蛋奶與乳製品",
                    quantity = 6.0,
                    unit = "顆",
                    expiryDate = DateUtils.addDaysEndOfDay(10),
                    location = "冷藏",
                    notes = "牧場冷藏鮮蛋",
                    customEmoji = "🥚"
                )
            )
            repo.insertFridgeItem(
                FridgeItem(
                    name = "青蔥",
                    category = "蔬果",
                    quantity = 1.0,
                    unit = "把",
                    expiryDate = DateUtils.addDaysEndOfDay(2),
                    location = "冷藏",
                    notes = "廚房紙巾包覆鎖水",
                    customEmoji = "🌱"
                )
            )
            repo.insertFridgeItem(
                FridgeItem(
                    name = "去骨雞腿排",
                    category = "肉類與生鮮",
                    quantity = 2.0,
                    unit = "盒",
                    expiryDate = DateUtils.addDaysEndOfDay(24),
                    location = "冷凍",
                    notes = "平鋪密封冷凍分裝",
                    customEmoji = "🍖"
                )
            )
            repo.insertShoppingItem(
                ShoppingItem(
                    name = "鮮奶",
                    quantity = 1.0,
                    unit = "瓶",
                    isChecked = true,
                    category = "蛋奶與乳製品",
                    suggestedLocation = "冷藏",
                    suggestedDays = 10
                )
            )
            repo.insertShoppingItem(
                ShoppingItem(
                    name = "高麗菜",
                    quantity = 1.0,
                    unit = "顆",
                    isChecked = false,
                    category = "蔬果",
                    suggestedLocation = "冷藏",
                    suggestedDays = 10
                )
            )
            repo.logConsumption("鮭魚切片", "肉類與生鮮", 1.0, "片", ConsumptionAction.CONSUMED)
            repo.logConsumption("花椰菜", "蔬果", 1.0, "朵", ConsumptionAction.CONSUMED)
            repo.logConsumption("板豆腐", "蛋奶與乳製品", 1.0, "盒", ConsumptionAction.CONSUMED)
        }
        return FridgeViewModel(context.applicationContext as Application, repository = repo)
    }

    @Test
    fun greeting_screenshot() {
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                StatsBanner(
                    stats = FridgeStats(
                        total = 5,
                        fresh = 3,
                        expiringSoon = 1,
                        expired = 1,
                        healthScore = 73
                    )
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }

    @Test
    fun full_screens_screenshots() {
        val vm = createSeededViewModel()

        // 1. Fridge Tab (Light)
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                FridgeMainScreen(viewModel = vm, initialTab = 0)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/tab_fridge_light.png")
    }

    @Test
    fun dark_and_feature_tabs_screenshots() {
        val vm = createSeededViewModel()

        // Fridge Tab (Dark Mode)
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                FridgeMainScreen(viewModel = vm, initialTab = 0)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/tab_fridge_dark.png")
    }

    @Test
    fun chef_recipe_tab_screenshot() {
        val vm = createSeededViewModel()
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                FridgeMainScreen(viewModel = vm, initialTab = 1)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/tab_recipes_light.png")
    }

    @Test
    fun spirit_insights_tab_screenshot() {
        val vm = createSeededViewModel()
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                FridgeMainScreen(viewModel = vm, initialTab = 2)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/tab_spirit_light.png")
    }

    @Test
    fun shopping_tab_screenshot() {
        val vm = createSeededViewModel()
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                FridgeMainScreen(viewModel = vm, initialTab = 3)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/tab_shopping_light.png")
    }
}
