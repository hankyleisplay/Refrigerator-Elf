package com.example.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.FreshnessStatus
import com.example.data.FridgeItem

object FridgeNotificationHelper {

    const val CHANNEL_ID = "fridge_expiry_reminders"
    private const val NOTIFICATION_ID = 2026

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "小冰食材保鮮提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "每日定期檢查冰箱內即將到期與已過期的食材並發送貼心提醒"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Posts a summary notification for expiring-soon or expired items.
     * When [forceWhenHealthy] is true (e.g., user tapped "測試提醒"), posts an all-green status greeting too.
     * Returns true if a notification was dispatched.
     */
    fun notifyInventoryStatus(
        context: Context,
        items: List<FridgeItem>,
        expiringThresholdDays: Int = 3,
        forceWhenHealthy: Boolean = false
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val now = System.currentTimeMillis()
        val expired = items.filter { it.getFreshnessStatus(now, expiringThresholdDays) == FreshnessStatus.EXPIRED }
        val expiring = items.filter { it.getFreshnessStatus(now, expiringThresholdDays) == FreshnessStatus.EXPIRING_SOON }

        if (expired.isEmpty() && expiring.isEmpty() && !forceWhenHealthy) {
            return false
        }

        val (title, body) = when {
            expired.isNotEmpty() && expiring.isNotEmpty() -> {
                val expNames = expiring.take(2).joinToString("、") { it.name }
                "🧊 小冰保鮮警報：${expiring.size} 項即期、${expired.size} 項已過期" to
                    "快來搶救 $expNames 等即期好料，並清理過期食材守護健康唷！"
            }
            expiring.isNotEmpty() -> {
                val expNames = expiring.take(3).joinToString("、") { it.name }
                "⏰ 小冰暖心提醒：有 ${expiring.size} 項食材快到期囉！" to
                    "「$expNames」正在等主人開煮，打開靈感食譜看看今晚吃什麼吧～🍲"
            }
            expired.isNotEmpty() -> {
                val oldNames = expired.take(2).joinToString("、") { it.name }
                "💔 小冰清潔提醒：發現 ${expired.size} 項過期食材" to
                    "「$oldNames」已經超過保存期限，記得抽空整理冷藏室唷！"
            }
            else -> {
                "✨ 小冰巡檢完畢：冰箱目前 100% 新鮮安全！" to
                    if (items.isEmpty()) "目前冰箱空空的，出門採買記得打開備忘清單喔！"
                    else "共有 ${items.size} 項食材都在最佳賞味期內，主人超棒～🐾"
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
