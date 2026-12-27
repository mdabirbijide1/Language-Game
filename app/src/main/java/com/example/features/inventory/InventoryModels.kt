package com.example.features.inventory

import kotlinx.coroutines.flow.Flow

enum class ItemCategory(val label: String, val zhLabel: String) {
    QUEST("Quest Item", "任务物品"),
    FOOD("Food & Tea", "美食茶饮"),
    BOOK("Book & Scroll", "书籍卷轴"),
    VOCAB_CARD("Vocab Card", "生词卡"),
    EQUIPMENT("Equipment", "随身装备"),
    COLLECTIBLE("Collectible", "收藏纪念"),
    CONSUMABLE("Useful Item", "实用物品")
}

data class GameItemDefinition(
    val itemId: String,
    val name: String,
    val zhName: String,
    val pinyin: String,
    val category: ItemCategory,
    val description: String,
    val buyPrice: Int = 0,
    val sellPrice: Int = 0,
    val badgeGlyph: String = "物",
    val linkedVocabIds: List<String> = emptyList(),
    val isConsumable: Boolean = false
)

data class OwnedInventoryItem(
    val playerId: String,
    val itemId: String,
    val quantity: Int,
    val updatedAtMillis: Long
)

data class ShopOffer(
    val shopId: String,
    val itemId: String,
    val price: Int,
    val promptZh: String,
    val promptPinyin: String,
    val promptEn: String
)

data class ShopDefinition(
    val shopId: String,
    val title: String,
    val zhTitle: String,
    val ownerNpcId: String,
    val locationId: String,
    val greetingZh: String,
    val greetingPinyin: String,
    val greetingEn: String,
    val offers: List<ShopOffer>
)

data class ShopTransactionRecord(
    val transactionId: String,
    val playerId: String,
    val itemId: String,
    val quantity: Int,
    val coinsSpent: Int,
    val createdAtMillis: Long
)

sealed interface PurchaseResult {
    data class Success(val remainingCoins: Int, val newQuantity: Int, val item: GameItemDefinition) : PurchaseResult
    data class InsufficientFunds(val needed: Int, val current: Int) : PurchaseResult
    data class InvalidItem(val itemId: String) : PurchaseResult
}

