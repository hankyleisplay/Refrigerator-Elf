package com.example.data

data class IngredientPreset(
    val name: String,
    val emoji: String,
    val category: String,
    val defaultUnit: String,
    val defaultLocation: String,
    val recommendedDays: Int,
    val storageTip: String
)

/**
 * Curated database of common Taiwanese household ingredients with recommended storage location,
 * shelf-life days, default unit, and preservation tips.
 */
object IngredientPresets {

    val all: List<IngredientPreset> = listOf(
        // 蔬果
        IngredientPreset("高麗菜", "🥬", "蔬果", "顆", "冷藏", 10, "剝除最外層老葉，挖掉菜心塞入微濕紙巾裝袋冷藏更耐放。"),
        IngredientPreset("青江菜", "🥬", "蔬果", "把", "冷藏", 4, "廚房紙巾包裹根部直立放入冷藏蔬果室，保持脆綠。"),
        IngredientPreset("菠菜", "🥬", "蔬果", "把", "冷藏", 4, "未洗直接以微濕紙巾包住裝袋冷藏，避免葉片軟爛。"),
        IngredientPreset("牛番茄", "🍅", "蔬果", "顆", "冷藏", 7, "蒂頭朝下放進保鮮盒冷藏，避免與葉菜混放以防乙烯催熟。"),
        IngredientPreset("紅蘿蔔", "🥕", "蔬果", "根", "冷藏", 14, "擦乾表面水氣後以紙巾包裹裝入夾鏈袋冷藏。"),
        IngredientPreset("洋蔥", "🧅", "蔬果", "顆", "常溫", 21, "整顆未切放陰涼通風常溫處；切開後請密封冷藏。"),
        IngredientPreset("馬鈴薯", "🥔", "蔬果", "顆", "常溫", 21, "避光陰涼常溫保存，和蘋果放一起可減緩發芽。"),
        IngredientPreset("青蔥", "🌱", "蔬果", "把", "冷藏", 5, "洗淨擦乾切段放入鋪有紙巾的保鮮盒，冷藏冷凍皆宜。"),
        IngredientPreset("蒜頭", "🧄", "蔬果", "袋", "常溫", 30, "乾燥網袋吊掛於通風處，避免受潮發霉。"),
        IngredientPreset("鴻喜菇", "🍄", "蔬果", "包", "冷藏", 7, "不需水洗，保持原包裝冷藏或切蒂頭直接冷凍。"),
        IngredientPreset("玉米筍", "🌽", "蔬果", "盒", "冷藏", 6, "帶殼保存更能鎖住水分與甜度。"),
        IngredientPreset("花椰菜", "🥦", "蔬果", "朵", "冷藏", 5, "汆燙後分裝冷凍可延長保存至一個月。"),
        IngredientPreset("蘋果", "🍎", "蔬果", "顆", "冷藏", 14, "會釋放乙烯，建議單獨密封袋裝再放入冷藏。"),
        IngredientPreset("香蕉", "🍌", "蔬果", "串", "常溫", 4, "放常溫陰涼處即可，直接冰冷藏果皮容易變黑。"),
        IngredientPreset("檸檬", "🍋", "蔬果", "顆", "冷藏", 14, "裝入保鮮袋冷藏可防止表皮乾縮。"),

        // 肉類與生鮮
        IngredientPreset("雞胸肉", "🍗", "肉類與生鮮", "盒", "冷藏", 3, "兩天內不煮建議擦乾血水後分裝冷凍保存。"),
        IngredientPreset("去骨雞腿排", "🍖", "肉類與生鮮", "盒", "冷凍", 30, "平鋪密封冷凍，料理前一晚移至冷藏低溫解凍。"),
        IngredientPreset("豬五花肉片", "🥩", "肉類與生鮮", "盒", "冷藏", 3, "生鮮肉片溫差敏感，建議置於冷藏最內側或冷凍。"),
        IngredientPreset("豬絞肉", "🥩", "肉類與生鮮", "盒", "冷凍", 21, "壓平裝入夾鏈袋並用筷子壓出格線，方便折取用量。"),
        IngredientPreset("牛小排", "🥩", "肉類與生鮮", "盒", "冷凍", 30, "吸乾血水包上保鮮膜與密封袋，減少凍燒影響口感。"),
        IngredientPreset("鮭魚切片", "🐟", "肉類與生鮮", "片", "冷藏", 2, "海鮮極易變質，當日未煮請抹少許米酒擦乾冷凍。"),
        IngredientPreset("白蝦", "🦐", "肉類與生鮮", "盒", "冷凍", 30, "裝盒加水結冰『冰封法』最能維持蝦肉彈牙鮮甜。"),
        IngredientPreset("蛤蜊", "🦪", "肉類與生鮮", "包", "冷藏", 2, "吐沙瀝乾後緊包保鮮袋冷藏，盡快在兩天內下鍋。"),

        // 蛋奶與乳製品
        IngredientPreset("雞蛋", "🥚", "蛋奶與乳製品", "顆", "冷藏", 14, "尖端朝下、鈍端朝上放冷藏內側，避開冰箱門邊溫差。"),
        IngredientPreset("鮮奶", "🥛", "蛋奶與乳製品", "瓶", "冷藏", 10, "開封後請在 7 天內飲用完畢，放冷藏中層比門邊更保鮮。"),
        IngredientPreset("無糖優格", "🥣", "蛋奶與乳製品", "盒", "冷藏", 10, "挖取時使用乾淨湯匙，避免雜菌進入加速酸敗。"),
        IngredientPreset("板豆腐", "🧈", "蛋奶與乳製品", "盒", "冷藏", 4, "拆封後浸泡飲用水並每日換水，可在冷藏多放 2 天。"),
        IngredientPreset("嫩豆腐", "🧈", "蛋奶與乳製品", "盒", "冷藏", 5, "未開封請依盒上效期冷藏；開封後建議當餐料理完畢。"),
        IngredientPreset("起司片", "🧀", "蛋奶與乳製品", "包", "冷藏", 30, "開封後用夾鏈袋封緊，避免吸收冰箱異味與乾裂。"),
        IngredientPreset("無鹽奶油", "🧈", "蛋奶與乳製品", "條", "冷藏", 60, "可預先切成 10g 小塊包烘焙紙冷凍，隨取隨用超方便。"),

        // 飲料與醬料
        IngredientPreset("無糖豆漿", "🥛", "飲料與醬料", "瓶", "冷藏", 7, "高蛋白飲品開封後極易變質，請密封並盡快喝完。"),
        IngredientPreset("柳橙汁", "🧃", "飲料與醬料", "瓶", "冷藏", 7, "避免對嘴直接飲用，倒出飲用可大幅降低細菌滋生。"),
        IngredientPreset("韓式泡菜", "🫙", "飲料與醬料", "罐", "冷藏", 30, "隨時間自然發酵變酸，偏酸的泡菜最適合煮泡菜鍋或炒豬肉！"),
        IngredientPreset("味噌", "🫙", "飲料與醬料", "盒", "冷藏", 90, "表面鋪平蓋回內襯紙冷藏，防止表面氧化變乾。"),

        // 熟食剩菜
        IngredientPreset("隔夜白飯", "🍚", "熟食剩菜", "碗", "冷藏", 2, "粒粒分明的冷藏白飯最適合做蛋炒飯；想放更久可熱飯直接冷凍！"),
        IngredientPreset("滷肉燥", "🍲", "熟食剩菜", "碗", "冷藏", 3, "完全放涼後加蓋冷藏，食用前請徹底滾沸加熱。"),
        IngredientPreset("冷凍水餃", "🥟", "熟食剩菜", "包", "冷凍", 60, "開封後夾緊袋口防止水餃皮凍裂。"),
        IngredientPreset("蛋餅皮", "🥞", "熟食剩菜", "包", "冷凍", 45, "不需解凍直接下鍋煎，早餐 5 分鐘快速上桌。"),

        // 其他
        IngredientPreset("吐司麵包", "🍞", "其他", "袋", "常溫", 4, "吃不完請直接冷凍（勿放冷藏以免澱粉老化變乾硬），回烤一樣鬆軟！"),
        IngredientPreset("烏龍麵", "🍜", "其他", "包", "冷藏", 14, "炒烏龍或煮湯麵百搭良伴，依包裝標示冷藏或冷凍。")
    )

