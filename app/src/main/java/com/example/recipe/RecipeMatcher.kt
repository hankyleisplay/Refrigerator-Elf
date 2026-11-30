package com.example.recipe

import com.example.data.FreshnessStatus
import com.example.data.FridgeItem

object RecipeMatcher {

    /**
     * Ranks [recipes] against the user's non-expired [fridgeItems], giving strong priority
     * to recipes that rescue [FreshnessStatus.EXPIRING_SOON] ingredients while never using
     * spoiled/expired items.
     */
    fun recommend(
        fridgeItems: List<FridgeItem>,
        recipes: List<RecipeTemplate> = LocalRecipeCatalog.all,
        currentTimeMillis: Long = System.currentTimeMillis(),
        expiringThresholdDays: Int = 3
    ): List<RecipeRecommendation> {
        val usableItems = fridgeItems.filter {
            it.quantity > 0.0 &&
                it.getFreshnessStatus(currentTimeMillis, expiringThresholdDays) != FreshnessStatus.EXPIRED
        }

        return recipes.map { recipe ->
            val matched = mutableListOf<MatchedIngredient>()
            val missing = mutableListOf<RecipeIngredientSpec>()

            for (spec in recipe.ingredients) {
                val candidates = usableItems.filter { item -> matchesSpec(item.name, spec) }
                // Prefer matching the item that expires soonest so cooking consumes urgent stock first!
                val bestMatch = candidates.minByOrNull { it.expiryDate }
                if (bestMatch != null) {
                    val isUrgent = bestMatch.getFreshnessStatus(
                        currentTimeMillis,
                        expiringThresholdDays
                    ) == FreshnessStatus.EXPIRING_SOON
                    matched.add(
                        MatchedIngredient(
                            spec = spec,
                            matchedFridgeItem = bestMatch,
                            isExpiringUrgent = isUrgent
                        )
                    )
                } else {
                    missing.add(spec)
                }
            }

            val totalRequired = recipe.ingredients.size.coerceAtLeast(1)
            val matchRatio = matched.size.toFloat() / totalRequired.toFloat()
            val urgentNames = matched.filter { it.isExpiringUrgent }.map { it.matchedFridgeItem.name }.distinct()

            val score = buildScore(
                matchRatio = matchRatio,
                matchedCount = matched.size,
                missingCount = missing.size,
                urgentCount = urgentNames.size,
                cookTimeMinutes = recipe.cookTimeMinutes,
                isAiGenerated = recipe.isAiGenerated
            )

            RecipeRecommendation(
                recipe = recipe,
                matchedIngredients = matched,
                missingIngredients = missing,
                urgentMatchedNames = urgentNames,
                matchRatio = matchRatio,
                priorityScore = score
            )
        }.sortedWith(
            compareByDescending<RecipeRecommendation> { it.priorityScore }
                .thenByDescending { it.matchRatio }
                .thenBy { it.recipe.cookTimeMinutes }
        )
    }

    fun matchesSpec(itemName: String, spec: RecipeIngredientSpec): Boolean {
        val normalizedItem = itemName.trim().lowercase()
        if (normalizedItem.isEmpty()) return false
        val keywords = listOf(spec.name) + spec.aliases
        return keywords.any { kw ->
            val cleanKw = kw.trim().lowercase()
            cleanKw.isNotEmpty() && (normalizedItem.contains(cleanKw) || cleanKw.contains(normalizedItem))
        }
    }

    private fun buildScore(
        matchRatio: Float,
        matchedCount: Int,
        missingCount: Int,
        urgentCount: Int,
        cookTimeMinutes: Int,
        isAiGenerated: Boolean
    ): Int {
        var score = (matchRatio * 100f).toInt()
        score += urgentCount * 40
        score += matchedCount * 10
        if (missingCount == 0 && matchedCount > 0) score += 25
        if (cookTimeMinutes <= 15) score += 5
        if (isAiGenerated) score += 15
        return score
    }
}
