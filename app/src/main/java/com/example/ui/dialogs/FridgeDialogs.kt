package com.example.ui.dialogs

import android.Manifest
import android.app.DatePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.FridgeItem
import com.example.data.IngredientPreset
import com.example.data.IngredientPresets
import com.example.data.ThemeMode
import com.example.data.UserSettings
import com.example.notification.FridgeNotificationHelper
import com.example.ui.theme.FridgeTheme
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FridgeItemAddEditDialog(
    item: FridgeItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiryMillis: Long,
        location: String,
        notes: String,
        customEmoji: String
    ) -> Unit
) {
    val isEdit = item != null
    val ext = FridgeTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(item?.name ?: "") }
    var category by remember { mutableStateOf(item?.category ?: "蔬果") }
    var quantityStr by remember { mutableStateOf(item?.let { DateUtils.formatQuantity(it.quantity) } ?: "1") }
    var unit by remember { mutableStateOf(item?.unit ?: "個") }
    var location by remember { mutableStateOf(item?.location ?: "冷藏") }
    var notes by remember { mutableStateOf(item?.notes ?: "") }
    var customEmoji by remember { mutableStateOf(item?.customEmoji ?: "") }
    var expiryTimeMillis by remember {
        mutableLongStateOf(item?.expiryDate ?: DateUtils.addDaysEndOfDay(7))
    }

    fun applyPreset(preset: IngredientPreset) {
        name = preset.name
        category = preset.category
        unit = preset.defaultUnit
        location = preset.defaultLocation
        expiryTimeMillis = DateUtils.addDaysEndOfDay(preset.recommendedDays)
        customEmoji = preset.emoji
        if (notes.isBlank()) {
            notes = preset.storageTip
        }
    }

    val matchedSuggestion = remember(name) {
        if (!isEdit && name.length >= 2) IngredientPresets.matchByName(name) else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.cardElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("add_item_dialog_card"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
                Text(
                    text = if (isEdit) "編輯冰箱食材檔案" else "✨ 登錄新食材入庫",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                // Quick Preset Picker (only when adding new item)
                if (!isEdit) {
                    Column {
                        Text(
                            text = "⚡ 常見食材智慧帶入（自動填妥分類/溫層/建議效期）",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(IngredientPresets.all) { preset ->
                                AssistChip(
                                    onClick = { applyPreset(preset) },
                                    label = { Text("${preset.emoji} ${preset.name}", style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }

                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_item_dialog_name"),
                        label = { Text("食材名稱（例：高麗菜、鮭魚切片）") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (matchedSuggestion != null && name != matchedSuggestion.name) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = { applyPreset(matchedSuggestion) },
                            shape = RoundedCornerShape(10.dp),
                            color = ext.coldZoneContainer
                        ) {
                            Text(
                                text = "💡 套用「${matchedSuggestion.emoji}${matchedSuggestion.name}」建議設定（${matchedSuggestion.defaultLocation} ${matchedSuggestion.recommendedDays}天）",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onColdZoneContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Column {
                    Text("食材分類", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IngredientPresets.categories.forEach { cat ->
                            val selected = category == cat
                            FilterChip(
                                selected = selected,
                                onClick = { category = cat },
                                label = { Text("${IngredientPresets.categoryEmoji(cat)} $cat", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("數量") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    var showUnitDrop by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("單位") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            trailingIcon = {
                                IconButton(onClick = { showUnitDrop = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "選擇單位")
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = showUnitDrop,
                            onDismissRequest = { showUnitDrop = false }
                        ) {
                            IngredientPresets.commonUnits.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        unit = u
                                        showUnitDrop = false
                                    }
                                )
                            }
                        }
                    }
                }

                Column {
                    Text("存放溫層空間", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IngredientPresets.locations.forEach { sp ->
                            val active = location == sp
                            val icon = when (sp) {
                                "冷凍" -> "🧊"
                                "常溫" -> "🧺"
                                else -> "❄️"
                            }
                            ElevatedFilterChip(
                                selected = active,
                                onClick = { location = sp },
                                label = { Text("$icon $sp") },
                                colors = FilterChipDefaults.elevatedFilterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column {
                    Text("賞味期限", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ext.subtleSurface, RoundedCornerShape(14.dp))
                            .clickable {
                                val pickCal = Calendar.getInstance().apply { timeInMillis = expiryTimeMillis }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val newCal = Calendar.getInstance().apply {
                                            set(Calendar.YEAR, y)
                                            set(Calendar.MONTH, m)
                                            set(Calendar.DAY_OF_MONTH, d)
                                            set(Calendar.HOUR_OF_DAY, 23)
                                            set(Calendar.MINUTE, 59)
                                            set(Calendar.SECOND, 59)
                                        }
                                        expiryTimeMillis = newCal.timeInMillis
                                    },
                                    pickCal.get(Calendar.YEAR),
                                    pickCal.get(Calendar.MONTH),
                                    pickCal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = "Calendar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = DateUtils.formatDate(expiryTimeMillis),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        val rem = DateUtils.daysRemaining(expiryTimeMillis)
                        Text(
                            text = if (rem >= 0) "約 $rem 天後到期 📅" else "已過期 ${-rem} 天",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("+3天" to 3, "+7天" to 7, "+14天" to 14, "+30天" to 30).forEach { (lbl, d) ->
                            OutlinedButton(
                                onClick = { expiryTimeMillis = DateUtils.addDaysEndOfDay(d) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(lbl, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("保鮮備註或料理靈感（選填）") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val qty = quantityStr.toDoubleOrNull() ?: 1.0
                                onConfirm(
                                    name.trim(),
                                    category,
                                    qty,
                                    unit.trim().ifBlank { "個" },
                                    expiryTimeMillis,
                                    location,
                                    notes.trim(),
                                    customEmoji
                                )
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("add_item_dialog_confirm"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("儲存入庫", fontWeight = FontWeight.Bold)
                    }
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddShoppingItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String, String) -> Unit
) {
    val ext = FridgeTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var quantityStr by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("個") }
    var category by remember { mutableStateOf("蔬果") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.cardElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
                Text(
                    text = "🛒 新增採買備忘項目",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(IngredientPresets.quickStaples) { preset ->
                        AssistChip(
                            onClick = {
                                name = preset.name
                                unit = preset.defaultUnit
                                category = preset.category
                            },
                            label = { Text("${preset.emoji} ${preset.name}", style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { input ->
                        name = input
                        IngredientPresets.matchByName(input)?.let { matched ->
                            category = matched.category
                            unit = matched.defaultUnit
                        }
                    },
                    label = { Text("採購食材名稱（例：鮮奶、雞蛋）") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_shopping_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("數量") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("單位") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                var showGroupDrop by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("類別分組") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            IconButton(onClick = { showGroupDrop = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "選擇分類")
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = showGroupDrop,
                        onDismissRequest = { showGroupDrop = false }
                    ) {
                        IngredientPresets.categories.forEach { grp ->
                            DropdownMenuItem(
                                text = { Text("${IngredientPresets.categoryEmoji(grp)} $grp") },
                                onClick = {
                                    category = grp
                                    showGroupDrop = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onConfirm(
                                    name.trim(),
                                    quantityStr.toDoubleOrNull() ?: 1.0,
                                    unit.trim().ifBlank { "個" },
                                    category
                                )
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_shopping_confirm"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("加入清單", fontWeight = FontWeight.Bold)
                    }
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    settings: UserSettings,
    onDismiss: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectThresholdDays: (Int) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onTestNotification: () -> Boolean,
    showToast: (String, String) -> Unit
) {
    val ext = FridgeTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var apiKeyDraft by remember(settings.customGeminiApiKey) { mutableStateOf(settings.customGeminiApiKey) }
    var showKeyText by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleNotifications(true)
            showToast("已開啟小冰每日保鮮推播通知！🔔", "✨")
        } else {
            onToggleNotifications(false)
            showToast("未授予通知權限，小冰將在 App 內為您提醒喔！", "👀")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.cardElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("settings_dialog"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
                Text(
                    text = "⚙️ 溫室偏好與 AI 設定",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                // 1. Theme Mode
                Column {
                    Text("🎨 視覺主題風格", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTheme(mode) },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ext.cardBorder)

                // 2. Expiry Notifications & Threshold
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🔔 背景到期推播提醒", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "每日定期巡檢即期食材並發送貼心通知",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !FridgeNotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleNotifications(wantEnable)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "即期預警天數門檻：到期前 ${settings.expiringThresholdDays} 天內標示即期",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 5).forEach { d ->
                            FilterChip(
                                selected = settings.expiringThresholdDays == d,
                                onClick = { onSelectThresholdDays(d) },
                                label = { Text("提前 $d 天", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !FridgeNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = onTestNotification()
                                if (sent) {
                                    showToast("已發送測試推播通知！請查看系統通知列 🔔", "✨")
                                } else {
                                    showToast("系統通知權限未開啟，請至系統設定允許通知", "👀")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("立即發送測試保鮮通知")
                    }
                }

                HorizontalDivider(color = ext.cardBorder)

                // 3. Gemini AI API Key
                Column {
                    Text("🤖 Gemini AI 雲端主廚設定（選填）", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "不填寫亦可完整使用內建 16 道離線智慧食譜！填入個人 Gemini API Key 可解鎖客製化創意食譜生成（僅安全儲存於本機）。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("Gemini API Key") },
                        placeholder = { Text("AIzaSy...") },
                        singleLine = true,
                        visualTransformation = if (showKeyText) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showKeyText = !showKeyText }) {
                                Icon(
                                    imageVector = if (showKeyText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "切換顯示金鑰"
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSaveApiKey(apiKeyDraft)
                            showToast("偏好設定已儲存完畢！✨", "✅")
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("完成儲存", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