    val categories: List<String> = listOf(
        "蔬果",
        "肉類與生鮮",
        "蛋奶與乳製品",
        "飲料與醬料",
        "熟食剩菜",
        "其他"
    )

    val locations: List<String> = listOf("冷藏", "冷凍", "常溫")

    val commonUnits: List<String> = listOf("個", "顆", "盒", "包", "把", "瓶", "片", "碗", "根", "袋", "克", "台斤")

    val quickStaples: List<IngredientPreset> = listOf(
        "雞蛋", "鮮奶", "高麗菜", "雞胸肉", "豬五花肉片", "牛番茄",
        "板豆腐", "青蔥", "洋蔥", "鴻喜菇", "鮭魚切片", "吐司麵包"
    ).mapNotNull { target -> all.find { it.name == target } }

    fun byCategory(category: String): List<IngredientPreset> {
        if (category == "全部") return all
        return all.filter { it.category == category }
    }

    fun matchByName(input: String): IngredientPreset? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        all.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }?.let { return it }
        return all.firstOrNull { trimmed.contains(it.name) || it.name.contains(trimmed) }
    }

    fun emojiFor(name: String, category: String): String {
        matchByName(name)?.let { return it.emoji }
        return categoryEmoji(category)
    }

    fun categoryEmoji(category: String): String = when (category) {
        "蔬果" -> "🥬"
        "肉類與生鮮" -> "🥩"
        "蛋奶與乳製品" -> "🥛"
        "飲料與醬料" -> "🍹"
        "熟食剩菜" -> "🍲"
        else -> "🍱"
    }
}
