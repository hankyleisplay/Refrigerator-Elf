package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.recipe.RecipeRecommendation
import com.example.ui.FridgeViewModel
import com.example.ui.components.CuteMascot
import com.example.ui.components.MascotExpression
import com.example.ui.theme.ExpiringAmber
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FridgeTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChefRecipeTabContent(
    viewModel: FridgeViewModel,
    onOpenSettings: () -> Unit,
    showToast: (String, String) -> Unit = { _, _ -> }
) {
    val recommendations by viewModel.recipeRecommendations.collectAsStateWithLifecycle()
    val rawFridgeItems by viewModel.rawFridgeItems.collectAsStateWithLifecycle()
    val activeCuisine by viewModel.selectedCuisineFilter.collectAsStateWithLifecycle()
    val aiRecipes by viewModel.aiGeneratedRecipes.collectAsStateWithLifecycle()
    val isGeneratingAi by viewModel.isGeneratingAiRecipes.collectAsStateWithLifecycle()
    val aiError by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    var preferencePrompt by remember { mutableStateOf("") }
    var selectedDetail by remember { mutableStateOf<RecipeRecommendation?>(null) }

    val ext = FridgeTheme.colors
    val filterTags = buildList {
        add("全部")
        add("即期搶救")
        add("立即可煮")
        if (aiRecipes.isNotEmpty()) add("AI 主廚特調")
        add("快手家常")
        add("減脂輕食")
        add("暖胃湯品")
        add("早餐輕食")
        add("深夜食堂")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hybrid Chef Studio Hero Card (Offline + Gemini AI)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ext.spiritCardBg),
                border = BorderStroke(1.dp, ext.spiritCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CuteMascot(
                            expression = MascotExpression.CHEF,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "小冰的靈感料理室",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (settings.hasGeminiApiKey) ext.freshContainer else ext.coldZoneContainer
                                ) {
                                    Text(
                                        text = if (settings.hasGeminiApiKey) "AI + 離線雙模" else "離線智慧配對",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (settings.hasGeminiApiKey) ext.onFreshContainer else ext.onColdZoneContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (rawFridgeItems.isEmpty()) {
                                    "目前冰箱還沒放入食材，已為您精選 16 道台灣家常料理，缺料可一鍵加入採買單！"
                                } else {
                                    "已根據冰箱 ${rawFridgeItems.size} 項庫存自動排序，優先搶救即期好料，絕不使用過期食材！"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (settings.hasGeminiApiKey) {
                        OutlinedTextField(
                            value = preferencePrompt,
                            onValueChange = { preferencePrompt = it },
                            placeholder = { Text("想吃什麼風格？例：15分鐘低卡晚餐、日式湯料理...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ext.cardElevated,
                                unfocusedContainerColor = ext.cardElevated,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = ext.cardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("優先清即期食材", "10分鐘快手菜", "高蛋白減脂", "暖胃熱湯").forEach { hint ->
                                AssistChip(
                                    onClick = { preferencePrompt = hint },
                                    label = { Text(hint, style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.requestAiRecipes(preferencePrompt) },
                            enabled = !isGeneratingAi,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isGeneratingAi) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("小冰 AI 主廚正在構思食譜中...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("召喚 Gemini AI 客製創意食譜", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("設定 Gemini API Key 解鎖雲端 AI 創意食譜（選填）", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (aiError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.expiredContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = aiError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onExpiredContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { viewModel.clearAiError() }) {
                                    Text("知道了", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Cuisine & Urgency Filter Row
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterTags) { tag ->
                    val selected = tag == activeCuisine
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectedCuisineFilter.value = tag },
                        label = {
                            val prefix = when (tag) {
                                "即期搶救" -> "🔥 "
                                "立即可煮" -> "✅ "
                                "AI 主廚特調" -> "✨ "
                                else -> ""
                            }
                            Text("$prefix$tag", style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = ext.cardElevated
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ext.cardBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // 3. Recipe Cards List
        if (recommendations.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🍲", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "此分類暫無符合條件的食譜",
                            style = MaterialTheme.typography.titleSmall
                        )
                        TextButton(onClick = { viewModel.selectedCuisineFilter.value = "全部" }) {
                            Text("查看全部食譜")
                        }
                    }
                }
            }
        } else {
            items(recommendations, key = { it.recipe.id }) { rec ->
                RecipeRecommendationCard(
                    rec = rec,
                    onClick = { selectedDetail = rec },
                    onAddMissing = {
                        viewModel.addMissingIngredientsToShopping(rec.missingIngredients)
                        showToast(
                            "已將《${rec.recipe.title}》缺少的 ${rec.missingIngredients.size} 項食材加入備忘清單！🛒",
                            "📝"
                        )
                    },
                    onCookNow = {
                        viewModel.cookRecipe(rec)
                        showToast(
                            "開煮《${rec.recipe.title}》！已自動扣減冰箱庫存，小冰親密度 +8 🍳💖",
                            "🎉"
                        )
                    }
                )
            }
        }
    }

    selectedDetail?.let { rec ->
        RecipeDetailDialog(
            rec = rec,
            onDismiss = { selectedDetail = null },
            onAddMissing = {
                viewModel.addMissingIngredientsToShopping(rec.missingIngredients)
                showToast("已將缺少的 ${rec.missingIngredients.size} 項食材加入備忘清單！🛒", "📝")
            },
            onCookNow = {
                viewModel.cookRecipe(rec)
                showToast("美味完食《${rec.recipe.title}》！已自動更新冰箱庫存 ✨", "🍳")
                selectedDetail = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeRecommendationCard(
    rec: RecipeRecommendation,
    onClick: () -> Unit,
    onAddMissing: () -> Unit,
    onCookNow: () -> Unit
) {
    val ext = FridgeTheme.colors
    val recipe = rec.recipe

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
        border = BorderStroke(
            1.dp,
            if (rec.rescuesExpiringFood) ExpiringAmber.copy(alpha = 0.45f) else ext.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(ext.coldZoneContainer, RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = recipe.emoji, fontSize = 26.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ext.subtleSurface
                        ) {
                            Text(
                                text = recipe.cuisineTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = recipe.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata & Match Status Badges
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (rec.rescuesExpiringFood) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ext.expiringContainer
                    ) {
                        Text(
                            text = "🔥 搶救 ${rec.urgentMatchedNames.joinToString("、")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.onExpiringContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (rec.canCookImmediately) ext.freshContainer else ext.subtleSurface
                ) {
                    Text(
                        text = if (rec.canCookImmediately) "✅ 食材齊全 100%" else "食材匹配 ${rec.matchPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (rec.canCookImmediately) FreshGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ext.subtleSurface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("${recipe.cookTimeMinutes}分", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${recipe.caloriesKcal} kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ingredient Match Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rec.matchedIngredients.forEach { matched ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (matched.isExpiringUrgent) ext.expiringContainer else ext.freshContainer
                    ) {
                        Text(
                            text = "✓ ${matched.matchedFridgeItem.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (matched.isExpiringUrgent) ext.onExpiringContainer else ext.onFreshContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                rec.missingIngredients.forEach { miss ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ext.subtleSurface
                    ) {
                        Text(
                            text = "缺 ${miss.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (rec.missingIngredients.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onAddMissing,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("補齊 ${rec.missingIngredients.size} 項缺料", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (rec.matchedIngredients.isNotEmpty()) {
                    Button(
                        onClick = onCookNow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("一鍵開煮扣庫存", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(
                        onClick = onClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("查看料理步驟 →", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeDetailDialog(
    rec: RecipeRecommendation,
    onDismiss: () -> Unit,
    onAddMissing: () -> Unit,
    onCookNow: () -> Unit
) {
    val ext = FridgeTheme.colors
    val recipe = rec.recipe

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(recipe.emoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "⏱ ${recipe.cookTimeMinutes} 分鐘 ‧ 難度${recipe.difficulty} ‧ 約 ${recipe.caloriesKcal} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = ext.cardBorder)

                Column {
                    Text("🥗 所需食材狀態", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        rec.matchedIngredients.forEach { m ->
                            Text(
                                text = "✅ ${m.spec.name}（冰箱現有：${m.matchedFridgeItem.name} ${m.matchedFridgeItem.formattedQuantity()}${m.matchedFridgeItem.unit}）",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onFreshContainer
                            )
                        }
                        rec.missingIngredients.forEach { miss ->
                            Text(
                                text = "🛒 缺少：${miss.name}（建議採買 ${miss.defaultQuantity.toInt().coerceAtLeast(1)} ${miss.defaultUnit}）",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Column {
                    Text("👩‍🍳 料理步驟", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recipe.steps.forEachIndexed { idx, step ->
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.spiritBubbleBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 小冰主廚秘訣：${recipe.chefTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.onSpiritBubble,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("關閉")
                    }
                    if (rec.missingIngredients.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onAddMissing,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text("缺料加採買")
                        }
                    }
                    if (rec.matchedIngredients.isNotEmpty()) {
                        Button(
                            onClick = onCookNow,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("完食扣庫存", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
