# 🧊 冰箱守護精靈 ‧ 小冰 (Refrigerator-Elf 2.0)

> 歡迎來到 **冰箱守護精靈 ‧ 小冰** 的日系溫潤療癒溫室！這是一款以 **Jetpack Compose (Material 3)**、**Room 本地資料庫**、**DataStore** 與 **WorkManager** 打造的現代化 Android 冰箱食材管理與智慧食譜助理。
> 支援完整的 **淺色晨霧 / 深色靜夜** 雙主題模式、精準日曆天鮮度追蹤、離線＋Gemini AI 雙模料理推薦、惜食數據儀表板與背景到期推播提醒！🌿🐾

---

## ✨ 2.0 大翻新核心亮點

### 1. 🥬 智慧庫存管理（冰箱食材）
- **鮮度健康度圓環與互動快篩**：首頁總覽卡片即時顯示冰箱健康度百分比與總量 / 新鮮 / 即期 / 已過期四項指標，點擊指標即可一鍵篩選清單，並提供「一鍵清理過期」功能。
- **三溫層空間分段切換**：即時切換「全部 / ❄️ 冷藏 / 🧊 冷凍 / 🧺 常溫」並顯示各空間件數。
- **常見食材智慧範本庫（40 種台灣家常食材）**：新增食材時點選範本或輸入名稱，自動帶入建議分類、單位、存放溫層、最佳保存天數與保鮮小秘訣；首次開啟也支援「一鍵載入範例冰箱」立即體驗。
- **精準日曆天鮮度計算**：採用時區對齊的日曆天演算法（[`DateUtils`](file:///home/antigravity/hankyleisplay/Refrigerator-Elf/app/src/main/java/com/example/data/DateUtils.kt)），搭配前景恢復自動刷新，徹底消除過期未滿 24 小時誤判問題。

### 2. 🍳 離線＋AI 雙模靈感料理室（靈感食譜）
- **離線智慧食譜配對（免連網即用）**：內建 16 道台灣與日式家常食譜（如黃金番茄滑蛋、蒜香清炒高麗菜、韓式泡菜炒五花肉、鮭魚豆腐味噌湯、黃金蛋炒飯等），自動過濾過期食材並依「即期搶救權重」與「食材匹配率」智慧排序。
- **Gemini AI 雲端主廚（選填解鎖）**：在右上角「設定」填入個人 Gemini API Key（僅儲存於本機 DataStore），即可輸入心情偏好即時召喚 `gemini-2.5-flash` 客製 3 道專屬清冰箱創意料理。
- **一鍵開煮＆缺料同步**：點選「補齊缺料」一鍵把缺少的食材加入備忘清單；點選「一鍵開煮扣庫存」自動扣減對應冰箱份量、記錄惜食成就並增加小冰親密度！

### 3. 💖 小冰管家與惜食儀表板（溫馨叮嚀）
- **互動式精靈溫室**：全新繪製 6 種動態表情的「小冰」插畫（開心、主廚帽、愛心、擔心、難過、打盹），輕觸摸頭可互動累積親密度與升級稱號（Lv.1 ～ Lv.5）。
- **惜食生活數據追蹤**：記錄每次「完食惜食」與「過期清理」，以視覺化圓環呈現個人惜食率與食材種類堆疊長條圖。
- **惜食榮譽徽章館**：內建 6 枚可解鎖成就徽章（溫室開張、五彩均衡家、完食小英雄、零浪費模範、小冰摯友、潔癖保鮮王）與可點擊切換的保鮮小學堂。

### 4. 🛒 智慧採買與自動歸庫（備忘清單）
- **常買食材一鍵快加**：內建 12 項常備食材快捷按鈕，並會自動合併重複項目數量。
- **智慧歸庫入冰箱**：勾選買齊後按下「智慧放進冰箱」，小冰會依據食材預設特性自動分配正確溫層（如雞腿排入冷凍、洋蔥入常溫、高麗菜入冷藏）與建議保存天數。

### 5. 🔔 背景到期巡檢與個人化設定
- **WorkManager 背景定期巡檢**：每日背景自動檢查冰箱即期與過期項目並發送系統推播通知，支援自訂預警天數門檻（提前 2 / 3 / 5 天）與一鍵發送測試通知。
- **完整深色模式支援**：可透過頂部快速按鈕或設定頁切換「跟隨系統 / 淺色晨霧 / 深色靜夜」。

---

## 🛠️ 技術架構與目錄結構

```text
app/src/main/java/com/example/
├── MainActivity.kt                        # 主入口、主題套用與 onResume 鮮度刷新
├── data/
│   ├── AppDatabase.kt                     # Room 資料庫 v2 (FridgeItem, ShoppingItem, ConsumptionRecord)
│   ├── FridgeDao.kt                       # DAO 查詢介面
│   ├── FridgeRepository.kt                # 資料存取與惜食紀錄層
│   ├── DateUtils.kt                       # 日曆天保存期限計算與格式化工具
│   ├── IngredientPresets.kt               # 40 種常見台灣食材智慧範本庫
│   └── UserPreferencesRepository.kt       # Jetpack DataStore 偏好設定與親密度儲存
├── recipe/
│   ├── RecipeModels.kt                    # 食譜與匹配結果模型
│   ├── LocalRecipeCatalog.kt              # 16 道離線家常食譜庫
│   ├── RecipeMatcher.kt                   # 即期優先智慧食譜匹配演算法
│   └── GeminiRecipeService.kt             # Gemini 2.5 Flash REST API 與 Moshi 解析器
├── notification/
│   ├── FridgeNotificationHelper.kt        # 通知頻道建立與保鮮提醒通知組裝
│   └── ExpiryCheckWorker.kt               # WorkManager 背景定期巡檢排程
└── ui/
    ├── FridgeViewModel.kt                 # 響應式 StateFlow 狀態管理中心
    ├── FridgeMainScreen.kt                # 四大分頁導覽外殼與全域 Toast
    ├── theme/                             # 日系奶油白 / 深色靜夜 Color, Type, Theme 系統
    ├── components/                        # CuteMascot 插畫與共用統計/圖表元件
    ├── tabs/                              # FridgeTab, ChefRecipeTab, SpiritInsightsTab, ShoppingTab
    └── dialogs/                           # FridgeItemAddEditDialog, QuickAddShoppingItemDialog, SettingsDialog
```

---

## 🧪 建置、測試與 CI

本專案已附帶標準 **Gradle Wrapper (Gradle 9.3.1)** 與 GitHub Actions CI（[android-ci.yml](file:///home/antigravity/hankyleisplay/Refrigerator-Elf/.github/workflows/android-ci.yml)）：

```bash
# 建置 Debug APK 並執行所有單元測試與 Robolectric UI 測試
./gradlew :app:assembleDebug :app:testDebugUnitTest

# 驗證 Roborazzi 視覺截圖回歸測試
./gradlew :app:verifyRoborazziDebug
```

> 若要啟用雲端 AI 創意食譜功能，可直接在 App 右上角「設定」中填入個人 Gemini API Key，或於本機建立 `.env`（參考 `.env.example`）填入 `GEMINI_API_KEY`。
