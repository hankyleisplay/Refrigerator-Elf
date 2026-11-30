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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DateUtils
import com.example.data.FreshnessStatus
import com.example.data.FridgeItem
import com.example.data.IngredientPresets
import com.example.ui.FreshnessFilter
import com.example.ui.FridgeStats
import com.example.ui.FridgeViewModel
import com.example.ui.SortOrder
import com.example.ui.components.CuteMascot
import com.example.ui.components.MascotExpression
import com.example.ui.components.StatsHeroCard
import com.example.ui.components.StorageZoneSegmentedBar
import com.example.ui.theme.ExpiredRed
import com.example.ui.theme.ExpiringAmber
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FridgeTheme

@Composable
fun FridgeTabContent(
    viewModel: FridgeViewModel,
    onEditItem: (FridgeItem) -> Unit,
    statistics: FridgeStats,
    onJumpToRecipes: () -> Unit = {},
    showToast: (String, String) -> Unit = { _, _ -> }
) {
    val items by viewModel.fridgeItems.collectAsStateWithLifecycle()
    val rawItems by viewModel.rawFridgeItems.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeCategory by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val activeLocation by viewModel.selectedLocationFilter.collectAsStateWithLifecycle()
    val activeFreshness by viewModel.selectedFreshnessFilter.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    var showSortMenu by remember { mutableStateOf(false) }
    val categories = listOf("全部") + IngredientPresets.categories
    val ext = FridgeTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Freshness Hero Summary Card
        item {
            StatsHeroCard(
                stats = statistics,
                activeFilter = activeFreshness,
                onSelectFilter = { viewModel.selectedFreshnessFilter.value = it },
                onClearExpired = {
                    val removed = viewModel.clearAllExpiredItems()
                    if (removed > 0) {
                        showToast("已將 $removed 項過期食材清理完畢，冷藏室煥然一新！🧹", "✨")
                    }
                }
            )
        }

        // 2. Expiring Soon Smart Recipe Callout Banner
        if (statistics.expiringSoon > 0) {
            item {
                Surface(
                    onClick = onJumpToRecipes,
                    shape = RoundedCornerShape(16.dp),
                    color = ext.expiringContainer,
                    border = BorderStroke(1.dp, ExpiringAmber.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🍳", fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "有 ${statistics.expiringSoon} 項食材即將到期！",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.onExpiringContainer
                            )
                            Text(
                                text = "點此前往「靈感食譜」，讓小冰推薦優先消耗料理 →",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onExpiringContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Storage Zone Segmented Tabs (全部 / 冷藏 / 冷凍 / 常溫)
        item {
            StorageZoneSegmentedBar(
                selectedZone = activeLocation,
                stats = statistics,
                onSelectZone = { viewModel.selectedLocationFilter.value = it }
            )
        }

        // 4. Search & Sort Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.searchQuery.value = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input"),
                    placeholder = { Text("搜尋食材名稱、分類或備註...", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "搜尋",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "清除")
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.cardBorder,
                        focusedContainerColor = ext.cardElevated,
                        unfocusedContainerColor = ext.cardElevated
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Box {
                    Surface(
                        onClick = { showSortMenu = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("sort_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "排序",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = order.label,
                                        fontWeight = if (viewModel.selectedSortOrder.value == order) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                },
                                onClick = {
                                    viewModel.selectedSortOrder.value = order
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // 5. Category Filter Carousel
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == activeCategory
                    val prefix = if (cat == "全部") "✨ " else "${IngredientPresets.categoryEmoji(cat)} "
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectedCategoryFilter.value = cat },
                        label = { Text("$prefix$cat", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = ext.cardElevated
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = ext.cardBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("category_chip_$cat")
                    )
                }
            }
        }

        // 6. Inventory List or Warm Empty State
        if (rawItems.isEmpty()) {
            item {
                WarmEmptyFridgeCard(
                    onLoadSamplePack = {
                        viewModel.addStarterSamplePack()
                        showToast("已載入 6 項日常食材範本！快試試食譜推薦與篩選吧～🥦", "🎉")
                    },
                    onQuickAddPreset = { presetName ->
                        IngredientPresets.matchByName(presetName)?.let { preset ->
                            viewModel.addPresetToFridge(preset)
                            showToast("已將 [${preset.name}] 放進${preset.defaultLocation}（建議保存 ${preset.recommendedDays} 天）✨", preset.emoji)
                        }
                    }
                )
            }
        } else if (items.isEmpty()) {
            item {
                FilteredEmptyCard(
                    onResetFilters = {
                        viewModel.searchQuery.value = ""
                        viewModel.selectedCategoryFilter.value = "全部"
                        viewModel.selectedLocationFilter.value = "全部"
                        viewModel.selectedFreshnessFilter.value = FreshnessFilter.ALL
                    }
                )
            }
        } else {
            items(items, key = { it.id }) { item ->
                FridgeItemCard(
                    item = item,
                    expiringThresholdDays = settings.expiringThresholdDays,
                    onCardClick = { onEditItem(item) },
                    onIncreaseQty = {
                        viewModel.quickAdjustQuantity(item, 0.5)
                        showToast("補充了 [${item.name}] 庫存 ✨", item.displayEmoji())
                    },
                    onDecreaseQty = {
                        val nextQty = item.quantity - 0.5
                        if (nextQty <= 0.0) {
                            showToast("[${item.name}] 完食惜食 +3 點！已自動記在備忘清單囉～🍽️", "🌈")
                        } else {
                            showToast("使用了部分 [${item.name}]，剩餘 ${DateUtils.formatQuantity(nextQty)}${item.unit}", "🥄")
                        }
                        viewModel.quickAdjustQuantity(item, -0.5)
                    },
                    onConsumeClick = {
                        if (item.getDaysRemaining() < 0) {
                            viewModel.discardFridgeItem(item, autoAddToShoppingList = false)
                            showToast("已清理過期的 [${item.name}]，守護家人健康！🧹", "🍃")
                        } else {
                            viewModel.consumeFridgeItem(item, autoAddToShoppingList = true)
                            showToast("太棒了！順利完食 [${item.name}]，惜食紀錄 +1 並已加入待買清單 💖", "😋")
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WarmEmptyFridgeCard(
    onLoadSamplePack: () -> Unit,
    onQuickAddPreset: (String) -> Unit
) {
    val ext = FridgeTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ext.spiritCardBg),
        border = BorderStroke(1.dp, ext.spiritCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CuteMascot(
                expression = MascotExpression.SLEEPY,
                modifier = Modifier.size(116.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "冷藏室乾乾淨淨，小冰打盹中 💤",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "點擊右下角「＋」登錄食材，或直接點選下方常見食材秒速入庫！",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onLoadSamplePack,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("一鍵載入範例冰箱體驗", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "⚡ 點擊秒速入庫常備食材",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("雞蛋", "鮮奶", "高麗菜", "牛番茄", "雞胸肉", "板豆腐").forEach { staple ->
                    val emoji = IngredientPresets.matchByName(staple)?.emoji ?: "✨"
                    AssistChip(
                        onClick = { onQuickAddPreset(staple) },
                        label = { Text("+ $emoji $staple", style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilteredEmptyCard(onResetFilters: () -> Unit) {
    val ext = FridgeTheme.colors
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
            Text("🔍", fontSize = 36.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "找不到符合目前篩選條件的食材",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onResetFilters) {
                Text("重設所有篩選條件")
            }
        }
    }
}

@Composable
fun FridgeItemCard(
    item: FridgeItem,
    expiringThresholdDays: Int = 3,
    onCardClick: () -> Unit,
    onIncreaseQty: () -> Unit,
    onDecreaseQty: () -> Unit,
    onConsumeClick: () -> Unit
) {
    val ext = FridgeTheme.colors
    val now = System.currentTimeMillis()
    val daysLeft = item.getDaysRemaining(now)
    val status = item.getFreshnessStatus(now, expiringThresholdDays)

    val (badgeBg, badgeText, statusLabel) = when (status) {
        FreshnessStatus.EXPIRED -> Triple(
            ext.expiredContainer,
            ext.onExpiredContainer,
            "已過期 ${-daysLeft} 天"
        )
        FreshnessStatus.EXPIRING_SOON -> Triple(
            ext.expiringContainer,
            ext.onExpiringContainer,
            if (daysLeft == 0) "今天到期！" else "即期 ‧ 剩 $daysLeft 天"
        )
        FreshnessStatus.FRESH -> Triple(
            ext.freshContainer,
            ext.onFreshContainer,
            "剩餘 $daysLeft 天"
        )
    }

    val (zoneBg, zoneText) = when (item.location) {
        "冷凍" -> ext.freezerZoneContainer to ext.onFreezerZoneContainer
        "常溫" -> ext.pantryZoneContainer to ext.onPantryZoneContainer
        else -> ext.coldZoneContainer to ext.onColdZoneContainer
    }

    val barProgress = when {
        daysLeft < 0 -> 1f
        daysLeft == 0 -> 0.12f
        else -> (daysLeft / 14f).coerceIn(0.15f, 1f)
    }
    val barColor = when (status) {
        FreshnessStatus.EXPIRED -> ExpiredRed
        FreshnessStatus.EXPIRING_SOON -> ExpiringAmber
        FreshnessStatus.FRESH -> FreshGreen
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("fridge_item_card_${item.name}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
        border = BorderStroke(
            width = 1.dp,
            color = if (status == FreshnessStatus.EXPIRED) ExpiredRed.copy(alpha = 0.35f) else ext.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Soft rounded squircle emoji avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(zoneBg, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.displayEmoji(), fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(zoneBg, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.location,
                                style = MaterialTheme.typography.labelSmall,
                                color = zoneText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(badgeBg, RoundedCornerShape(7.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeText
                            )
                        }
                        Text(
                            text = "效期 ${DateUtils.formatDate(item.expiryDate, "MM/dd")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Right quantity stepper + finish action
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        onClick = onConsumeClick,
                        shape = RoundedCornerShape(10.dp),
                        color = if (status == FreshnessStatus.EXPIRED) {
                            ext.expiredContainer
                        } else {
                            ext.freshContainer
                        },
                        modifier = Modifier.testTag("delete_item_${item.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (status == FreshnessStatus.EXPIRED) {
                                    Icons.Default.DeleteOutline
                                } else {
                                    Icons.Default.Check
                                },
                                contentDescription = if (status == FreshnessStatus.EXPIRED) "清理過期" else "完食",
                                tint = if (status == FreshnessStatus.EXPIRED) ext.onExpiredContainer else ext.onFreshContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (status == FreshnessStatus.EXPIRED) "清理" else "完食",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (status == FreshnessStatus.EXPIRED) ext.onExpiredContainer else ext.onFreshContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(ext.subtleSurface, RoundedCornerShape(18.dp))
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = onDecreaseQty,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "減少",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${item.formattedQuantity()}${item.unit}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 5.dp)
                        )
                        IconButton(
                            onClick = onIncreaseQty,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "增加",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "💡 ${item.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtle freshness progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ext.subtleSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(barProgress)
                        .background(barColor, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}
