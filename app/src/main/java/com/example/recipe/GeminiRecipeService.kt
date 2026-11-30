package com.example.recipe

import com.example.data.FreshnessStatus
import com.example.data.FridgeItem
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer

sealed class AiRecipeResult {
    data class Success(val recipes: List<RecipeTemplate>) : AiRecipeResult()
    data class Error(val message: String) : AiRecipeResult()
}

class GeminiRecipeService(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()
) {

    suspend fun generateRecipes(
        apiKey: String,
        fridgeItems: List<FridgeItem>,
        preferenceHint: String = "",
        expiringThresholdDays: Int = 3
    ): AiRecipeResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isBlank()) {
            return@withContext AiRecipeResult.Error("請先在右上角「設定」填入 Gemini API Key 才能召喚 AI 主廚唷！")
        }

        val usable = fridgeItems.filter {
            it.quantity > 0.0 && it.getFreshnessStatus(expiringThresholdDays = expiringThresholdDays) != FreshnessStatus.EXPIRED
        }
        if (usable.isEmpty()) {
            return@withContext AiRecipeResult.Error("冰箱目前沒有未過期的可用食材，先加入幾項食材再請小冰構思食譜吧！")
        }

        val urgentList = usable
            .filter { it.getFreshnessStatus(expiringThresholdDays = expiringThresholdDays) == FreshnessStatus.EXPIRING_SOON }
            .joinToString("、") { "${it.name}(${it.formattedQuantity()}${it.unit}, 剩${it.getDaysRemaining()}天)" }
        val allList = usable
            .joinToString("、") { "${it.name}(${it.formattedQuantity()}${it.unit})" }

        val prompt = buildString {
            appendLine("你是溫馨可愛的台灣家庭料理主廚『小冰』。請根據以下冰箱現有食材，設計 3 道美味實用的家常食譜（繁體中文）。")
            appendLine("現有食材：$allList")
            if (urgentList.isNotBlank()) {
                appendLine("優先搶救即期食材：$urgentList")
            }
            if (preferenceHint.isNotBlank()) {
                appendLine("使用者料理偏好：$preferenceHint")
            }
            appendLine(
                """
                請只回傳合法的 JSON 陣列（不要加 markdown 語法），每個元素格式如下：
                [
                  {
                    "title": "料理名稱",
                    "emoji": "代表性單一Emoji",
                    "subtitle": "20字內療癒簡介",
                    "cookTimeMinutes": 15,
                    "difficulty": "簡單",
                    "caloriesKcal": 320,
                    "ingredients": [
                      {"name": "食材名稱(請盡量對應現有食材原名)", "quantity": 1.0, "unit": "份", "category": "蔬果"}
                    ],
                    "steps": ["步驟1", "步驟2", "步驟3"],
                    "chefTip": "小冰主廚的一句貼心撇步"
                  }
                ]
                """.trimIndent()
            )
        }

        val requestPayload = buildRequestPayload(prompt)
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$trimmedKey"
        val body = requestPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = when (response.code) {
                        400, 403 -> "API Key 無效或權限不足（HTTP ${response.code}），請檢查設定中的金鑰。"
                        429 -> "AI 主廚目前請求較多（HTTP 429），請稍候幾秒再試，或先使用離線食譜庫！"
                        else -> "雲端連線失敗（HTTP ${response.code}），請稍後再試。"
                    }
                    return@withContext AiRecipeResult.Error(detail)
                }
                val parsed = parseGeminiRecipesJson(rawBody)
                if (parsed.isEmpty()) {
                    AiRecipeResult.Error("AI 回傳的食譜格式無法解析，請再試一次～")
                } else {
                    AiRecipeResult.Success(parsed)
                }
            }
        } catch (e: IOException) {
            AiRecipeResult.Error("網路連線異常（${e.localizedMessage ?: "無法連線"}），已保留離線智慧食譜供您使用！")
        } catch (e: Exception) {
            AiRecipeResult.Error("生成食譜時發生錯誤：${e.localizedMessage ?: "未知錯誤"}")
        }
    }

    internal fun buildRequestPayload(prompt: String): String {
        val buffer = Buffer()
        JsonWriter.of(buffer).use { writer ->
            writer.beginObject()
            writer.name("contents").beginArray()
            writer.beginObject()
            writer.name("parts").beginArray()
            writer.beginObject()
            writer.name("text").value(prompt)
            writer.endObject()
            writer.endArray()
            writer.endObject()
            writer.endArray()

            writer.name("generationConfig").beginObject()
            writer.name("responseMimeType").value("application/json")
            writer.name("temperature").value(0.7)
            writer.endObject()
            writer.endObject()
        }
        return buffer.readUtf8()
    }

    internal fun parseGeminiRecipesJson(responseBody: String): List<RecipeTemplate> {
        val rawText = extractFirstCandidateText(responseBody)
            ?.trim()
            ?.removePrefix("```json")
            ?.removePrefix("```")
            ?.removeSuffix("```")
            ?.trim()
            ?: return emptyList()

        return parseRecipesArray(rawText)
    }

    private fun extractFirstCandidateText(responseBody: String): String? {
        val buffer = Buffer().writeUtf8(responseBody)
        JsonReader.of(buffer).use { reader ->
            if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) return null
            reader.beginObject()
            while (reader.hasNext()) {
                if (reader.nextName() == "candidates" && reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
                    reader.beginArray()
                    if (reader.hasNext() && reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            if (reader.nextName() == "content" && reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
                                reader.beginObject()
                                while (reader.hasNext()) {
                                    if (reader.nextName() == "parts" && reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
                                        reader.beginArray()
                                        if (reader.hasNext() && reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
                                            reader.beginObject()
                                            while (reader.hasNext()) {
                                                if (reader.nextName() == "text") {
                                                    return reader.nextString()
                                                } else {
                                                    reader.skipValue()
                                                }
                                            }
                                            reader.endObject()
                                        }
                                        reader.endArray()
                                    } else {
                                        reader.skipValue()
                                    }
                                }
                                reader.endObject()
                            } else {
                                reader.skipValue()
                            }
                        }
                        reader.endObject()
                    }
                    reader.endArray()
                } else {
                    reader.skipValue()
                }
            }
            reader.endObject()
        }
        return null
    }

    private fun parseRecipesArray(arrayJson: String): List<RecipeTemplate> {
        val results = mutableListOf<RecipeTemplate>()
        val buffer = Buffer().writeUtf8(arrayJson)
        JsonReader.of(buffer).use { reader ->
            if (reader.peek() != JsonReader.Token.BEGIN_ARRAY) return emptyList()
            reader.beginArray()
            var idx = 0
            while (reader.hasNext()) {
                if (reader.peek() != JsonReader.Token.BEGIN_OBJECT) {
                    reader.skipValue()
                    continue
                }
                var title = ""
                var emoji = "✨"
                var subtitle = "小冰 AI 主廚為您量身打造"
                var cookTimeMinutes = 15
                var difficulty = "簡單"
                var caloriesKcal = 300
                var chefTip = "趁新鮮享用最美味唷！"
                val specs = mutableListOf<RecipeIngredientSpec>()
                val steps = mutableListOf<String>()

                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "title" -> title = reader.nextString().trim()
                        "emoji" -> emoji = reader.nextString().ifBlank { "✨" }
                        "subtitle" -> subtitle = reader.nextString().ifBlank { subtitle }
                        "cookTimeMinutes" -> cookTimeMinutes = reader.nextInt().coerceIn(3, 180)
                        "difficulty" -> difficulty = reader.nextString().ifBlank { "簡單" }
                        "caloriesKcal" -> caloriesKcal = reader.nextInt().coerceIn(50, 2000)
                        "chefTip" -> chefTip = reader.nextString().ifBlank { chefTip }
                        "ingredients" -> {
                            if (reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    if (reader.peek() == JsonReader.Token.BEGIN_OBJECT) {
                                        var ingName = ""
                                        var ingQty = 1.0
                                        var ingUnit = "份"
                                        var ingCat = "其他"
                                        reader.beginObject()
                                        while (reader.hasNext()) {
                                            when (reader.nextName()) {
                                                "name" -> ingName = reader.nextString().trim()
                                                "quantity" -> ingQty = reader.nextDouble()
                                                "unit" -> ingUnit = reader.nextString().ifBlank { "份" }
                                                "category" -> ingCat = reader.nextString().ifBlank { "其他" }
                                                else -> reader.skipValue()
                                            }
                                        }
                                        reader.endObject()
                                        if (ingName.isNotEmpty()) {
                                            specs.add(
                                                RecipeIngredientSpec(
                                                    name = ingName,
                                                    defaultQuantity = if (ingQty <= 0.0) 1.0 else ingQty,
                                                    defaultUnit = ingUnit,
                                                    category = ingCat
                                                )
                                            )
                                        }
                                    } else {
                                        reader.skipValue()
                                    }
                                }
                                reader.endArray()
                            } else {
                                reader.skipValue()
                            }
                        }
                        "steps" -> {
                            if (reader.peek() == JsonReader.Token.BEGIN_ARRAY) {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    val s = reader.nextString().trim()
                                    if (s.isNotEmpty()) steps.add(s)
                                }
                                reader.endArray()
                            } else {
                                reader.skipValue()
                            }
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()

                if (title.isNotEmpty()) {
                    results.add(
                        RecipeTemplate(
                            id = "ai_${System.currentTimeMillis()}_$idx",
                            title = title,
                            emoji = emoji,
                            subtitle = subtitle,
                            cuisineTag = "AI 主廚特調",
                            cookTimeMinutes = cookTimeMinutes,
                            difficulty = difficulty,
                            caloriesKcal = caloriesKcal,
                            ingredients = specs,
                            steps = if (steps.isEmpty()) {
                                listOf("將準備好的食材洗淨切塊，依序下鍋烹調調味即可享用。")
                            } else {
                                steps
                            },
                            chefTip = chefTip,
                            isAiGenerated = true
                        )
                    )
                    idx++
                }
            }
            reader.endArray()
        }
        return results
    }
}
