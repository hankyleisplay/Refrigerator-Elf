package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ConsumptionAction
import com.example.data.ConsumptionRecord
import com.example.data.DateUtils
import com.example.data.FreshnessStatus
import com.example.data.FridgeItem
import com.example.data.FridgeRepository
import com.example.data.IngredientPreset
import com.example.data.IngredientPresets
import com.example.data.ShoppingItem
import com.example.data.ThemeMode
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.data.userPrefsDataStore
import com.example.notification.ExpiryReminderScheduler
import com.example.notification.FridgeNotificationHelper
import com.example.recipe.AiRecipeResult
import com.example.recipe.GeminiRecipeService
import com.example.recipe.LocalRecipeCatalog
import com.example.recipe.RecipeIngredientSpec
import com.example.recipe.RecipeMatcher
import com.example.recipe.RecipeRecommendation
import com.example.recipe.RecipeTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FridgeViewModel(
    application: Application,
    private val repository: FridgeRepository = FridgeRepository(
        AppDatabase.getDatabase(application).fridgeDao()
    ),
    private val prefsRepository: UserPreferencesRepository = UserPreferencesRepository(
        application.userPrefsDataStore
    ),
    private val geminiService: GeminiRecipeService = GeminiRecipeService()
) : AndroidViewModel(application) {

    // --- Filter & Sorting state ---
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow("全部")
    val selectedLocationFilter = MutableStateFlow("全部") // 全部, 冷藏, 冷凍, 常溫
    val selectedFreshnessFilter = MutableStateFlow(FreshnessFilter.ALL)
    val selectedSortOrder = MutableStateFlow(SortOrder.EXPIRY_ASC)

    // --- Recipe Filter & AI State ---
    val selectedCuisineFilter = MutableStateFlow("全部")
    private val _aiGeneratedRecipes = MutableStateFlow<List<RecipeTemplate>>(emptyList())
    val aiGeneratedRecipes: StateFlow<List<RecipeTemplate>> = _aiGeneratedRecipes.asStateFlow()

    private val _isGeneratingAiRecipes = MutableStateFlow(false)
    val isGeneratingAiRecipes: StateFlow<Boolean> = _isGeneratingAiRecipes.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    // Event-driven timestamp refreshed on lifecycle resume so day rollovers update cleanly
    // without running an infinite coroutine timer loop.
    private val clockTick = MutableStateFlow(System.currentTimeMillis())

    fun refreshFreshnessClock(nowMillis: Long = System.currentTimeMillis()) {
        clockTick.value = nowMillis
    }

    // --- User Settings ---
    val userSettings: StateFlow<UserSettings> = prefsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    // --- Main Lists from Room ---
    val rawFridgeItems: StateFlow<List<FridgeItem>> = repository.allFridgeItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val shoppingItems: StateFlow<List<ShoppingItem>> = repository.allShoppingItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val consumptionRecords: StateFlow<List<ConsumptionRecord>> = repository.allConsumptionRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private data class FilterCriteria(
        val query: String,
        val category: String,
        val location: String,
        val freshness: FreshnessFilter,
        val sortOrder: SortOrder
    )

    private val filterCriteriaFlow = combine(
        searchQuery,
        selectedCategoryFilter,
        selectedLocationFilter,
        selectedFreshnessFilter,
        selectedSortOrder
    ) { q, cat, loc, fresh, sort ->
        FilterCriteria(q, cat, loc, fresh, sort)
    }

    // --- Filtered Fridge Items Flow ---
    val fridgeItems: StateFlow<List<FridgeItem>> = combine(
        rawFridgeItems,
        filterCriteriaFlow,
        userSettings,
        clockTick
    ) { items, criteria, settings, now ->
        var filteredList = items

        if (criteria.query.isNotBlank()) {
            filteredList = filteredList.filter {
                it.name.contains(criteria.query, ignoreCase = true) ||
                    it.notes.contains(criteria.query, ignoreCase = true) ||
                    it.category.contains(criteria.query, ignoreCase = true)
            }
        }

        if (criteria.category != "全部") {
            filteredList = filteredList.filter { it.category == criteria.category }
        }

        if (criteria.location != "全部") {
            filteredList = filteredList.filter { it.location == criteria.location }
        }

        if (criteria.freshness != FreshnessFilter.ALL) {
            filteredList = filteredList.filter { item ->
                val status = item.getFreshnessStatus(now, settings.expiringThresholdDays)
                when (criteria.freshness) {
                    FreshnessFilter.ALL -> true
                    FreshnessFilter.FRESH -> status == FreshnessStatus.FRESH
                    FreshnessFilter.EXPIRING_SOON -> status == FreshnessStatus.EXPIRING_SOON
                    FreshnessFilter.EXPIRED -> status == FreshnessStatus.EXPIRED
                }
            }
        }

        when (criteria.sortOrder) {
            SortOrder.NAME_ASC -> filteredList.sortedBy { it.name }
            SortOrder.EXPIRY_ASC -> filteredList.sortedBy { it.expiryDate }
            SortOrder.EXPIRY_DESC -> filteredList.sortedByDescending { it.expiryDate }
            SortOrder.ADDED_DESC -> filteredList.sortedByDescending { it.addedDate }
            SortOrder.QUANTITY_DESC -> filteredList.sortedByDescending { it.quantity }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Statistics Flow ---
    val statistics: StateFlow<FridgeStats> = combine(
        rawFridgeItems,
        userSettings,
        clockTick
    ) { items, settings, now ->
        var freshCount = 0
        var expiringSoonCount = 0
        var expiredCount = 0
        var coldCount = 0
        var frozenCount = 0
        var pantryCount = 0

        items.forEach { item ->
            when (item.getFreshnessStatus(now, settings.expiringThresholdDays)) {
                FreshnessStatus.FRESH -> freshCount++
                FreshnessStatus.EXPIRING_SOON -> expiringSoonCount++
                FreshnessStatus.EXPIRED -> expiredCount++
            }
            when (item.location) {
                "冷凍" -> frozenCount++
                "常溫" -> pantryCount++
                else -> coldCount++
            }
        }

        val total = items.size
        val healthScore = if (total == 0) {
            100
        } else {
            (((freshCount * 100f) + (expiringSoonCount * 65f)) / total.toFloat())
                .toInt()
                .coerceIn(0, 100)
        }

        FridgeStats(
            total = total,
            fresh = freshCount,
            expiringSoon = expiringSoonCount,
            expired = expiredCount,
            coldCount = coldCount,
            frozenCount = frozenCount,
            pantryCount = pantryCount,
            healthScore = healthScore
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FridgeStats()
    )

    // --- Zero-Waste & Achievement Analytics Flow ---
    val zeroWasteStats: StateFlow<ZeroWasteStats> = combine(
        consumptionRecords,
        rawFridgeItems,
        userSettings
    ) { records, currentItems, settings ->
        val consumedCount = records.count { it.isConsumed }
        val wastedCount = records.count { it.isWasted }
        val totalHandled = consumedCount + wastedCount
        val rate = if (totalHandled == 0) {
            100
        } else {
            ((consumedCount * 100f) / totalHandled.toFloat()).toInt().coerceIn(0, 100)
        }

        val badges = buildAchievementBadges(
            totalInFridge = currentItems.size,
            distinctCategories = currentItems.map { it.category }.distinct().size,
            consumedCount = consumedCount,
            wastedCount = wastedCount,
            zeroWasteRate = rate,
            spiritBondPoints = settings.spiritBondPoints
        )

        ZeroWasteStats(
            consumedCount = consumedCount,
            wastedCount = wastedCount,
            zeroWasteRatePercent = rate,
            recentRecords = records.take(8),
            badges = badges
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ZeroWasteStats()
    )

    // --- Smart Recipe Recommendations Flow ---
    val recipeRecommendations: StateFlow<List<RecipeRecommendation>> = combine(
        rawFridgeItems,
        _aiGeneratedRecipes,
        selectedCuisineFilter,
        userSettings,
        clockTick
    ) { items, aiRecipes, cuisineFilter, settings, now ->
        val combinedCatalog = aiRecipes + LocalRecipeCatalog.all
        val ranked = RecipeMatcher.recommend(
            fridgeItems = items,
            recipes = combinedCatalog,
            currentTimeMillis = now,
            expiringThresholdDays = settings.expiringThresholdDays
        )
        when (cuisineFilter) {
            "全部" -> ranked
            "即期搶救" -> ranked.filter { it.rescuesExpiringFood }
            "立即可煮" -> ranked.filter { it.canCookImmediately }
            else -> ranked.filter { it.recipe.cuisineTag == cuisineFilter }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecipeMatcher.recommend(emptyList(), LocalRecipeCatalog.all)
    )

    // --- Actions for Fridge Items ---
    fun addFridgeItem(
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiryDate: Long,
        location: String,
        notes: String,
        customEmoji: String = ""
    ) {
        viewModelScope.launch {
            if (name.isBlank()) return@launch
            val item = FridgeItem(
                name = name.trim(),
                category = category,
                quantity = quantity.coerceAtLeast(0.1),
                unit = unit.ifBlank { "個" },
                expiryDate = expiryDate,
                location = location,
                notes = notes.trim(),
                customEmoji = customEmoji
            )
            repository.insertFridgeItem(item)
            prefsRepository.addSpiritBondPoints(2)
        }
    }

    fun addPresetToFridge(preset: IngredientPreset, quantity: Double = 1.0) {
        addFridgeItem(
            name = preset.name,
            category = preset.category,
            quantity = quantity,
            unit = preset.defaultUnit,
            expiryDate = DateUtils.addDaysEndOfDay(preset.recommendedDays),
            location = preset.defaultLocation,
            notes = preset.storageTip,
            customEmoji = preset.emoji
        )
    }

    /**
     * Populates a warm starter pack of realistic household items so users can immediately explore
     * expiry filters, analytics, and smart recipe matching on a fresh install.
     */
    fun addStarterSamplePack() {
        viewModelScope.launch {
            val samples = listOf(
                FridgeItem(
                    name = "牛番茄",
                    category = "蔬果",
                    quantity = 3.0,
                    unit = "顆",
                    expiryDate = DateUtils.addDaysEndOfDay(2), // 即期！可觸發番茄滑蛋搶救
                    location = "冷藏",
                    notes = "蒂頭朝下保鮮中",
                    customEmoji = "🍅"
                ),
                FridgeItem(
                    name = "雞蛋",
                    category = "蛋奶與乳製品",
                    quantity = 6.0,
                    unit = "顆",
                    expiryDate = DateUtils.addDaysEndOfDay(10),
                    location = "冷藏",
                    notes = "牧場冷藏蛋",
                    customEmoji = "🥚"
                ),
                FridgeItem(
                    name = "青蔥",
                    category = "蔬果",
                    quantity = 1.0,
                    unit = "把",
                    expiryDate = DateUtils.addDaysEndOfDay(1), // 即期！
                    location = "冷藏",
                    notes = "紙巾包覆保鮮",
                    customEmoji = "🌱"
                ),
                FridgeItem(
                    name = "高麗菜",
                    category = "蔬果",
                    quantity = 1.0,
                    unit = "顆",
                    expiryDate = DateUtils.addDaysEndOfDay(8),
                    location = "冷藏",
                    notes = "梨山高山脆甜高麗菜",
                    customEmoji = "🥬"
                ),
                FridgeItem(
                    name = "雞胸肉",
                    category = "肉類與生鮮",
                    quantity = 2.0,
                    unit = "盒",
                    expiryDate = DateUtils.addDaysEndOfDay(2), // 即期！
                    location = "冷藏",
                    notes = "健身晚餐備料",
                    customEmoji = "🍗"
                ),
                FridgeItem(
                    name = "去骨雞腿排",
                    category = "肉類與生鮮",
                    quantity = 2.0,
                    unit = "盒",
                    expiryDate = DateUtils.addDaysEndOfDay(25),
                    location = "冷凍",
                    notes = "平鋪冷凍分裝",
                    customEmoji = "🍖"
                )
            )
            samples.forEach { repository.insertFridgeItem(it) }
            prefsRepository.addSpiritBondPoints(5)
        }
    }

    fun updateFridgeItem(item: FridgeItem) {
        viewModelScope.launch {
            repository.updateFridgeItem(item)
        }
    }

    /**
     * Marks an item as happily finished/eaten (完食惜食) and optionally adds it to the shopping list.
     */
    fun consumeFridgeItem(item: FridgeItem, autoAddToShoppingList: Boolean = true) {
        viewModelScope.launch {
            repository.deleteFridgeItem(item)
            repository.logConsumption(
                itemName = item.name,
                category = item.category,
                quantity = item.quantity,
                unit = item.unit,
                action = ConsumptionAction.CONSUMED
            )
            prefsRepository.addSpiritBondPoints(3)
            if (autoAddToShoppingList) {
                insertOrMergeShoppingItem(item.name, 1.0, item.unit, item.category)
            }
        }
    }

    /**
     * Discards an expired or spoiled item (過期清理) and logs waste history honestly.
     */
    fun discardFridgeItem(item: FridgeItem, autoAddToShoppingList: Boolean = false) {
        viewModelScope.launch {
            repository.deleteFridgeItem(item)
            repository.logConsumption(
                itemName = item.name,
                category = item.category,
                quantity = item.quantity,
                unit = item.unit,
                action = ConsumptionAction.WASTED
            )
            if (autoAddToShoppingList) {
                insertOrMergeShoppingItem(item.name, 1.0, item.unit, item.category)
            }
        }
    }

    fun clearAllExpiredItems(): Int {
        val threshold = userSettings.value.expiringThresholdDays
        val now = System.currentTimeMillis()
        val expiredList = rawFridgeItems.value.filter {
            it.getFreshnessStatus(now, threshold) == FreshnessStatus.EXPIRED
        }
        if (expiredList.isEmpty()) return 0
        viewModelScope.launch {
            expiredList.forEach { item ->
                repository.deleteFridgeItem(item)
                repository.logConsumption(
                    itemName = item.name,
                    category = item.category,
                    quantity = item.quantity,
                    unit = item.unit,
                    action = ConsumptionAction.WASTED
                )
            }
        }
        return expiredList.size
    }

    fun deleteFridgeItem(item: FridgeItem, autoAddToShoppingList: Boolean = false) {
        if (item.getDaysRemaining() < 0) {
            discardFridgeItem(item, autoAddToShoppingList)
        } else {
            consumeFridgeItem(item, autoAddToShoppingList)
        }
    }

    fun quickAdjustQuantity(item: FridgeItem, change: Double) {
        viewModelScope.launch {
            val newQty = (item.quantity + change).coerceAtLeast(0.0)
            if (newQty <= 0.0) {
                repository.deleteFridgeItem(item)
                repository.logConsumption(
                    itemName = item.name,
                    category = item.category,
                    quantity = item.quantity,
                    unit = item.unit,
                    action = ConsumptionAction.CONSUMED
                )
                prefsRepository.addSpiritBondPoints(3)
                insertOrMergeShoppingItem(item.name, 1.0, item.unit, item.category)
            } else {
                repository.updateFridgeItem(item.copy(quantity = newQty))
                if (change < 0) {
                    repository.logConsumption(
                        itemName = item.name,
                        category = item.category,
                        quantity = -change,
                        unit = item.unit,
                        action = ConsumptionAction.CONSUMED
                    )
                    prefsRepository.addSpiritBondPoints(1)
                }
            }
        }
    }

    // --- Actions for Recipes (One-Tap Cook & Missing Shopping Sync) ---
    fun cookRecipe(recommendation: RecipeRecommendation) {
        viewModelScope.launch {
            recommendation.matchedIngredients.forEach { matched ->
                val current = repository.getFridgeItemById(matched.matchedFridgeItem.id) ?: return@forEach
                val deduct = if (current.unit == matched.spec.defaultUnit) {
                    matched.spec.defaultQuantity.coerceAtMost(current.quantity)
                } else {
                    1.0.coerceAtMost(current.quantity)
                }
                val remaining = current.quantity - deduct
                if (remaining <= 0.001) {
                    repository.deleteFridgeItem(current)
                    insertOrMergeShoppingItem(current.name, 1.0, current.unit, current.category)
                } else {
                    repository.updateFridgeItem(current.copy(quantity = remaining))
                }
                repository.logConsumption(
                    itemName = current.name,
                    category = current.category,
                    quantity = deduct,
                    unit = current.unit,
                    action = ConsumptionAction.CONSUMED
                )
            }
            prefsRepository.addSpiritBondPoints(8)
        }
    }

    fun addMissingIngredientsToShopping(missingSpecs: List<RecipeIngredientSpec>) {
        viewModelScope.launch {
            missingSpecs.forEach { spec ->
                insertOrMergeShoppingItem(
                    name = spec.name,
                    quantity = spec.defaultQuantity,
                    unit = spec.defaultUnit,
                    category = spec.category
                )
            }
        }
    }

    fun requestAiRecipes(preferenceHint: String = "") {
        if (_isGeneratingAiRecipes.value) return
        viewModelScope.launch {
            _isGeneratingAiRecipes.value = true
            _aiErrorMessage.value = null
            val settings = userSettings.value
            val result = geminiService.generateRecipes(
                apiKey = settings.effectiveGeminiApiKey,
                fridgeItems = rawFridgeItems.value,
                preferenceHint = preferenceHint,
                expiringThresholdDays = settings.expiringThresholdDays
            )
            when (result) {
                is AiRecipeResult.Success -> {
                    _aiGeneratedRecipes.value = result.recipes
                    selectedCuisineFilter.value = "AI 主廚特調"
                    prefsRepository.addSpiritBondPoints(4)
                }
                is AiRecipeResult.Error -> {
                    _aiErrorMessage.value = result.message
                }
            }
            _isGeneratingAiRecipes.value = false
        }
    }

    fun clearAiError() {
        _aiErrorMessage.value = null
    }

    // --- Actions for Shopping Items ---
    fun addShoppingItem(name: String, quantity: Double, unit: String, category: String) {
        viewModelScope.launch {
            insertOrMergeShoppingItem(name, quantity, unit, category)
        }
    }

    fun addPresetToShopping(preset: IngredientPreset) {
        viewModelScope.launch {
            insertOrMergeShoppingItem(
                name = preset.name,
                quantity = 1.0,
                unit = preset.defaultUnit,
                category = preset.category,
                suggestedLocation = preset.defaultLocation,
                suggestedDays = preset.recommendedDays
            )
        }
    }

    private suspend fun insertOrMergeShoppingItem(
        name: String,
        quantity: Double,
        unit: String,
        category: String,
        suggestedLocation: String = "",
        suggestedDays: Int = 0
    ) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val existing = repository.getAllShoppingItemsOnce().firstOrNull {
            !it.isChecked && it.name.equals(cleanName, ignoreCase = true)
        }
        if (existing != null) {
            repository.updateShoppingItem(existing.copy(quantity = existing.quantity + quantity.coerceAtLeast(0.5)))
        } else {
            val preset = IngredientPresets.matchByName(cleanName)
            val resolvedLoc = suggestedLocation.ifBlank { preset?.defaultLocation ?: "冷藏" }
            val resolvedDays = if (suggestedDays > 0) suggestedDays else (preset?.recommendedDays ?: 7)
            val resolvedCategory = if (category == "其他" && preset != null) preset.category else category
            val resolvedUnit = unit.ifBlank { preset?.defaultUnit ?: "個" }

            repository.insertShoppingItem(
                ShoppingItem(
                    name = cleanName,
                    quantity = quantity.coerceAtLeast(0.5),
                    unit = resolvedUnit,
                    category = resolvedCategory,
                    suggestedLocation = resolvedLoc,
                    suggestedDays = resolvedDays
                )
            )
        }
    }

    fun toggleShoppingItemChecked(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateShoppingItem(item.copy(isChecked = !item.isChecked))
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
        }
    }

    fun clearPurchasedShoppingItems() {
        viewModelScope.launch {
            repository.deleteCheckedShoppingItems()
        }
    }

    /**
     * Transfers checked shopping items into the fridge using smart preset shelf-life & storage zone!
     */
    fun transferBoughtItemsToFridge(defaultExpiryOffsetDays: Int = 7) {
        viewModelScope.launch {
            val bought = shoppingItems.value.filter { it.isChecked }
            if (bought.isEmpty()) return@launch

            bought.forEach { shoppingItem ->
                val preset = IngredientPresets.matchByName(shoppingItem.name)
                val days = when {
                    shoppingItem.suggestedDays > 0 -> shoppingItem.suggestedDays
                    preset != null -> preset.recommendedDays
                    else -> defaultExpiryOffsetDays
                }
                val location = when {
                    shoppingItem.suggestedLocation.isNotBlank() -> shoppingItem.suggestedLocation
                    preset != null -> preset.defaultLocation
                    else -> "冷藏"
                }
                val note = preset?.storageTip ?: "從採買清單入庫"

                val fridgeItem = FridgeItem(
                    name = shoppingItem.name,
                    category = shoppingItem.category,
                    quantity = shoppingItem.quantity,
                    unit = shoppingItem.unit,
                    expiryDate = DateUtils.addDaysEndOfDay(days),
                    location = location,
                    notes = note,
                    customEmoji = preset?.emoji ?: ""
                )
                repository.insertFridgeItem(fridgeItem)
                repository.deleteShoppingItem(shoppingItem)
            }
            prefsRepository.addSpiritBondPoints(bought.size * 2)
        }
    }

    // --- Spirit Companion & User Settings Actions ---
    fun petSpiritCompanion() {
        viewModelScope.launch {
            prefsRepository.addSpiritBondPoints(1)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setNotificationsEnabled(enabled)
            ExpiryReminderScheduler.syncSchedule(getApplication(), enabled)
        }
    }

    fun setExpiringThresholdDays(days: Int) {
        viewModelScope.launch {
            prefsRepository.setExpiringThresholdDays(days)
        }
    }

    fun setCustomGeminiApiKey(apiKey: String) {
        viewModelScope.launch {
            prefsRepository.setCustomGeminiApiKey(apiKey)
        }
    }

    fun triggerTestNotification(): Boolean {
        return FridgeNotificationHelper.notifyInventoryStatus(
            context = getApplication(),
            items = rawFridgeItems.value,
            expiringThresholdDays = userSettings.value.expiringThresholdDays,
            forceWhenHealthy = true
        )
    }

    private fun buildAchievementBadges(
        totalInFridge: Int,
        distinctCategories: Int,
        consumedCount: Int,
        wastedCount: Int,
        zeroWasteRate: Int,
        spiritBondPoints: Int
    ): List<AchievementBadge> {
        return listOf(
            AchievementBadge(
                id = "first_stock",
                emoji = "🌱",
                title = "溫室開張",
                description = "首次將新鮮食材登錄進小冰的守護名單",
                unlocked = totalInFridge > 0 || consumedCount > 0
            ),
            AchievementBadge(
                id = "rainbow_nutrition",
                emoji = "🌈",
                title = "五彩均衡家",
                description = "冰箱同時擁有 3 種以上不同類別的食材",
                unlocked = distinctCategories >= 3
            ),
            AchievementBadge(
                id = "zero_waste_star",
                emoji = "🥣",
                title = "完食小英雄",
                description = "累計完食惜食達 3 次以上",
                unlocked = consumedCount >= 3
            ),
            AchievementBadge(
                id = "eco_guardian",
                emoji = "🌍",
                title = "零浪費模範",
                description = "累計完食 8 次以上且惜食率維持 85% 以上",
                unlocked = consumedCount >= 8 && zeroWasteRate >= 85
            ),
            AchievementBadge(
                id = "spirit_bestie",
                emoji = "💖",
                title = "小冰摯友",
                description = "與小冰精靈親密度達到 Lv.3（35 點以上）",
                unlocked = spiritBondPoints >= 35
            ),
            AchievementBadge(
                id = "clean_keeper",
                emoji = "✨",
                title = "潔癖保鮮王",
                description = "擁有 5 項以上庫存且零過期紀錄",
                unlocked = totalInFridge >= 5 && wastedCount == 0
            )
        )
    }
}

class FridgeViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FridgeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FridgeViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

enum class SortOrder(val label: String) {
    EXPIRY_ASC("即期優先 ⏳"),
    EXPIRY_DESC("最久保存 ✨"),
    ADDED_DESC("最新入庫 🆕"),
    NAME_ASC("名稱排序 🔠"),
    QUANTITY_DESC("份量最多 📦")
}

enum class FreshnessFilter(val label: String) {
    ALL("全部"),
    FRESH("新鮮"),
    EXPIRING_SOON("即期搶救"),
    EXPIRED("已過期")
}

data class FridgeStats(
    val total: Int = 0,
    val fresh: Int = 0,
    val expiringSoon: Int = 0,
    val expired: Int = 0,
    val coldCount: Int = 0,
    val frozenCount: Int = 0,
    val pantryCount: Int = 0,
    val healthScore: Int = 100
)

data class AchievementBadge(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

data class ZeroWasteStats(
    val consumedCount: Int = 0,
    val wastedCount: Int = 0,
    val zeroWasteRatePercent: Int = 100,
    val recentRecords: List<ConsumptionRecord> = emptyList(),
    val badges: List<AchievementBadge> = emptyList()
)
