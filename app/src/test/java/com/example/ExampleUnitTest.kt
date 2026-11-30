package com.example

import com.example.data.DateUtils
import com.example.data.FreshnessStatus
import com.example.data.FridgeItem
import com.example.data.IngredientPresets
import com.example.recipe.GeminiRecipeService
import com.example.recipe.RecipeMatcher
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val taipeiTz = TimeZone.getTimeZone("Asia/Taipei")

    private fun millisAt(year: Int, month1Based: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(taipeiTz).apply {
            clear()
            set(year, month1Based - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    @Test
    fun `expired yesterday less than 24h ago is accurately -1 day and EXPIRED`() {
        val yesterdayLate = millisAt(2026, 11, 29, 23, 50)
        val todayMorning = millisAt(2026, 11, 30, 8, 15) // Only ~8.4 hours later!

        val days = DateUtils.daysRemaining(yesterdayLate, todayMorning, taipeiTz)
        assertEquals(-1, days)

        val item = FridgeItem(
            name = "鮮奶",
            category = "蛋奶與乳製品",
            quantity = 1.0,
            unit = "瓶",
            expiryDate = yesterdayLate,
            location = "冷藏"
        )
        // Use default TZ consistent check
        val nowSameTz = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 8, 15, 0)
        }.timeInMillis
        val expSameTz = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 29, 23, 50, 0)
        }.timeInMillis

        val localItem = item.copy(expiryDate = expSameTz)
        assertEquals(-1, localItem.getDaysRemaining(nowSameTz))
        assertEquals(FreshnessStatus.EXPIRED, localItem.getFreshnessStatus(nowSameTz))
    }

    @Test
    fun `same calendar day returns 0 days remaining and EXPIRING_SOON`() {
        val todayMorning = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 9, 0, 0)
        }.timeInMillis
        val todayEnd = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 30, 23, 59, 59)
        }.timeInMillis

        val item = FridgeItem(
            name = "雞胸肉",
            category = "肉類與生鮮",
            quantity = 1.0,
            unit = "盒",
            expiryDate = todayEnd,
            location = "冷藏"
        )
        assertEquals(0, item.getDaysRemaining(todayMorning))
        assertEquals(FreshnessStatus.EXPIRING_SOON, item.getFreshnessStatus(todayMorning))
    }

    @Test
    fun `ingredient presets fuzzy match Taiwanese household staples`() {
        val cabbage = IngredientPresets.matchByName("梨山有機高麗菜")
        assertNotNull(cabbage)
        assertEquals("蔬果", cabbage!!.category)
        assertEquals("冷藏", cabbage.defaultLocation)
        assertEquals(10, cabbage.recommendedDays)

        val chickenThigh = IngredientPresets.matchByName("去骨雞腿排")
        assertNotNull(chickenThigh)
        assertEquals("冷凍", chickenThigh!!.defaultLocation)
        assertEquals(30, chickenThigh.recommendedDays)

        val onion = IngredientPresets.matchByName("洋蔥")
        assertNotNull(onion)
        assertEquals("常溫", onion!!.defaultLocation)
    }

    @Test
    fun `recipe matcher prioritizes expiring ingredients and ignores expired items`() {
        val now = System.currentTimeMillis()
        val fridge = listOf(
            FridgeItem(
                id = 1,
                name = "牛番茄",
                category = "蔬果",
                quantity = 2.0,
                unit = "顆",
                expiryDate = DateUtils.addDaysEndOfDay(1, now), // Urgent!
                location = "冷藏"
            ),
            FridgeItem(
                id = 2,
                name = "土雞蛋",
                category = "蛋奶與乳製品",
                quantity = 4.0,
                unit = "顆",
                expiryDate = DateUtils.addDaysEndOfDay(10, now),
                location = "冷藏"
            ),
            FridgeItem(
                id = 3,
                name = "青蔥",
                category = "蔬果",
                quantity = 1.0,
                unit = "把",
                expiryDate = DateUtils.addDaysEndOfDay(2, now), // Urgent!
                location = "冷藏"
            ),
            FridgeItem(
                id = 4,
                name = "鮭魚切片",
                category = "肉類與生鮮",
                quantity = 1.0,
                unit = "片",
                expiryDate = DateUtils.addDaysEndOfDay(-3, now), // Expired! Must be ignored!
                location = "冷藏"
            )
        )

        val ranked = RecipeMatcher.recommend(fridgeItems = fridge, currentTimeMillis = now)
        assertTrue(ranked.isNotEmpty())

        val top = ranked.first()
        assertEquals("黃金番茄滑蛋", top.recipe.title)
        assertTrue(top.canCookImmediately)
        assertTrue(top.rescuesExpiringFood)
        assertTrue(top.urgentMatchedNames.contains("牛番茄"))

        // Verify expired salmon was NOT matched into salmon recipes
        val salmonRecipe = ranked.first { it.recipe.id == "lemon_butter_salmon" }
        assertFalse(salmonRecipe.matchedIngredients.any { it.matchedFridgeItem.name == "鮭魚切片" })
    }

    @Test
    fun `gemini response parser extracts structured recipes cleanly`() {
        val sampleResponse = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      {
                        "text": "```json\n[{\"title\":\"蔥香嫩蛋蓋飯\",\"emoji\":\"🍳\",\"subtitle\":\"滑嫩香氣撲鼻\",\"cookTimeMinutes\":10,\"difficulty\":\"簡單\",\"caloriesKcal\":360,\"ingredients\":[{\"name\":\"雞蛋\",\"quantity\":2,\"unit\":\"顆\",\"category\":\"蛋奶與乳製品\"}],\"steps\":[\"打蛋\",\"下鍋快炒\"],\"chefTip\":\"關火利用餘溫更滑嫩\"}]\n```"
                      }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val parsed = GeminiRecipeService().parseGeminiRecipesJson(sampleResponse)
        assertEquals(1, parsed.size)
        assertEquals("蔥香嫩蛋蓋飯", parsed[0].title)
        assertTrue(parsed[0].isAiGenerated)
        assertEquals(1, parsed[0].ingredients.size)
        assertEquals("雞蛋", parsed[0].ingredients[0].name)
    }
}
