package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FridgeItem
import com.example.data.ThemeMode
import com.example.ui.components.CutieToastOverlay
import com.example.ui.components.StatsHeroCard
import com.example.ui.dialogs.FridgeItemAddEditDialog
import com.example.ui.dialogs.QuickAddShoppingItemDialog
import com.example.ui.dialogs.SettingsDialog
import com.example.ui.tabs.ChefRecipeTabContent
import com.example.ui.tabs.FridgeSpiritTabContent
import com.example.ui.tabs.FridgeTabContent
import com.example.ui.tabs.ShoppingTabContent
import com.example.ui.theme.FridgeTheme
import kotlinx.coroutines.delay

data class CutieToast(
    val message: String,
    val icon: String = "🌟"
)

/**
 * Backward-compatible top-level summary banner delegating to [StatsHeroCard].
 */
@Composable
fun StatsBanner(stats: FridgeStats) {
    StatsHeroCard(stats = stats)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeMainScreen(
    viewModel: FridgeViewModel,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    // 0: 冰箱食材, 1: 靈感食譜, 2: 溫馨叮嚀, 3: 備忘清單
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddShoppingDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<FridgeItem?>(null) }
    var activeToast by remember { mutableStateOf<CutieToast?>(null) }

    val statistics by viewModel.statistics.collectAsStateWithLifecycle()
    val shoppingItems by viewModel.shoppingItems.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val pendingShoppingCount = shoppingItems.count { !it.isChecked }
    val ext = FridgeTheme.colors

    LaunchedEffect(activeToast) {
        if (activeToast != null) {
            delay(3200)
            activeToast = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Kitchen,
                                    contentDescription = "App Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "冰箱守護精靈 ‧ 小冰",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = settings.spiritTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        // Quick Theme Toggle Icon
                        IconButton(
                            onClick = {
                                val nextMode = when (settings.themeMode) {
                                    ThemeMode.SYSTEM -> ThemeMode.DARK
                                    ThemeMode.DARK -> ThemeMode.LIGHT
                                    ThemeMode.LIGHT -> ThemeMode.SYSTEM
                                }
                                viewModel.setThemeMode(nextMode)
                                activeToast = CutieToast("已切換為「${nextMode.label}」主題 ✨", "🎨")
                            },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (settings.themeMode == ThemeMode.DARK) {
                                    Icons.Default.LightMode
                                } else {
                                    Icons.Default.DarkMode
                                },
                                contentDescription = "切換主題",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Settings Gear Icon
                        IconButton(
                            onClick = { showSettingsDialog = true },
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "偏好設定",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = ext.cardElevated,
                    tonalElevation = 3.dp
                ) {
                    val navItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (statistics.expiringSoon + statistics.expired > 0) {
                                        Badge { Text("${statistics.expiringSoon + statistics.expired}") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Kitchen, contentDescription = "冰箱食材")
                            }
                        },
                        label = { Text("冰箱食材") },
                        colors = navItemColors
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = "靈感食譜") },
                        label = { Text("靈感食譜") },
                        colors = navItemColors
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "溫馨叮嚀") },
                        label = { Text("溫馨叮嚀") },
                        colors = navItemColors
                    )

                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (pendingShoppingCount > 0) {
                                        Badge { Text("$pendingShoppingCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "備忘清單")
                            }
                        },
                        label = { Text("備忘清單") },
                        colors = navItemColors
                    )
                }
            },
            floatingActionButton = {
                when (selectedTab) {
                    0 -> {
                        FloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("add_item_fab")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "新增食材")
                        }
                    }
                    3 -> {
                        FloatingActionButton(
                            onClick = { showAddShoppingDialog = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("add_shopping_fab")
                        ) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = "新增採購項目")
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "main_tab_transition"
                ) { tabIndex ->
                    when (tabIndex) {
                        0 -> FridgeTabContent(
                            viewModel = viewModel,
                            onEditItem = { editingItem = it },
                            statistics = statistics,
                            onJumpToRecipes = {
                                viewModel.selectedCuisineFilter.value = "即期搶救"
                                selectedTab = 1
                            },
                            showToast = { msg, icon -> activeToast = CutieToast(msg, icon) }
                        )
                        1 -> ChefRecipeTabContent(
                            viewModel = viewModel,
                            onOpenSettings = { showSettingsDialog = true },
                            showToast = { msg, icon -> activeToast = CutieToast(msg, icon) }
                        )
                        2 -> FridgeSpiritTabContent(
                            viewModel = viewModel,
                            onJumpToRecipes = { selectedTab = 1 },
                            showToast = { msg, icon -> activeToast = CutieToast(msg, icon) }
                        )
                        3 -> ShoppingTabContent(
                            viewModel = viewModel,
                            showToast = { msg, icon -> activeToast = CutieToast(msg, icon) }
                        )
                    }
                }
            }
        }

        // Floating Toast Notification
        AnimatedVisibility(
            visible = activeToast != null,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
            ) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp, start = 20.dp, end = 20.dp)
                .zIndex(99f)
        ) {
            activeToast?.let { toast ->
                CutieToastOverlay(
                    message = toast.message,
                    icon = toast.icon,
                    onDismiss = { activeToast = null }
                )
            }
        }
    }

    if (showAddDialog) {
        FridgeItemAddEditDialog(
            item = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, category, quantity, unit, expiry, location, notes, emoji ->
                viewModel.addFridgeItem(name, category, quantity, unit, expiry, location, notes, emoji)
                activeToast = CutieToast("啵！[${name}] 已安心入住${location}囉～🏡", emoji.ifBlank { "✨" })
                showAddDialog = false
            }
        )
    }

    editingItem?.let { current ->
        FridgeItemAddEditDialog(
            item = current,
            onDismiss = { editingItem = null },
            onConfirm = { name, category, quantity, unit, expiry, location, notes, emoji ->
                viewModel.updateFridgeItem(
                    current.copy(
                        name = name,
                        category = category,
                        quantity = quantity,
                        unit = unit,
                        expiryDate = expiry,
                        location = location,
                        notes = notes,
                        customEmoji = emoji
                    )
                )
                activeToast = CutieToast("[${name}] 的資訊已更新完畢！🐾", "✨")
                editingItem = null
            }
        )
    }

    if (showAddShoppingDialog) {
        QuickAddShoppingItemDialog(
            onDismiss = { showAddShoppingDialog = false },
            onConfirm = { name, qty, unit, cat ->
                viewModel.addShoppingItem(name, qty, unit, cat)
                activeToast = CutieToast("已將 [${name}] 記在採買備忘清單囉～🛒", "📝")
                showAddShoppingDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = settings,
            onDismiss = { showSettingsDialog = false },
            onSelectTheme = { viewModel.setThemeMode(it) },
            onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
            onSelectThresholdDays = { viewModel.setExpiringThresholdDays(it) },
            onSaveApiKey = { viewModel.setCustomGeminiApiKey(it) },
            onTestNotification = { viewModel.triggerTestNotification() },
            showToast = { msg, icon -> activeToast = CutieToast(msg, icon) }
        )
    }
}