object ItemCatalog {
    val all: List<GameItemDefinition> = listOf(
        GameItemDefinition(
            itemId = "item_jasmine_tea",
            name = "Jasmine Tea",
            zhName = "茉莉花茶",
            pinyin = "mòlìhuā chá",
            category = ItemCategory.FOOD,
            description = "Fragrant riverside tea brewed by Master Chen. Restores warmth and unlocks tea-house small talk.",
            buyPrice = 12,
            sellPrice = 6,
            badgeGlyph = "茶",
            linkedVocabIds = listOf("cha", "he"),
            isConsumable = true
        ),
        GameItemDefinition(
            itemId = "item_steamed_bun",
            name = "Steamed Bun",
            zhName = "包子",
            pinyin = "bāozi",
            category = ItemCategory.FOOD,
            description = "Soft morning pork-and-scallion bun from Wei Ming's kitchen.",
            buyPrice = 8,
            sellPrice = 4,
            badgeGlyph = "包",
            linkedVocabIds = listOf("baozi", "chi"),
            isConsumable = true
        ),
        GameItemDefinition(
            itemId = "item_rice_bowl",
            name = "Steamed Rice Bowl",
            zhName = "米饭",
            pinyin = "mǐfàn",
            category = ItemCategory.FOOD,
            description = "Fluffy village rice served piping hot.",
            buyPrice = 10,
            sellPrice = 5,
            badgeGlyph = "饭",
            linkedVocabIds = listOf("mifan", "chi"),
            isConsumable = true
        ),
        GameItemDefinition(
            itemId = "item_noodles",
            name = "Clear Broth Noodles",
            zhName = "面条",
            pinyin = "miàntiáo",
            category = ItemCategory.FOOD,
            description = "Hand-pulled noodles in ginger broth. Wei Ming's house specialty.",
            buyPrice = 15,
            sellPrice = 7,
            badgeGlyph = "面",
            linkedVocabIds = listOf("miantiao", "haochi"),
            isConsumable = true
        ),
        GameItemDefinition(
            itemId = "item_apple",
            name = "Orchard Apple",
            zhName = "苹果",
            pinyin = "píngguǒ",
            category = ItemCategory.FOOD,
            description = "Crisp mountain apple sold at the Qinghe Market.",
            buyPrice = 6,
            sellPrice = 3,
            badgeGlyph = "果",
            linkedVocabIds = listOf("pingguo"),
            isConsumable = true
        ),
        GameItemDefinition(
            itemId = "item_bamboo_brush",
            name = "Bamboo Calligraphy Brush",
            zhName = "毛笔",
            pinyin = "máobǐ",
            category = ItemCategory.EQUIPMENT,
            description = "Balanced starter brush prized by Qinghe calligraphy learners.",
            buyPrice = 24,
            sellPrice = 12,
            badgeGlyph = "笔",
            linkedVocabIds = listOf("xie", "shu")
        ),
        GameItemDefinition(
            itemId = "item_paper_lantern",
            name = "Red Paper Lantern",
            zhName = "红灯笼",
            pinyin = "hóng dēnglong",
            category = ItemCategory.COLLECTIBLE,
            description = "A festive lantern painted with the character 福 (good fortune).",
            buyPrice = 18,
            sellPrice = 9,
            badgeGlyph = "灯",
            linkedVocabIds = listOf("hong", "qian")
        ),
        GameItemDefinition(
            itemId = "item_travel_phrasebook",
            name = "Qinghe Phrasebook",
            zhName = "旅行词典",
            pinyin = "lǚxíng cídiǎn",
            category = ItemCategory.BOOK,
            description = "Lin Xia's annotated guide to polite greetings, numbers, and directions.",
            buyPrice = 20,
            sellPrice = 10,
            badgeGlyph = "书",
            linkedVocabIds = listOf("shu", "du")
        ),
        GameItemDefinition(
            itemId = "item_ink_stone",
            name = "River Inkstone",
            zhName = "砚台",
            pinyin = "yàntái",
            category = ItemCategory.EQUIPMENT,
            description = "Smooth dark slate stone dredged from Qinghe Creek.",
            buyPrice = 32,
            sellPrice = 16,
            badgeGlyph = "砚",
            linkedVocabIds = listOf("shui", "xue")
        ),
        GameItemDefinition(
            itemId = "item_lantern_scroll_fragment",
            name = "Lantern Scroll Fragment",
            zhName = "灯笼残卷",
            pinyin = "dēnglong cánjuàn",
            category = ItemCategory.QUEST,
            description = "A faded silk strip bearing four half-erased characters: 水静心明.",
            buyPrice = 0,
            sellPrice = 0,
            badgeGlyph = "卷",
            linkedVocabIds = listOf("shui", "xin")
        ),
        GameItemDefinition(
            itemId = "item_jade_pass",
            name = "Lantern Market Token",
            zhName = "集市通行牌",
            pinyin = "jíshì tōngxíngpái",
            category = ItemCategory.QUEST,
            description = "Stamped wooden pass granting future access to the Lantern Market road.",
            buyPrice = 0,
            sellPrice = 0,
            badgeGlyph = "牌",
            linkedVocabIds = listOf("qu", "lu")
        ),
        GameItemDefinition(
            itemId = "item_card_greetings",
            name = "Greeting Vocab Card Set",
            zhName = "问候生词卡",
            pinyin = "wènhòu shēngcíkǎ",
            category = ItemCategory.VOCAB_CARD,
            description = "Illustrated study cards covering essential everyday greetings.",
            buyPrice = 0,
            sellPrice = 0,
            badgeGlyph = "卡",
            linkedVocabIds = listOf("ni_hao", "xiexie", "bu_keqi", "zaijian")
        ),
        GameItemDefinition(
            itemId = "item_tea_leaf_tin",
            name = "Cloud Peak Tea Tin",
            zhName = "云峰茶叶",
            pinyin = "yúnfēng cháyè",
            category = ItemCategory.COLLECTIBLE,
            description = "A small tin of prized spring leaves gifted by Master Chen.",
            buyPrice = 0,
            sellPrice = 0,
            badgeGlyph = "叶",
            linkedVocabIds = listOf("cha", "shan")
        )
    )

