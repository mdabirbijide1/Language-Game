package com.example.features.quests

import com.example.core.events.GameDomainEvent

data class QuestDefinition(
    val questId: String,
    val title: String,
    val titleZh: String,
    val category: String,
    val description: String,
    val targetSteps: Int = 1,
    val xpReward: Int = 40,
    val coinReward: Int = 20,
    val initialStatus: QuestStatus = QuestStatus.AVAILABLE,
    val prerequisiteQuestIds: List<String> = emptyList(),
    val unlockOnCompleteIds: List<String> = emptyList(),
    val rewardItemId: String? = null,
    val rewardItemQty: Int = 1,
    val targetEventType: String, // matches helper matcher below
    val targetParam: String = ""
)

/**
 * 16 complete Chapter 1 quests across Qinghe Village (清河村).
 * Covers Conversation, Shopping, Restaurant, Exploration, Mystery, Relationships,
 * Vocabulary, Listening, Reading, Speaking, and Character Writing.
 */
object QuestCatalog {
    val chapter1Quests: List<QuestDefinition> = listOf(
        QuestDefinition(
            questId = "q_first_greeting",
            title = "First Greeting in Qinghe",
            titleZh = "初次问候",
            category = "Conversation",
            description = "Greet Lin Xia (林夏) in the Village Square using polite Mandarin.",
            targetSteps = 1, xpReward = 50, coinReward = 20,
            initialStatus = QuestStatus.ACTIVE,
            unlockOnCompleteIds = listOf("q_directions_village", "q_meet_chen", "q_meet_wei_ming"),
            rewardItemId = "item_card_greetings",
            targetEventType = "NPC_TALK", targetParam = "lin_xia"
        ),
        QuestDefinition(
            questId = "q_directions_village",
            title = "Learn the Village Paths",
            titleZh = "问路清河",
            category = "Exploration",
            description = "Walk into the Market, Restaurant, or Training Hall to explore Qinghe Village.",
            targetSteps = 2, xpReward = 55, coinReward = 20,
            initialStatus = QuestStatus.LOCKED,
            unlockOnCompleteIds = listOf("q_read_sign"),
            targetEventType = "LOCATION_VISIT"
        ),
        QuestDefinition(
            questId = "q_meet_chen",
            title = "Tea with Master Chen",
            titleZh = "拜师品茶",
            category = "Relationship",
            description = "Speak respectfully with Master Chen (陈师傅) at the Market tea stall.",
            targetSteps = 1, xpReward = 60, coinReward = 25,
            initialStatus = QuestStatus.LOCKED,
            unlockOnCompleteIds = listOf("q_market_purchase"),
            rewardItemId = "item_tea_leaf_tin",
            targetEventType = "NPC_TALK", targetParam = "master_chen"
        ),
        QuestDefinition(
            questId = "q_meet_wei_ming",
            title = "What Would You Like to Eat?",
            titleZh = "面馆问好",
            category = "Restaurant",
            description = "Talk to Wei Ming (伟明) in the Noodle House and respond in Mandarin.",
            targetSteps = 1, xpReward = 55, coinReward = 20,
            initialStatus = QuestStatus.LOCKED,
            unlockOnCompleteIds = listOf("q_order_food"),
            targetEventType = "NPC_TALK", targetParam = "wei_ming"
        ),
        QuestDefinition(
            questId = "q_market_purchase",
            title = "Your First Market Purchase",
            titleZh = "集市买物",
            category = "Shopping",
            description = "Buy any item from Master Chen's Tea & Market Stall.",
            targetSteps = 1, xpReward = 65, coinReward = 15,
            initialStatus = QuestStatus.LOCKED,
            targetEventType = "SHOP_BUY", targetParam = "shop_market"
        ),
        QuestDefinition(
            questId = "q_order_food",
            title = "Order at the Noodle House",
            titleZh = "点餐练习",
            category = "Restaurant",
            description = "Order a meal or cup of tea from Qinghe Noodle House.",
            targetSteps = 1, xpReward = 65, coinReward = 15,
            initialStatus = QuestStatus.LOCKED,
            targetEventType = "SHOP_BUY", targetParam = "shop_restaurant"
        ),
        QuestDefinition(
            questId = "q_vocab_starter",
            title = "First 5 Words",
            titleZh = "初学五词",
            category = "Vocabulary",
            description = "Practice 5 Mandarin vocabulary cards in the Learn tab.",
            targetSteps = 5, xpReward = 60, coinReward = 25,
            initialStatus = QuestStatus.ACTIVE,
            unlockOnCompleteIds = listOf("q_vocab_ten"),
            targetEventType = "VOCAB_PRACTICE"
        ),
        QuestDefinition(
            questId = "q_vocab_ten",
            title = "Growing Wordbook",
            titleZh = "十词积累",
            category = "Vocabulary",
            description = "Complete 10 vocabulary review practices.",
            targetSteps = 10, xpReward = 80, coinReward = 35,
            initialStatus = QuestStatus.LOCKED,
            targetEventType = "VOCAB_PRACTICE"
        ),
        QuestDefinition(
            questId = "q_listening_ear",
            title = "Train Your Ear",
            titleZh = "听音辨词",
            category = "Listening",
            description = "Complete 3 listening comprehension exercises.",
            targetSteps = 3, xpReward = 60, coinReward = 25,
            initialStatus = QuestStatus.ACTIVE,
            targetEventType = "SKILL_ATTEMPT", targetParam = "LISTENING"
        ),
        QuestDefinition(
            questId = "q_speaking_voice",
            title = "First Spoken Phrases",
            titleZh = "开口说中文",
            category = "Speaking",
            description = "Practice speaking 2 Mandarin phrases aloud.",
            targetSteps = 2, xpReward = 60, coinReward = 25,
            initialStatus = QuestStatus.ACTIVE,
            targetEventType = "SKILL_ATTEMPT", targetParam = "SPEAKING"
        ),
        QuestDefinition(
            questId = "q_read_sign",
            title = "Read the Village Passages",
            titleZh = "阅读路牌",
            category = "Reading",
            description = "Complete 2 reading comprehension passages (signs, menus, or letters).",
            targetSteps = 2, xpReward = 70, coinReward = 30,
            initialStatus = QuestStatus.AVAILABLE,
            targetEventType = "READING_PASSAGE"
        ),
        QuestDefinition(
            questId = "q_write_first_hanzi",
            title = "Brush & Ink",
            titleZh = "初试写字",
            category = "Character Writing",
            description = "Practice drawing 2 Chinese characters on the Writing Canvas.",
            targetSteps = 2, xpReward = 70, coinReward = 30,
            initialStatus = QuestStatus.ACTIVE,
            targetEventType = "WRITING_PRACTICE"
        ),
        QuestDefinition(
            questId = "q_grammar_builder",
            title = "Sentence Architect",
            titleZh = "句法入门",
            category = "Reading",
            description = "Complete 2 Mandarin grammar lessons.",
            targetSteps = 2, xpReward = 70, coinReward = 30,
            initialStatus = QuestStatus.AVAILABLE,
            targetEventType = "GRAMMAR_COMPLETE"
        ),
        QuestDefinition(
            questId = "q_bridge_inscription",
            title = "The Bridge Inscription",
            titleZh = "古桥铭文",
            category = "Mystery",
            description = "Discover the weathered inscription '水静心明' near the Village Square.",
            targetSteps = 1, xpReward = 75, coinReward = 30,
            initialStatus = QuestStatus.ACTIVE,
            unlockOnCompleteIds = listOf("q_lantern_note"),
            rewardItemId = "item_lantern_scroll_fragment",
            targetEventType = "CLUE_DISCOVER", targetParam = "clue_bridge_plaque"
        ),
        QuestDefinition(
            questId = "q_lantern_note",
            title = "Hidden Lantern Note",
            titleZh = "灯笼秘笺",
            category = "Mystery",
            description = "Investigate the cracked paper lantern in the Residential Area.",
            targetSteps = 1, xpReward = 80, coinReward = 35,
            initialStatus = QuestStatus.LOCKED,
            unlockOnCompleteIds = listOf("q_lantern_market_token"),
            targetEventType = "CLUE_DISCOVER", targetParam = "clue_lantern_seal"
        ),
        QuestDefinition(
            questId = "q_lantern_market_token",
            title = "Earn the Lantern Market Pass",
            titleZh = "集市通行令",
            category = "Mystery",
            description = "Finish reading the Lantern Scroll clues or promise help to Lin Xia to unlock the Chapter 2 road.",
            targetSteps = 1, xpReward = 120, coinReward = 50,
            initialStatus = QuestStatus.LOCKED,
            rewardItemId = "item_jade_pass",
            targetEventType = "NPC_EVENT", targetParam = "accept_scroll_mystery"
        )
    )

