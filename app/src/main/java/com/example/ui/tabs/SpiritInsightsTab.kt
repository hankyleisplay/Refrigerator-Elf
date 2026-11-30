package com.example.ui.tabs

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FreshnessStatus
import com.example.ui.AchievementBadge
import com.example.ui.FridgeViewModel
import com.example.ui.components.CompactCategoryDistributionCard
import com.example.ui.components.CuteMascot
import com.example.ui.components.MascotExpression
import com.example.ui.theme.ExpiredRed
import com.example.ui.theme.ExpiringAmber
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FridgeTheme
import kotlinx.coroutines.delay

@Composable
fun FridgeSpiritTabContent(
    viewModel: FridgeViewModel,
    onJumpToRecipes: () -> Unit = {},
    showToast: (String, String) -> Unit = { _, _ -> }
) {
    val items by viewModel.rawFridgeItems.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val zeroWaste by viewModel.zeroWasteStats.collectAsStateWithLifecycle()

    val now = System.currentTimeMillis()
    val expiredItems = items.filter { it.getFreshnessStatus(now, settings.expiringThresholdDays) == FreshnessStatus.EXPIRED }
    val expiringItems = items.filter { it.getFreshnessStatus(now, settings.expiringThresholdDays) == FreshnessStatus.EXPIRING_SOON }

    var showLoveBurst by remember { mutableStateOf(false) }
    LaunchedEffect(showLoveBurst) {
        if (showLoveBurst) {
            delay(1800)
            showLoveBurst = false
        }
    }

    val currentExpression = when {
        showLoveBurst -> MascotExpression.LOVE
        items.isEmpty() -> MascotExpression.SLEEPY
        expiredItems.isNotEmpty() -> MascotExpression.SAD
        expiringItems.isNotEmpty() -> MascotExpression.WORRIED
        else -> MascotExpression.HAPPY
    }

    val infiniteTransition = rememberInfiniteTransition(label = "spirit_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val kitchenTips = listOf(
        "🥚 雞蛋尖端朝下、鈍端朝上放冷藏內側，避開冰箱門邊溫差，保鮮期可延長一倍喔！",
        "🍅 番茄、蘋果會釋放天然乙烯氣體催熟周圍蔬菜，建議單獨裝袋與葉菜隔開保存！",
        "🥩 生鮮肉類若兩天內不料理，擦乾血水後平鋪密封冷凍，最能鎖住肉汁與鮮甜！",
        "🥬 葉菜類先別水洗，用微濕廚房紙巾包住根部裝袋直立冷藏，翠綠水嫩一整週！",
        "🍞 吐司吃不完千萬別放冷藏（澱粉會加速老化乾硬），直接分片冷凍回烤跟剛出爐一樣鬆軟！",
        "🥛 開封後的鮮奶與豆漿請放冷藏中層內側，冰箱門邊開關溫差最大最容易變質唷！"
    )
    var currentTipIdx by remember { mutableIntStateOf(0) }

    val ext = FridgeTheme.colors

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Interactive Guardian Spirit Greenhouse Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = ext.spiritCardBg),
                border = BorderStroke(1.5.dp, ext.spiritCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = settings.spiritTitle,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "親密度 ${settings.spiritBondPoints} / ${settings.nextLevelTarget} 💖",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bond progress bar
                    val bondRatio = (settings.spiritBondPoints.toFloat() / settings.nextLevelTarget.toFloat()).coerceIn(0.06f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ext.subtleSurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(bondRatio)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Interactive Mascot (tap to pet!)
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .offset(y = floatOffset.dp)
                            .clickable {
                                showLoveBurst = true
                                viewModel.petSpiritCompanion()
                                showToast("摸摸小冰的頭～小冰開心地轉圈圈！親密度 +1 🐾💖", "🥰")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        CuteMascot(
                            expression = currentExpression,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        text = "👆 輕觸摸摸小冰互動",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Warm Speech Bubble
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.spiritBubbleBg,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val dialogue = when {
                            showLoveBurst -> "嘿嘿～最喜歡跟主人一起整理冰箱了！每一樣被珍惜吃完的食材都在發光唷～🌸✨"
                            items.isEmpty() -> "呼嚕嚕...冷藏室打掃得好乾淨呀！出門採買前可以先寫在備忘清單，買回來一鍵就能歸庫喔～🐾"
                            expiredItems.isNotEmpty() -> "嗚嗚...發現有 ${expiredItems.size} 項食材不小心過期了💔 為了腸胃健康我們先清理掉，下次讓小冰提早提醒你開煮！"
                            expiringItems.isNotEmpty() -> "主人注意～有 ${expiringItems.size} 項食材（像是「${expiringItems.first().name}」）快到期囉！快去靈感食譜看看小冰準備的搶救料理吧！🍲"
                            else -> "太完美啦！目前 ${items.size} 項食材全都新鮮飽滿，小冰幫主人蓋上『模範惜食管家』印章！🌿💖"
                        }
                        Text(
                            text = dialogue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.onSpiritBubble,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        // 2. Zero-Waste Analytics Dashboard Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌍 惜食生活儀表板",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Zero-waste circular gauge
                        Box(
                            modifier = Modifier.size(76.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val rate = zeroWaste.zeroWasteRatePercent
                            val gaugeColor = when {
                                rate >= 80 -> FreshGreen
                                rate >= 50 -> ExpiringAmber
                                else -> ExpiredRed
                            }
                            val trackColor = ext.subtleSurface
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 8.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = gaugeColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (rate / 100f),
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$rate%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "惜食率",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.freshContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("😋 完食惜食累計", style = MaterialTheme.typography.labelMedium, color = ext.onFreshContainer)
                                    Text("${zeroWaste.consumedCount} 次", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ext.onFreshContainer)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.expiredContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🥀 過期丟棄累計", style = MaterialTheme.typography.labelMedium, color = ext.onExpiredContainer)
                                    Text("${zeroWaste.wastedCount} 次", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ext.onExpiredContainer)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Category Proportion Visual Card (when items exist)
        if (items.isNotEmpty()) {
            item {
                CompactCategoryDistributionCard(items = items)
            }
        }

        // 4. Urgent Rescue & Overdue Inspection Alerts
        if (expiringItems.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.expiringContainer),
                    border = BorderStroke(1.dp, ExpiringAmber.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "⏳ 即期搶救名單（${expiringItems.size} 項）",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.onExpiringContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        expiringItems.forEach { item ->
                            val rem = item.getDaysRemaining(now)
                            val dayStr = if (rem == 0) "今天到期" else "剩 $rem 天"
                            Text(
                                text = "• ${item.displayEmoji()} ${item.name}（${item.formattedQuantity()}${item.unit} ‧ $dayStr）",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onExpiringContainer,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onJumpToRecipes,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ExpiringAmber),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("前往靈感食譜優先消耗 🍳", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (expiredItems.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.expiredContainer),
                    border = BorderStroke(1.dp, ExpiredRed.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "💔 過期清理提醒（${expiredItems.size} 項）",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ext.onExpiredContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        expiredItems.forEach { item ->
                            val ago = -item.getDaysRemaining(now)
                            Text(
                                text = "• ${item.displayEmoji()} ${item.name}（位於${item.location} ‧ 已過期 $ago 天）",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.onExpiredContainer,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                val count = viewModel.clearAllExpiredItems()
                                showToast("已一鍵清除 $count 項過期食材！🧹", "✨")
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ext.onExpiredContainer.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("一鍵清理所有過期食材", color = ext.onExpiredContainer, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 5. Unlockable Achievement Badges Gallery
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val unlockedCount = zeroWaste.badges.count { it.unlocked }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏅 惜食榮譽徽章館",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "已解鎖 $unlockedCount / ${zeroWaste.badges.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    zeroWaste.badges.chunked(2).forEach { rowBadges ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowBadges.forEach { badge ->
                                BadgeTile(badge = badge, modifier = Modifier.weight(1f))
                            }
                            if (rowBadges.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 6. Tap-to-Cycle Preservation Wisdom Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ext.subtleSurface),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        currentTipIdx = (currentTipIdx + 1) % kitchenTips.size
                    }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📚", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "小冰的食材保鮮小學堂",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "點擊換一則 🔄",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = kitchenTips[currentTipIdx],
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeTile(
    badge: AchievementBadge,
    modifier: Modifier = Modifier
) {
    val ext = FridgeTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (badge.unlocked) ext.coldZoneContainer.copy(alpha = 0.55f) else ext.subtleSurface,
        border = if (badge.unlocked) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
        modifier = modifier.alpha(if (badge.unlocked) 1f else 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = if (badge.unlocked) badge.emoji else "🔒", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}