    fun byId(itemId: String): GameItemDefinition? = all.find { it.itemId == itemId }
}

object ShopCatalog {
    val shops: List<ShopDefinition> = listOf(
        ShopDefinition(
            shopId = "shop_market",
            title = "Chen's Tea & Market Stall",
            zhTitle = "陈师傅茶铺",
            ownerNpcId = "master_chen",
            locationId = "qinghe_market",
            greetingZh = "欢迎光临！您想买什么？",
            greetingPinyin = "Huānyíng guānglín! Nín xiǎng mǎi shénme?",
            greetingEn = "Welcome! What would you like to buy?",
            offers = listOf(
                ShopOffer("shop_market", "item_jasmine_tea", 12, "一杯茉莉花茶多少钱？", "Yì bēi mòlìhuā chá duōshao qián?", "How much is a cup of jasmine tea?"),
                ShopOffer("shop_market", "item_apple", 6, "我要买苹果。", "Wǒ yào mǎi píngguǒ.", "I want to buy apples."),
                ShopOffer("shop_market", "item_paper_lantern", 18, "这个红灯笼多少钱？", "Zhège hóng dēnglong duōshao qián?", "How much is this red lantern?"),
                ShopOffer("shop_market", "item_travel_phrasebook", 20, "我想买这本书。", "Wǒ xiǎng mǎi zhè běn shū.", "I want to buy this book."),
                ShopOffer("shop_market", "item_bamboo_brush", 24, "我要一支毛笔。", "Wǒ yào yì zhī máobǐ.", "I want one calligraphy brush."),
                ShopOffer("shop_market", "item_ink_stone", 32, "这个砚台太好了！", "Zhège yàntái tài hǎo le!", "This inkstone is wonderful!")
            )
        ),
        ShopDefinition(
            shopId = "shop_restaurant",
            title = "Qinghe Noodle House",
            zhTitle = "清河面馆",
            ownerNpcId = "wei_ming",
            locationId = "qinghe_restaurant",
            greetingZh = "你好！你今天想吃什么？",
            greetingPinyin = "Nǐ hǎo! Nǐ jīntiān xiǎng chī shénme?",
            greetingEn = "Hello! What would you like to eat today?",
            offers = listOf(
                ShopOffer("shop_restaurant", "item_steamed_bun", 8, "我要两个包子。", "Wǒ yào liǎng gè bāozi.", "I want two steamed buns."),
                ShopOffer("shop_restaurant", "item_rice_bowl", 10, "我想吃米饭。", "Wǒ xiǎng chī mǐfàn.", "I want to eat steamed rice."),
                ShopOffer("shop_restaurant", "item_noodles", 15, "我要一碗面条。", "Wǒ yào yì wǎn miàntiáo.", "I want one bowl of noodles."),
                ShopOffer("shop_restaurant", "item_jasmine_tea", 12, "请给我一杯茶。", "Qǐng gěi wǒ yì bēi chá.", "Please give me a cup of tea.")
            )
        )
    )

    fun byId(shopId: String): ShopDefinition? = shops.find { it.shopId == shopId }
    fun byLocation(locationId: String): ShopDefinition? = shops.find { it.locationId == locationId }
}

interface EconomyRepository {
    fun observeInventory(playerId: String): Flow<List<OwnedInventoryItem>>
    fun observeTransactions(playerId: String): Flow<List<ShopTransactionRecord>>
    fun observeAchievementIds(playerId: String): Flow<Set<String>>
    suspend fun purchaseItem(playerId: String, itemId: String, quantity: Int = 1): PurchaseResult
    suspend fun consumeItem(playerId: String, itemId: String): Boolean
    suspend fun grantItem(playerId: String, itemId: String, quantity: Int = 1)
    suspend fun unlockAchievement(playerId: String, achievementId: String): Boolean
    suspend fun seedStarterInventory(playerId: String)
}
