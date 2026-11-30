package com.example.recipe

object LocalRecipeCatalog {

    val all: List<RecipeTemplate> = listOf(
        RecipeTemplate(
            id = "tomato_scrambled_eggs",
            title = "黃金番茄滑蛋",
            emoji = "🍅",
            subtitle = "酸甜開胃的台灣國民家常菜，白飯殺手第一名",
            cuisineTag = "快手家常",
            cookTimeMinutes = 12,
            difficulty = "簡單",
            caloriesKcal = 280,
            ingredients = listOf(
                RecipeIngredientSpec("牛番茄", listOf("番茄", "蕃茄", "小番茄"), 2.0, "顆", "蔬果"),
                RecipeIngredientSpec("雞蛋", listOf("蛋", "土雞蛋"), 3.0, "顆", "蛋奶與乳製品"),
                RecipeIngredientSpec("青蔥", listOf("蔥", "蔥花"), 1.0, "把", "蔬果")
            ),
            steps = listOf(
                "牛番茄洗淨切滾刀塊；雞蛋打散加少許鹽與一匙牛奶（或水）讓口感更滑嫩；青蔥切蔥花。",
                "熱鍋下油，倒入蛋液推炒至七分熟嫩蛋狀，先盛起備用。",
                "原鍋爆香蔥白，放入番茄塊中小火翻炒至軟化出紅汁（可加少許糖中和酸度）。",
                "倒回嫩蛋快速拌勻吸附茄汁，撒上翠綠蔥花即可熄火上桌！"
            ),
            chefTip = "番茄先炒出茄紅素油脂再拌入半熟滑蛋，蛋香濃郁又不會老硬喔！"
        ),
        RecipeTemplate(
            id = "garlic_cabbage",
            title = "蒜香清炒高麗菜",
            emoji = "🥬",
            subtitle = "爽脆清甜的百搭時蔬，鎖住滿滿水潤鍋氣",
            cuisineTag = "快手家常",
            cookTimeMinutes = 10,
            difficulty = "簡單",
            caloriesKcal = 145,
            ingredients = listOf(
                RecipeIngredientSpec("高麗菜", listOf("包心菜", "甘藍"), 0.5, "顆", "蔬果"),
                RecipeIngredientSpec("蒜頭", listOf("蒜", "蒜末"), 3.0, "顆", "蔬果"),
                RecipeIngredientSpec("紅蘿蔔", listOf("胡蘿蔔"), 0.5, "根", "蔬果")
            ),
            steps = listOf(
                "高麗菜手撕成適口大小（手撕比刀切更容易吸附湯汁），紅蘿蔔切薄片，蒜頭拍碎。",
                "熱鍋冷油放入蒜碎與紅蘿蔔片中小火煸香。",
                "轉大火放入高麗菜快速翻炒，沿鍋邊灒入兩大匙熱水加蓋燜 40 秒。",
                "開蓋加鹽調味，翻炒均勻保持清脆口感即可盛盤。"
            ),
            chefTip = "沿鍋邊淋少許水蒸氣快燜，能讓高麗菜維持翠綠又脆甜！"
        ),
        RecipeTemplate(
            id = "kimchi_pork_belly",
            title = "韓式泡菜炒五花肉",
            emoji = "🥩",
            subtitle = "微辣甘醇超下飯，偏酸即期泡菜的最佳歸宿",
            cuisineTag = "深夜食堂",
            cookTimeMinutes = 15,
            difficulty = "簡單",
            caloriesKcal = 460,
            ingredients = listOf(
                RecipeIngredientSpec("豬五花肉片", listOf("五花肉", "豬肉", "梅花豬"), 1.0, "盒", "肉類與生鮮"),
                RecipeIngredientSpec("韓式泡菜", listOf("泡菜"), 1.0, "罐", "飲料與醬料"),
                RecipeIngredientSpec("洋蔥", listOf("紫洋蔥"), 0.5, "顆", "蔬果"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 1.0, "把", "蔬果")
            ),
            steps = listOf(
                "豬五花肉片切適口寬度，洋蔥切絲，青蔥切斜段。",
                "不放油直接將五花肉片下鍋，中小火逼出油脂並煎至微焦金黃。",
                "放入洋蔥絲炒軟出甜味，接著加入韓式泡菜與少許泡菜汁大火翻炒。",
                "起鍋前拌入蔥段與少許白芝麻即可享用！"
            ),
            chefTip = "發酵較久的微酸泡菜拿來熱炒最夠味，加半匙糖就能讓風味瞬間圓潤！"
        ),
        RecipeTemplate(
            id = "miso_salmon_tofu_soup",
            title = "日式鮭魚豆腐味噌湯",
            emoji = "🍲",
            subtitle = "溫潤甘甜的暖胃湯品，一碗補足優質蛋白質",
            cuisineTag = "暖胃湯品",
            cookTimeMinutes = 15,
            difficulty = "簡單",
            caloriesKcal = 240,
            ingredients = listOf(
                RecipeIngredientSpec("鮭魚切片", listOf("鮭魚", "魚片", "鮮魚"), 1.0, "片", "肉類與生鮮"),
                RecipeIngredientSpec("嫩豆腐", listOf("豆腐", "板豆腐"), 1.0, "盒", "蛋奶與乳製品"),
                RecipeIngredientSpec("味噌", listOf("日式味噌"), 2.0, "匙", "飲料與醬料"),
                RecipeIngredientSpec("洋蔥", listOf("青蔥", "蔥"), 0.5, "顆", "蔬果")
            ),
            steps = listOf(
                "鮭魚切小塊並以紙巾吸乾水分；豆腐切小方塊；洋蔥切細絲。",
                "湯鍋加少許油炒香洋蔥絲，注入 600ml 清水煮滾約 3 分鐘釋放甜味。",
                "放入鮭魚塊與豆腐丁，轉小火煮至鮭魚變色熟透並撈除浮沫。",
                "關火後用濾網將味噌融化入湯中（避免久煮破壞味噌香氣），撒上蔥花即完成。"
            ),
            chefTip = "味噌一定要在關火或微滾時最後融化，豆香才不會流失喔！"
        ),
        RecipeTemplate(
            id = "garlic_herb_chicken_bowl",
            title = "香煎雞胸時蔬溫沙拉",
            emoji = "🍗",
            subtitle = "高蛋白低負擔彩虹餐盤，清爽完食冰箱蔬菜",
            cuisineTag = "減脂輕食",
            cookTimeMinutes = 18,
            difficulty = "簡單",
            caloriesKcal = 310,
            ingredients = listOf(
                RecipeIngredientSpec("雞胸肉", listOf("雞胸", "雞柳"), 1.0, "盒", "肉類與生鮮"),
                RecipeIngredientSpec("花椰菜", listOf("青花菜"), 0.5, "朵", "蔬果"),
                RecipeIngredientSpec("玉米筍", listOf("小玉米"), 1.0, "盒", "蔬果"),
                RecipeIngredientSpec("牛番茄", listOf("番茄", "小番茄"), 1.0, "顆", "蔬果")
            ),
            steps = listOf(
                "雞胸肉逆紋斜切厚片，以少許鹽、黑胡椒與橄欖油抓醃 5 分鐘。",
                "花椰菜切小朵、玉米筍斜切，滾水加鹽汆燙 90 秒撈起瀝乾。",
                "平底鍋中小火將雞胸肉兩面各煎 2.5 分鐘，關火加蓋利用餘溫燜熟鎖住肉汁。",
                "擺入汆燙時蔬與切塊番茄，淋上少許檸檬汁或和風醬即可開動！"
            ),
            chefTip = "雞胸肉關火燜熟不柴不乾，搭配清冰箱零星蔬菜最對味！"
        ),
        RecipeTemplate(
            id = "golden_egg_fried_rice",
            title = "黃金蔥花蛋炒飯",
            emoji = "🍛",
            subtitle = "拯救隔夜白飯的經典魔法，粒粒分明香氣四溢",
            cuisineTag = "快手家常",
            cookTimeMinutes = 12,
            difficulty = "簡單",
            caloriesKcal = 420,
            ingredients = listOf(
                RecipeIngredientSpec("隔夜白飯", listOf("白飯", "剩飯", "米飯"), 2.0, "碗", "熟食剩菜"),
                RecipeIngredientSpec("雞蛋", listOf("蛋"), 2.0, "顆", "蛋奶與乳製品"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 1.0, "把", "蔬果"),
                RecipeIngredientSpec("洋蔥", listOf("紅蘿蔔"), 0.5, "顆", "蔬果")
            ),
            steps = listOf(
                "冷藏隔夜白飯先用手輕輕撥鬆；蛋黃與蛋白可拌入白飯抓勻做成『金包銀』。",
                "熱鍋下油炒香洋蔥丁與蔥白。",
                "倒入裹好蛋液的白飯，中大火不斷翻炒按壓至米粒乾爽彈跳。",
                "沿鍋邊淋少許醬油嗆出焦香，撒上白胡椒與大把蔥綠翻勻即可起鍋！"
            ),
            chefTip = "冷藏過的白飯水分較少，最適合炒出粒粒分明的餐廳級蛋炒飯！"
        ),
        RecipeTemplate(
            id = "nikujaga_potato_stew",
            title = "和風馬鈴薯燉肉",
            emoji = "🥘",
            subtitle = "日式家庭療癒系燉菜，根莖蔬菜甜味完全釋放",
            cuisineTag = "快手家常",
            cookTimeMinutes = 25,
            difficulty = "適中",
            caloriesKcal = 440,
            ingredients = listOf(
                RecipeIngredientSpec("豬五花肉片", listOf("豬肉", "牛小排", "牛肉"), 1.0, "盒", "肉類與生鮮"),
                RecipeIngredientSpec("馬鈴薯", listOf("洋芋"), 2.0, "顆", "蔬果"),
                RecipeIngredientSpec("紅蘿蔔", listOf("胡蘿蔔"), 1.0, "根", "蔬果"),
                RecipeIngredientSpec("洋蔥", listOf("紫洋蔥"), 1.0, "顆", "蔬果")
            ),
            steps = listOf(
                "馬鈴薯與紅蘿蔔削皮切滾刀塊（邊角稍微削圓防煮散），洋蔥切粗絲。",
                "鍋中少油炒軟洋蔥與肉片，加入馬鈴薯與紅蘿蔔塊翻炒均勻。",
                "加入蓋過食材 8 分滿的水，以及醬油、味醂、米酒各 2 大匙。",
                "小火加蓋燉煮 15 分鐘至馬鈴薯鬆軟入味，靜置 5 分鐘更入味！"
            ),
            chefTip = "吃不完放冷藏隔天加熱更入味，配白飯或烏龍麵都超級幸福！"
        ),
        RecipeTemplate(
            id = "butter_garlic_mushrooms",
            title = "奶油蒜香炒鴻喜菇",
            emoji = "🍄",
            subtitle = "5 分鐘神速上桌的萬用配菜，奶香濃郁超涮嘴",
            cuisineTag = "快手家常",
            cookTimeMinutes = 8,
            difficulty = "簡單",
            caloriesKcal = 165,
            ingredients = listOf(
                RecipeIngredientSpec("鴻喜菇", listOf("雪白菇", "香菇", "杏鮑菇", "金針菇", "菇"), 1.0, "包", "蔬果"),
                RecipeIngredientSpec("無鹽奶油", listOf("奶油"), 1.0, "塊", "蛋奶與乳製品"),
                RecipeIngredientSpec("蒜頭", listOf("蒜"), 2.0, "顆", "蔬果"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 0.5, "把", "蔬果")
            ),
            steps = listOf(
                "鴻喜菇切除底部木屑，手撥成小束（不需水洗以免吸飽水分炒不香）。",
                "乾鍋直接放入鴻喜菇中火乾煸至出水並散發濃郁菇香。",
                "投入奶油與蒜末翻炒融化，淋少許醬油與黑胡椒提味，撒蔥花完成！"
            ),
            chefTip = "菇類先『乾鍋煸出香氣』再放奶油，香氣層次會提升兩倍以上！"
        ),
        RecipeTemplate(
            id = "lemon_butter_salmon",
            title = "檸檬奶油香煎鮭魚",
            emoji = "🐟",
            subtitle = "外酥內嫩西餐廳級美味，清香檸檬解膩提鮮",
            cuisineTag = "減脂輕食",
            cookTimeMinutes = 14,
            difficulty = "簡單",
            caloriesKcal = 350,
            ingredients = listOf(
                RecipeIngredientSpec("鮭魚切片", listOf("鮭魚"), 1.0, "片", "肉類與生鮮"),
                RecipeIngredientSpec("檸檬", listOf("黃檸檬", "綠檸檬"), 0.5, "顆", "蔬果"),
                RecipeIngredientSpec("無鹽奶油", listOf("奶油"), 1.0, "塊", "蛋奶與乳製品"),
                RecipeIngredientSpec("花椰菜", listOf("玉米筍", "菠菜"), 0.5, "朵", "蔬果")
            ),
            steps = listOf(
                "鮭魚切片徹底擦乾表面水分，雙面撒鹽與黑胡椒靜置 3 分鐘。",
                "平底鍋中火將鮭魚煎至兩面金黃酥脆（約各 3 分鐘）。",
                "起鍋前放入一小塊奶油與現擠檸檬汁，用湯匙將檸檬奶油醬汁淋在魚排上即成。"
            ),
            chefTip = "生鮮魚片保存期短，買回來兩天內香煎最能品嚐鮮甜油脂！"
        ),
        RecipeTemplate(
            id = "clam_mushroom_soup",
            title = "薑絲蛤蜊鮮菇清湯",
            emoji = "🦪",
            subtitle = "零廚藝不敗鮮甜清湯，一滴味精都不必加",
            cuisineTag = "暖胃湯品",
            cookTimeMinutes = 12,
            difficulty = "簡單",
            caloriesKcal = 120,
            ingredients = listOf(
                RecipeIngredientSpec("蛤蜊", listOf("文蛤"), 1.0, "包", "肉類與生鮮"),
                RecipeIngredientSpec("鴻喜菇", listOf("金針菇", "雪白菇", "菇"), 1.0, "包", "蔬果"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 0.5, "把", "蔬果")
            ),
            steps = listOf(
                "蛤蜊確認吐沙洗淨；鴻喜菇切蒂頭撥散；青蔥切珠。",
                "湯鍋水滾後先放入鮮菇與少許薑絲煮 2 分鐘。",
                "轉大火放入蛤蜊並淋一匙米酒，蛤蜊一開殼立刻關火撒蔥花，鮮嫩不縮水！"
            ),
            chefTip = "蛤蜊全開就馬上熄火，蛤蜊肉才會飽滿多汁！"
        ),
        RecipeTemplate(
            id = "yaki_udon",
            title = "日式什錦炒烏龍麵",
            emoji = "🍜",
            subtitle = "清冰箱最強一鍋到底料理，Q 彈麵條吸附滿滿蔬菜甜味",
            cuisineTag = "深夜食堂",
            cookTimeMinutes = 15,
            difficulty = "簡單",
            caloriesKcal = 450,
            ingredients = listOf(
                RecipeIngredientSpec("烏龍麵", listOf("讚岐烏龍麵", "麵條"), 1.0, "包", "其他"),
                RecipeIngredientSpec("高麗菜", listOf("青江菜"), 0.25, "顆", "蔬果"),
                RecipeIngredientSpec("豬五花肉片", listOf("豬肉", "雞胸肉", "白蝦"), 0.5, "盒", "肉類與生鮮"),
                RecipeIngredientSpec("紅蘿蔔", listOf("洋蔥", "鴻喜菇"), 0.5, "根", "蔬果")
            ),
            steps = listOf(
                "高麗菜、紅蘿蔔切絲，肉片切段。",
                "熱鍋炒香肉片與蔬菜絲至半熟。",
                "放入烏龍麵與少許高湯（或水）、日式醬油加蓋燜 2 分鐘讓麵體散開。",
                "開蓋大火收汁拌勻，撒上蔥花或柴魚片即可開動！"
            ),
            chefTip = "冷藏烏龍麵不需先用力攪拌才不會斷裂，加蓋利用蒸氣自然散開最 Q 彈！"
        ),
        RecipeTemplate(
            id = "cheese_egg_pancake",
            title = "爆漿起司蔥花蛋餅",
            emoji = "🥞",
            subtitle = "5 分鐘元氣早餐店招牌，酥脆餅皮包覆濃郁起司",
            cuisineTag = "早餐輕食",
            cookTimeMinutes = 8,
            difficulty = "簡單",
            caloriesKcal = 330,
            ingredients = listOf(
                RecipeIngredientSpec("蛋餅皮", listOf("蔥抓餅"), 1.0, "片", "熟食剩菜"),
                RecipeIngredientSpec("雞蛋", listOf("蛋"), 1.0, "顆", "蛋奶與乳製品"),
                RecipeIngredientSpec("起司片", listOf("乳酪絲", "起司"), 1.0, "片", "蛋奶與乳製品"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 0.5, "把", "蔬果")
            ),
            steps = listOf(
                "雞蛋與蔥花打勻下熱油鍋，立刻蓋上一張冷凍蛋餅皮。",
                "待底部蛋液凝固後翻面，將餅皮煎至微微金黃酥脆。",
                "鋪上起司片趁熱捲起切段，不加醬就超美味！"
            ),
            chefTip = "蛋餅皮不需退冰直接下鍋煎，外皮才會又酥又香！"
        ),
        RecipeTemplate(
            id = "braised_scallion_tofu",
            title = "家常紅燒蔥燒板豆腐",
            emoji = "🧈",
            subtitle = "金黃焦香吸飽甘醇醬汁，平價食材也能做出大菜感",
            cuisineTag = "快手家常",
            cookTimeMinutes = 14,
            difficulty = "簡單",
            caloriesKcal = 250,
            ingredients = listOf(
                RecipeIngredientSpec("板豆腐", listOf("豆腐", "傳統豆腐"), 1.0, "盒", "蛋奶與乳製品"),
                RecipeIngredientSpec("青蔥", listOf("蔥"), 1.0, "把", "蔬果"),
                RecipeIngredientSpec("蒜頭", listOf("蒜"), 2.0, "顆", "蔬果")
            ),
            steps = listOf(
                "板豆腐切厚片並用紙巾壓乾表面水分（下鍋不噴油更易金黃）。",
                "中小火將豆腐雙面煎至恰恰金黃。",
                "放入蒜末與蔥段爆香，淋入醬油、少許糖與半杯水煨煮 3 分鐘收汁即成！"
            ),
            chefTip = "板豆腐比嫩豆腐更容易煎出金黃氣孔，吸附滿滿蔥燒醬汁超迷人！"
        ),
        RecipeTemplate(
            id = "french_toast_apple",
            title = "法式鮮奶吐司佐焦糖蘋果",
            emoji = "🍞",
            subtitle = "拯救即期吐司與鮮奶的早午餐魔法，柔軟綿密像布丁",
            cuisineTag = "早餐輕食",
            cookTimeMinutes = 15,
            difficulty = "簡單",
            caloriesKcal = 380,
            ingredients = listOf(
                RecipeIngredientSpec("吐司麵包", listOf("吐司", "麵包"), 2.0, "片", "其他"),
                RecipeIngredientSpec("雞蛋", listOf("蛋"), 1.0, "顆", "蛋奶與乳製品"),
                RecipeIngredientSpec("鮮奶", listOf("牛奶", "無糖豆漿"), 100.0, "ml", "蛋奶與乳製品"),
                RecipeIngredientSpec("無鹽奶油", listOf("奶油"), 1.0, "塊", "蛋奶與乳製品"),
                RecipeIngredientSpec("蘋果", listOf("香蕉"), 0.5, "顆", "蔬果")
            ),
            steps = listOf(
                "雞蛋與鮮奶打勻成布丁蛋奶液，將吐司雙面浸泡吸飽蛋液。",
                "平底鍋融化奶油，小火將吐司雙面煎至金黃蓬鬆盛盤。",
                "原鍋放入蘋果薄片微煎出果香，鋪在法式吐司上即可享用！"
            ),
            chefTip = "微乾的即期吐司反而更能吸飽鮮奶蛋液，煎出來外酥內軟像舒芙蕾！"
        ),
        RecipeTemplate(
            id = "garlic_bok_choy_shrimp",
            title = "蒜香鮮蝦炒青江菜",
            emoji = "🦐",
            subtitle = "海味鮮甜襯托翠綠時蔬，10 分鐘低脂高纖家常菜",
            cuisineTag = "減脂輕食",
            cookTimeMinutes = 10,
            difficulty = "簡單",
            caloriesKcal = 210,
            ingredients = listOf(
                RecipeIngredientSpec("白蝦", listOf("蝦仁", "鮮蝦", "蝦"), 1.0, "盒", "肉類與生鮮"),
                RecipeIngredientSpec("青江菜", listOf("菠菜", "小白菜"), 1.0, "把", "蔬果"),
                RecipeIngredientSpec("蒜頭", listOf("蒜"), 3.0, "顆", "蔬果")
            ),
            steps = listOf(
                "白蝦退冰去殼開背，青江菜洗淨將菜梗與菜葉分開切段。",
                "熱鍋蒜末爆香，先將白蝦煎至轉紅捲曲盛起。",
                "下青江菜梗翻炒 30 秒，再放菜葉與鮮蝦大火快炒加鹽調味即可起鍋。"
            ),
            chefTip = "菜梗與菜葉分開下鍋，熟度一致又脆嫩不出水！"
        ),
        RecipeTemplate(
            id = "banana_yogurt_parfait",
            title = "香蕉蘋果優格能量杯",
            emoji = "🥣",
            subtitle = "免開火 3 分鐘健康點心，溫柔消耗熟透水果與優格",
            cuisineTag = "早餐輕食",
            cookTimeMinutes = 3,
            difficulty = "簡單",
            caloriesKcal = 220,
            ingredients = listOf(
                RecipeIngredientSpec("無糖優格", listOf("優格"), 1.0, "盒", "蛋奶與乳製品"),
                RecipeIngredientSpec("香蕉", listOf("熟香蕉"), 1.0, "根", "蔬果"),
                RecipeIngredientSpec("蘋果", listOf("水果"), 0.5, "顆", "蔬果")
            ),
            steps = listOf(
                "香蕉切片、蘋果連皮洗淨切小丁。",
                "杯底鋪一層濃郁無糖優格，疊上香蕉與蘋果丁即可清爽開動！"
            ),
            chefTip = "表皮出現斑點的熟香蕉甜度最高，配無糖優格完全不必另外加糖！"
        )
    )
}
