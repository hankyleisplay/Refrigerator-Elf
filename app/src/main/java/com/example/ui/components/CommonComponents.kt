package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FridgeItem
import com.example.ui.FreshnessFilter
import com.example.ui.FridgeStats
import com.example.ui.theme.ExpiredRed
import com.example.ui.theme.ExpiringAmber
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FridgeTheme

@Composable
fun CutieToastOverlay(
    message: String,
    icon: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = FridgeTheme.colors
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ext.toastBg),
        border = BorderStroke(1.5.dp, ext.toastBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onDismiss() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(ext.toastBorder.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Text(
                text = message,
                color = ext.onToast,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatsHeroCard(
    stats: FridgeStats,
    activeFilter: FreshnessFilter = FreshnessFilter.ALL,
    onSelectFilter: (FreshnessFilter) -> Unit = {},
    onClearExpired: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = FridgeTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
        border = BorderStroke(1.dp, ext.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Freshness Health Ring
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val ringColor = when {
                        stats.expired > 0 -> ExpiredRed
                        stats.expiringSoon > 0 -> ExpiringAmber
                        else -> FreshGreen
                    }
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (stats.healthScore / 100f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${stats.healthScore}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "冰箱盤點摘要",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val statusHint = when {
                        stats.total == 0 -> "溫室目前空空的，準備迎接新鮮好料 ✨"
                        stats.expired > 0 -> "有 ${stats.expired} 項過期食材待清理，點擊下方標籤可快篩"
                        stats.expiringSoon > 0 -> "有 ${stats.expiringSoon} 項即期好料，去靈感食譜優先開煮吧！"
                        else -> "所有庫存皆在最佳賞味期，鮮度滿分 🌿"
                    }
                    Text(
                        text = statusHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (stats.expired > 0 && onClearExpired != null) {
                    TextButton(onClick = onClearExpired) {
                        Text(
                            text = "清理過期",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InteractiveStatPill(
                    label = "食材總量",
                    value = stats.total.toString(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    selected = activeFilter == FreshnessFilter.ALL,
                    onClick = { onSelectFilter(FreshnessFilter.ALL) },
                    modifier = Modifier.weight(1f)
                )
                InteractiveStatPill(
                    label = "新鮮安全",
                    value = stats.fresh.toString(),
                    accentColor = FreshGreen,
                    selected = activeFilter == FreshnessFilter.FRESH,
                    onClick = { onSelectFilter(FreshnessFilter.FRESH) },
                    modifier = Modifier.weight(1f)
                )
                InteractiveStatPill(
                    label = "即期食材",
                    value = stats.expiringSoon.toString(),
                    accentColor = ExpiringAmber,
                    selected = activeFilter == FreshnessFilter.EXPIRING_SOON,
                    onClick = { onSelectFilter(FreshnessFilter.EXPIRING_SOON) },
                    modifier = Modifier.weight(1f)
                )
                InteractiveStatPill(
                    label = "已過期",
                    value = stats.expired.toString(),
                    accentColor = ExpiredRed,
                    selected = activeFilter == FreshnessFilter.EXPIRED,
                    onClick = { onSelectFilter(FreshnessFilter.EXPIRED) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InteractiveStatPill(
    label: String,
    value: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f) else FridgeTheme.colors.subtleSurface,
        label = "stat_pill_bg"
    )
    val border = if (selected) BorderStroke(1.5.dp, accentColor) else null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = border,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StorageZoneSegmentedBar(
    selectedZone: String,
    stats: FridgeStats,
    onSelectZone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val zones = listOf(
        Triple("全部", "🏠", stats.total),
        Triple("冷藏", "❄️", stats.coldCount),
        Triple("冷凍", "🧊", stats.frozenCount),
        Triple("常溫", "🧺", stats.pantryCount)
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = FridgeTheme.colors.subtleSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            zones.forEach { (zone, icon, count) ->
                val isSelected = selectedZone == zone
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) FridgeTheme.colors.cardElevated else Color.Transparent,
                    label = "zone_tab_bg"
                )
                Surface(
                    onClick = { onSelectZone(zone) },
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = icon, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (zone == "全部") "全部" else "$zone $count",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryVisual(val name: String, val emoji: String, val color: Color)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompactCategoryDistributionCard(
    items: List<FridgeItem>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val ext = FridgeTheme.colors
    val total = items.size.toFloat().coerceAtLeast(1f)
    val counts = items.groupingBy { it.category }.eachCount()

    val visuals = listOf(
        CategoryVisual("蔬果", "🥬", Color(0xFF10B981)),
        CategoryVisual("肉類與生鮮", "🥩", Color(0xFFF43F5E)),
        CategoryVisual("蛋奶與乳製品", "🥛", Color(0xFF3B82F6)),
        CategoryVisual("飲料與醬料", "🍹", Color(0xFFF59E0B)),
        CategoryVisual("熟食剩菜", "🍲", Color(0xFF8B5CF6)),
        CategoryVisual("其他", "🍱", Color(0xFF64748B))
    ).filter { (counts[it.name] ?: 0) > 0 }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardElevated),
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 食材種類結構",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "共 ${items.size} 項",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Multi-segment stacked bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(ext.subtleSurface),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                visuals.forEach { vis ->
                    val count = counts[vis.name] ?: 0
                    val weight = (count / total).coerceAtLeast(0.04f)
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .background(vis.color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                visuals.forEach { vis ->
                    val count = counts[vis.name] ?: 0
                    val pct = ((count / total) * 100).toInt()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(vis.color, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${vis.emoji}${vis.name} $count ($pct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