    fun byId(questId: String): QuestDefinition? = chapter1Quests.find { it.questId == questId }
}

/**
 * Pure domain matcher connecting GameDomainEvent instances to QuestDefinition progress.
 */
object QuestEventMatcher {
    fun matches(def: QuestDefinition, event: GameDomainEvent): Boolean {
        return when (def.targetEventType) {
            "NPC_TALK" -> (event is GameDomainEvent.ConversationCompleted && event.npcId == def.targetParam) ||
                (event is GameDomainEvent.DialogueChoiceRecorded && event.npcId == def.targetParam)
            "NPC_EVENT" -> event is GameDomainEvent.DialogueChoiceRecorded && event.questEventId == def.targetParam
            "LOCATION_VISIT" -> event is GameDomainEvent.LocationEntered && event.locationId != "qinghe_square"
            "SHOP_BUY" -> event is GameDomainEvent.ItemPurchased && (def.targetParam.isEmpty() || event.shopId == def.targetParam)
            "VOCAB_PRACTICE" -> event is GameDomainEvent.VocabPracticed
            "SKILL_ATTEMPT" -> when (def.targetParam) {
                "LISTENING" -> event is GameDomainEvent.ListeningPassed || (event is GameDomainEvent.VocabPracticed && event.skill == "LISTENING")
                "SPEAKING" -> event is GameDomainEvent.SpeakingAttempted
                else -> false
            }
            "READING_PASSAGE" -> event is GameDomainEvent.ReadingPassed
            "WRITING_PRACTICE" -> event is GameDomainEvent.CharacterWritten
            "GRAMMAR_COMPLETE" -> event is GameDomainEvent.GrammarCompleted
            "CLUE_DISCOVER" -> event is GameDomainEvent.ClueRead && event.clueId == def.targetParam
            else -> false
        }
    }
}
