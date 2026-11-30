package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ConsumptionAction {
    CONSUMED, // 完食惜食
    WASTED    // 過期丟棄
}

@Entity(tableName = "consumption_records")
data class ConsumptionRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemName: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val action: String, // ConsumptionAction.name
    val timestamp: Long = System.currentTimeMillis()
) {
    val isConsumed: Boolean get() = action == ConsumptionAction.CONSUMED.name
    val isWasted: Boolean get() = action == ConsumptionAction.WASTED.name
}
