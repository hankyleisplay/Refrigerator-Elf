package com.example.recipe

import com.example.data.FridgeItem

data class RecipeIngredientSpec(
    val name: String,
    val aliases: List<String> = emptyList(),
    val defaultQuantity: Double = 1.0,
    val defaultUnit: String = "份",
    val category: String = "其他"
)

data class RecipeTemplate(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String,
    val cuisineTag: String, // "快手家常", "暖胃湯品", "減脂輕食", "早餐輕食", "AI 主廚特調"
    val cookTimeMinutes: Int,
    val difficulty: String, // "簡單", "適中"
    val caloriesKcal: Int,
    val ingredients: List<RecipeIngredientSpec>,
    val steps: List<String>,
    val chefTip: String,
    val isAiGenerated: Boolean = false
)

data class MatchedIngredient(
    val spec: RecipeIngredientSpec,
    val matchedFridgeItem: FridgeItem,
    val isExpiringUrgent: Boolean
)

data class RecipeRecommendation(
    val recipe: RecipeTemplate,
    val matchedIngredients: List<MatchedIngredient>,
    val missingIngredients: List<RecipeIngredientSpec>,
    val urgentMatchedNames: List<String>,
    val matchRatio: Float,
    val priorityScore: Int
) {
    val matchPercent: Int get() = (matchRatio * 100f).toInt().coerceIn(0, 100)
    val canCookImmediately: Boolean get() = missingIngredients.isEmpty() && matchedIngredients.isNotEmpty()
    val rescuesExpiringFood: Boolean get() = urgentMatchedNames.isNotEmpty()
}
