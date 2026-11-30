package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "fridge_items")
data class FridgeItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "蔬果", "肉類與生鮮", "蛋奶與乳製品", "飲料與醬料", "熟食剩菜", "其他"
    val quantity: Double,
    val unit: String,     // "個", "顆", "包", "瓶", "盒", etc.
    val addedDate: Long = System.currentTimeMillis(),
    val expiryDate: Long, // timestamp
    val location: String, // "冷藏", "冷凍", "常溫"
    val notes: String = "",
    val customEmoji: String = ""
) : Serializable {

    fun getDaysRemaining(currentTimeMillis: Long = System.currentTimeMillis()): Int {
        return DateUtils.daysRemaining(expiryDate, currentTimeMillis)
    }

    fun getFreshnessStatus(
        currentTimeMillis: Long = System.currentTimeMillis(),
        expiringThresholdDays: Int = 3
    ): FreshnessStatus {
        val days = getDaysRemaining(currentTimeMillis)
        return when {
            days < 0 -> FreshnessStatus.EXPIRED
            days <= expiringThresholdDays -> FreshnessStatus.EXPIRING_SOON
            else -> FreshnessStatus.FRESH
        }
    }

    fun displayEmoji(): String {
        if (customEmoji.isNotBlank()) return customEmoji
        return IngredientPresets.emojiFor(name, category)
    }

    fun formattedQuantity(): String = DateUtils.formatQuantity(quantity)
}

enum class FreshnessStatus {
    FRESH,          // 新鮮安全 (剩餘天數 > 門檻)
    EXPIRING_SOON,  // 即期搶救 (剩餘 0 ~ 門檻天)
    EXPIRED         // 已過期 (< 0天)
}
