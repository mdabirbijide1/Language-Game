package com.example.features.npc

import kotlinx.coroutines.flow.Flow

enum class RelationshipTier(val label: String, val zhLabel: String, val minTrust: Int) {
    STRANGER("Stranger", "陌生人", 0),
    ACQUAINTANCE("Acquaintance", "初识", 15),
    FRIEND("Friend", "朋友", 35),
    CLOSE_FRIEND("Close Friend", "好友", 60),
    TRUSTED_COMPANION("Trusted Companion", "知己", 85)
}

data class NpcMemoryState(
    val npcId: String,
    val playerId: String,
    val trustScore: Int = 0, // Grows only from meaningful choices/quests, never spam clicks
    val rememberedTagsCsv: String = "",
    val completedMomentIdsCsv: String = "",
    val lastMeaningfulInteractionMillis: Long = 0L
) {
    val rememberedTags: Set<String>
        get() = rememberedTagsCsv.split(",").filter { it.isNotBlank() }.toSet()

    val completedMomentIds: Set<String>
        get() = completedMomentIdsCsv.split(",").filter { it.isNotBlank() }.toSet()

    val tier: RelationshipTier
        get() = RelationshipTier.entries.lastOrNull { trustScore >= it.minTrust } ?: RelationshipTier.STRANGER
}

data class EmotionalChoice(
    val id: String,
    val zh: String,
    val pinyin: String,
    val en: String,
    val isLanguageMatch: Boolean,
    val trustDelta: Int,
    val memoryTagToRecord: String?,
    val feedbackCoaching: String,
    val nextNodeId: String? = null,
    val questEventId: String? = null
)

data class DialogueNode(
    val nodeId: String,
    val speakerZh: String,
    val speakerPinyin: String,
    val speakerEn: String,
    val contextNote: String = "",
    val choices: List<EmotionalChoice>
)

data class DialogueTree(
    val treeId: String,
    val title: String,
    val startNodeId: String,
    val requiredMemoryTag: String? = null,
    val nodes: List<DialogueNode>
) {
    fun nodeById(id: String): DialogueNode? = nodes.find { it.nodeId == id }
}

data class MeaningfulMoment(
    val id: String,
    val title: String,
    val contextNote: String,
    val promptZh: String,
    val promptPinyin: String,
    val promptEn: String,
    val requiredMemoryTag: String? = null,
    val choices: List<EmotionalChoice>
)

data class RichNpcProfile(
    val identity: NpcIdentity,
    val personality: String,
    val speechPattern: String,
    val personalHistory: String,
    val storyMotivation: String,
    val portraitKey: String?,
    val robeColorHex: Long,
    val locationAreaId: String,
    val moment: MeaningfulMoment,
    val dialogueTree: DialogueTree
)

interface EmotionalNpcRepository {
    fun observeMemories(playerId: String): Flow<List<NpcMemoryState>>
    suspend fun recordMeaningfulChoice(
        playerId: String,
        npcId: String,
        momentId: String,
        trustDelta: Int,
        memoryTag: String?
    ): Boolean
}

object EmotionalNpcCatalog {
    val profiles: List<RichNpcProfile> = listOf(
        RichNpcProfile(
            identity = NpcIdentity("lin_xia", "Lin Xia", "林夏", "Village Guide", "qinghe_square"),
            personality = "Warm, observant, quietly carries memories of her older brother who moved to Jade City.",
            speechPattern = "Clear everyday Mandarin with encouraging tones and gentle polite particles (吧, 呢).",
            personalHistory = "Grew up crossing Qinghe Bridge daily to deliver tea letters for Master Chen.",
            storyMotivation = "Hopes to decode the unfinished Lantern Scroll before the August lantern festival.",
            portraitKey = "lin_mei",
            robeColorHex = 0xFF2A7B5F,
            locationAreaId = "qinghe_square",
            moment = MeaningfulMoment(
                id = "moment_lin_xia_welcome",
                title = "A Lantern by the Bridge",
                contextNote = "Lin Xia notices you studying the village sign and smiles warmly.",
                promptZh = "你好！欢迎来到清河村！你今天累不累？",
                promptPinyin = "Nǐ hǎo! Huānyíng láidào Qīnghé Cūn! Nǐ jīntiān lèi bu lèi?",
                promptEn = "Hello! Welcome to Qinghe Village! Are you tired today?",
                choices = listOf(
                    EmotionalChoice(
                        id = "lx_warm",
                        zh = "我不累，谢谢！我想认识清河村。",
                        pinyin = "Wǒ bú lèi, xièxie! Wǒ xiǎng rènshi Qīnghé Cūn.",
                        en = "I'm not tired, thank you! I want to get to know Qinghe Village.",
                        isLanguageMatch = true,
                        trustDelta = 20,
                        memoryTagToRecord = "expressed_curiosity_to_lin_xia",
                        feedbackCoaching = "Lin Xia remembers your curiosity! Note 不 shifts to rising bú before the 4th-tone word lèi (累).",
                        nextNodeId = "lx_n2",
                        questEventId = "talk_lin_xia"
                    ),
                    EmotionalChoice(
                        id = "lx_rest",
                        zh = "有一点累，我们慢慢走吧。",
                        pinyin = "Yǒu yìdiǎn lèi, wǒmen mànmàn zǒu ba.",
                        en = "A little tired — let's walk slowly.",
                        isLanguageMatch = true,
                        trustDelta = 20,
                        memoryTagToRecord = "chose_gentle_pace_with_lin_xia",
                        feedbackCoaching = "Natural and honest! 慢慢 (mànmàn) means 'slowly', and 吧 softens suggestions.",
                        nextNodeId = "lx_n2",
                        questEventId = "talk_lin_xia"
                    ),
                    EmotionalChoice(
                        id = "lx_mismatch",
                        zh = "我要买米饭。",
                        pinyin = "Wǒ yào mǎi mǐfàn.",
                        en = "I want to buy rice.",
                        isLanguageMatch = false,
                        trustDelta = 0,
                        memoryTagToRecord = null,
                        feedbackCoaching = "米饭 (mǐfàn) is useful at the Noodle House! Here Lin Xia asked if you feel tired (累 lèi).",
                        nextNodeId = "lx_n1"
                    )
                )
            ),
            dialogueTree = DialogueTree(
                treeId = "tree_lin_xia_ch1",
                title = "Lanterns of Qinghe Village",
                startNodeId = "lx_n1",
                nodes = listOf(
                    DialogueNode(
                        nodeId = "lx_n1",
                        speakerZh = "你好！欢迎来到清河村。你叫什么名字？",
                        speakerPinyin = "Nǐ hǎo! Huānyíng láidào Qīnghé Cūn. Nǐ jiào shénme míngzi?",
                        speakerEn = "Hello! Welcome to Qinghe Village. What is your name?",
                        contextNote = "The village square lanterns sway softly beside the old stone well.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "lx_intro_ok",
                                zh = "你好！很高兴认识你！",
                                pinyin = "Nǐ hǎo! Hěn gāoxìng rènshi nǐ!",
                                en = "Hello! Very happy to meet you!",
                                isLanguageMatch = true,
                                trustDelta = 18,
                                memoryTagToRecord = "greeted_lin_xia",
                                feedbackCoaching = "Great introduction! 很高兴认识你 is the classic warm greeting when meeting someone new.",
                                nextNodeId = "lx_n2",
                                questEventId = "talk_lin_xia"
                            ),
                            EmotionalChoice(
                                id = "lx_intro_ask_scroll",
                                zh = "你好，这个红灯笼是什么？",
                                pinyin = "Nǐ hǎo, zhège hóng dēnglong shì shénme?",
                                en = "Hello, what is this red lantern?",
                                isLanguageMatch = true,
                                trustDelta = 18,
                                memoryTagToRecord = "asked_lin_xia_about_lantern",
                                feedbackCoaching = "Asking 是什么 (what is it?) unlocks the Lantern Scroll mystery naturally!",
                                nextNodeId = "lx_n2",
                                questEventId = "talk_lin_xia"
                            ),
                            EmotionalChoice(
                                id = "lx_intro_wrong",
                                zh = "多少钱？",
                                pinyin = "Duōshao qián?",
                                en = "How much money?",
                                isLanguageMatch = false,
                                trustDelta = 0,
                                memoryTagToRecord = null,
                                feedbackCoaching = "Save 多少钱 for Master Chen's shop! Right now Lin Xia is greeting you warmly.",
                                nextNodeId = "lx_n1"
                            )
                        )
                    ),
                    DialogueNode(
                        nodeId = "lx_n2",
                        speakerZh = "西边是集市，东边是面馆，北边是学堂。你想先去哪里？",
                        speakerPinyin = "Xībiān shì jíshì, dōngbiān shì miànguǎn, běibiān shì xuétáng. Nǐ xiǎng xiān qù nǎlǐ?",
                        speakerEn = "West is the market, east is the noodle house, north is the training hall. Where would you like to go first?",
                        contextNote = "She points along the three stone paths branching from the square.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "lx_to_market",
                                zh = "我想去西边的集市看陈师傅。",
                                pinyin = "Wǒ xiǎng qù xībiān de jíshì kàn Chén shīfu.",
                                en = "I want to go to the west market to see Master Chen.",
                                isLanguageMatch = true,
                                trustDelta = 10,
                                memoryTagToRecord = "headed_to_market",
                                feedbackCoaching = "Perfect direction phrase! 西边 (xībiān) means west side.",
                                nextNodeId = "lx_n3",
                                questEventId = "learn_directions"
                            ),
                            EmotionalChoice(
                                id = "lx_to_food",
                                zh = "我想去东边的饭馆吃饭！",
                                pinyin = "Wǒ xiǎng qù dōngbiān de fànguǎn chīfàn!",
                                en = "I want to go to the east restaurant to eat!",
                                isLanguageMatch = true,
                                trustDelta = 10,
                                memoryTagToRecord = "headed_to_restaurant",
                                feedbackCoaching = "Nice! 吃饭 (chīfàn) literally means 'eat rice', used for having a meal.",
                                nextNodeId = "lx_n3",
                                questEventId = "learn_directions"
                            )
                        )
                    ),
                    DialogueNode(
                        nodeId = "lx_n3",
                        speakerZh = "太好了！八月灯会快到了，如果有时间，也帮我看看古桥的铭文吧。",
                        speakerPinyin = "Tài hǎo le! Bāyuè dēnghuì kuài dào le, rúguǒ yǒu shíjiān, yě bāng wǒ kànkan gǔqiáo de míngwén ba.",
                        speakerEn = "Wonderful! The August lantern festival is near. If you have time, help me read the old bridge inscription too.",
                        contextNote = "Her voice drops thoughtfully when mentioning the inscription — a clue to her brother's departure.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "lx_promise",
                                zh = "没问题，我们一起学！",
                                pinyin = "Méi wèntí, wǒmen yìqǐ xué!",
                                en = "No problem, let's learn together!",
                                isLanguageMatch = true,
                                trustDelta = 12,
                                memoryTagToRecord = "promised_help_scroll",
                                feedbackCoaching = "Lin Xia smiles genuinely. She will remember your promise whenever you examine inscriptions!",
                                nextNodeId = null,
                                questEventId = "accept_scroll_mystery"
                            )
                        )
                    )
                )
            )
        ),
        RichNpcProfile(
            identity = NpcIdentity("master_chen", "Master Chen", "陈师傅", "Merchant & Tea Master", "qinghe_market"),
            personality = "Calm, reflective, values sincerity over speed, remembers anyone who greets him respectfully.",
            speechPattern = "Measured polite Mandarin featuring respectful pronouns (您) and short poetic phrases.",
            personalHistory = "Apprenticed beneath Cloud Peak Temple forty years ago before opening Qinghe's tea stall.",
            storyMotivation = "Guards the village's oldest tea journal and hopes a patient learner will decode the Lantern Scroll.",
            portraitKey = "chen",
            robeColorHex = 0xFF8C5327,
            locationAreaId = "qinghe_market",
            moment = MeaningfulMoment(
                id = "moment_chen_respect",
                title = "The Unhurried Cup",
                contextNote = "Steam curls beside the ceramic teapot. Master Chen pauses to observe how you greet him.",
                promptZh = "喝茶不急。你为什么想学习中文？",
                promptPinyin = "Hē chá bù jí. Nǐ wèishénme xiǎng xuéxí Zhōngwén?",
                promptEn = "There's no rush in drinking tea. Why do you want to learn Chinese?",
                choices = listOf(
                    EmotionalChoice(
                        id = "mc_respect",
                        zh = "您好！我想听懂这里的故事和朋友。",
                        pinyin = "Nín hǎo! Wǒ xiǎng tīngdǒng zhèlǐ de gùshi hé péngyou.",
                        en = "Hello (respectful)! I want to understand the stories and friends here.",
                        isLanguageMatch = true,
                        trustDelta = 25,
                        memoryTagToRecord = "greeted_chen_respectfully",
                        feedbackCoaching = "Using 您好 deeply moved Master Chen. Respect builds lasting trust!",
                        questEventId = "talk_master_chen"
                    ),
                    EmotionalChoice(
                        id = "mc_try",
                        zh = "谢谢您！我想慢慢学，不怕错。",
                        pinyin = "Xièxie nín! Wǒ xiǎng mànmàn xué, bú pà cuò.",
                        en = "Thank you! I want to learn steadily and not fear mistakes.",
                        isLanguageMatch = true,
                        trustDelta = 25,
                        memoryTagToRecord = "shared_patience_with_chen",
                        feedbackCoaching = "Master Chen nods warmly. 不怕错 (bú pà cuò, unafraid of mistakes) is a wonderful mindset.",
                        questEventId = "talk_master_chen"
                    )
                )
            ),
            dialogueTree = DialogueTree(
                treeId = "tree_master_chen_ch1",
                title = "Tea & The Old Scroll",
                startNodeId = "mc_n1",
                nodes = listOf(
                    DialogueNode(
                        nodeId = "mc_n1",
                        speakerZh = "欢迎光临！您想喝茶，还是看看东西？",
                        speakerPinyin = "Huānyíng guānglín! Nín xiǎng hē chá, háishi kànkan dōngxi?",
                        speakerEn = "Welcome! Would you like to drink tea, or browse the items?",
                        contextNote = "Teacups, bamboo brushes, and red lanterns sit neatly on wooden shelves.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "mc_polite_tea",
                                zh = "陈师傅，您好！一杯茶多少钱？",
                                pinyin = "Chén shīfu, nín hǎo! Yì bēi chá duōshao qián?",
                                en = "Hello Master Chen! How much is one cup of tea?",
                                isLanguageMatch = true,
                                trustDelta = 20,
                                memoryTagToRecord = "asked_tea_price_politely",
                                feedbackCoaching = "Polite and clear! 一杯茶 uses the cup measure word 杯 (bēi).",
                                nextNodeId = "mc_n2",
                                questEventId = "talk_master_chen"
                            ),
                            EmotionalChoice(
                                id = "mc_ask_scroll",
                                zh = "请问，水静心明是什么意思？",
                                pinyin = "Qǐngwèn, shuǐ jìng xīn míng shì shénme yìsi?",
                                en = "Excuse me, what does '水静心明' mean?",
                                isLanguageMatch = true,
                                trustDelta = 22,
                                memoryTagToRecord = "asked_chen_about_proverb",
                                feedbackCoaching = "Master Chen's eyes brighten. 请问 (may I ask) is golden polite Mandarin!",
                                nextNodeId = "mc_n2",
                                questEventId = "talk_master_chen"
                            )
                        )
                    ),
                    DialogueNode(
                        nodeId = "mc_n2",
                        speakerZh = "一杯茶十二块。先写“水”字，再读铭文，你会明白更多。",
                        speakerPinyin = "Yì bēi chá shí'èr kuài. Xiān xiě 'shuǐ' zì, zài dú míngwén, nǐ huì míngbai gèng duō.",
                        speakerEn = "One cup of tea is 12 yuan. First write the character 水, then read the inscription, and you will understand more.",
                        contextNote = "He taps a worn wooden brush case smiling calmly.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "mc_thanks",
                                zh = "谢谢您！我明白了。",
                                pinyin = "Xièxie nín! Wǒ míngbai le.",
                                en = "Thank you! I understand now.",
                                isLanguageMatch = true,
                                trustDelta = 12,
                                memoryTagToRecord = "learned_from_chen",
                                feedbackCoaching = "明白了 (míngbai le) naturally expresses sudden understanding.",
                                nextNodeId = null
                            )
                        )
                    )
                )
            )
        ),
        RichNpcProfile(
            identity = NpcIdentity("wei_ming", "Wei Ming", "伟明", "Restaurant Owner", "qinghe_restaurant"),
            personality = "Lively, generous, proud of his family's hand-pulled noodle broth, always eager to teach food words.",
            speechPattern = "Warm everyday Mandarin with food adjectives (好吃, 香) and clear ordering questions.",
            personalHistory = "Took over Qinghe Noodle House from his mother and keeps her handwritten recipe book behind the counter.",
            storyMotivation = "Wants to serve every traveler a hot bowl and make sure no one feels shy ordering in Chinese.",
            portraitKey = null,
            robeColorHex = 0xFFB4332D,
            locationAreaId = "qinghe_restaurant",
            moment = MeaningfulMoment(
                id = "moment_wei_ming_order",
                title = "Steam Over the Noodle Pot",
                contextNote = "Wei Ming grins over rising broth steam and waves you to the counter.",
                promptZh = "你好！你今天想吃什么？包子还是面条？",
                promptPinyin = "Nǐ hǎo! Nǐ jīntiān xiǎng chī shénme? Bāozi háishi miàntiáo?",
                promptEn = "Hello! What would you like to eat today? Steamed buns or noodles?",
                choices = listOf(
                    EmotionalChoice(
                        id = "wm_noodles",
                        zh = "我想吃一碗面条，谢谢！",
                        pinyin = "Wǒ xiǎng chī yì wǎn miàntiáo, xièxie!",
                        en = "I'd like a bowl of noodles, thank you!",
                        isLanguageMatch = true,
                        trustDelta = 22,
                        memoryTagToRecord = "ordered_noodles_from_wei_ming",
                        feedbackCoaching = "Spot on! 一碗 (yì wǎn) is the measure word for bowls of noodles or rice.",
                        questEventId = "talk_wei_ming"
                    ),
                    EmotionalChoice(
                        id = "wm_baozi",
                        zh = "我要两个包子，好吃吗？",
                        pinyin = "Wǒ yào liǎng gè bāozi, hǎochī ma?",
                        en = "I want two steamed buns — are they delicious?",
                        isLanguageMatch = true,
                        trustDelta = 22,
                        memoryTagToRecord = "asked_wei_ming_baozi",
                        feedbackCoaching = "Wei Ming laughs heartily! Remember 两 (liǎng) is used before measure words like 个.",
                        questEventId = "talk_wei_ming"
                    ),
                    EmotionalChoice(
                        id = "wm_wrong",
                        zh = "火车三点出发。",
                        pinyin = "Huǒchē sān diǎn chūfā.",
                        en = "The train departs at 3 o'clock.",
                        isLanguageMatch = false,
                        trustDelta = 0,
                        memoryTagToRecord = null,
                        feedbackCoaching = "Good travel phrase! Here Wei Ming is asking what you'd like to eat (吃 chī)."
                    )
                )
            ),
            dialogueTree = DialogueTree(
                treeId = "tree_wei_ming_ch1",
                title = "Ordering at Qinghe Noodle House",
                startNodeId = "wm_n1",
                nodes = listOf(
                    DialogueNode(
                        nodeId = "wm_n1",
                        speakerZh = "欢迎！今天包子八块，米饭十块，面条十五块。你要什么？",
                        speakerPinyin = "Huānyíng! Jīntiān bāozi bā kuài, mǐfàn shí kuài, miàntiáo shíwǔ kuài. Nǐ yào shénme?",
                        speakerEn = "Welcome! Today buns are 8, rice is 10, noodles are 15. What would you like?",
                        contextNote = "The chalkboard menu behind him lists the day's prices clearly.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "wm_d_rice",
                                zh = "我想吃米饭，再要一杯茶。",
                                pinyin = "Wǒ xiǎng chī mǐfàn, zài yào yì bēi chá.",
                                en = "I'd like steamed rice, and also a cup of tea.",
                                isLanguageMatch = true,
                                trustDelta = 15,
                                memoryTagToRecord = "ordered_combo_wei_ming",
                                feedbackCoaching = "再要 (zài yào) means 'and also add' — very natural when ordering!",
                                nextNodeId = "wm_n2",
                                questEventId = "talk_wei_ming"
                            ),
                            EmotionalChoice(
                                id = "wm_d_bun",
                                zh = "两个包子一共多少钱？",
                                pinyin = "Liǎng gè bāozi yígòng duōshao qián?",
                                en = "How much are two steamed buns altogether?",
                                isLanguageMatch = true,
                                trustDelta = 15,
                                memoryTagToRecord = "calculated_buns_wei_ming",
                                feedbackCoaching = "Smart question! 一共 (yígòng) asks for the total price.",
                                nextNodeId = "wm_n2",
                                questEventId = "talk_wei_ming"
                            )
                        )
                    ),
                    DialogueNode(
                        nodeId = "wm_n2",
                        speakerZh = "好嘞！慢慢吃。对了，我妹妹昨天在灯笼柱后看到一张纸条！",
                        speakerPinyin = "Hǎolei! Mànmàn chī. Duìle, wǒ mèimei zuótiān zài dēnglongzhù hòu kàndào yì zhāng zhǐtiáo!",
                        speakerEn = "Coming right up! Enjoy your meal. Oh, my younger sister spotted a note behind the lantern post yesterday!",
                        contextNote = "A helpful hint pointing toward the Residential Area lantern post.",
                        choices = listOf(
                            EmotionalChoice(
                                id = "wm_d_thanks",
                                zh = "谢谢你！我去看看！",
                                pinyin = "Xièxie nǐ! Wǒ qù kànkan!",
                                en = "Thank you! I'll go take a look!",
                                isLanguageMatch = true,
                                trustDelta = 10,
                                memoryTagToRecord = "heard_lantern_note_hint",
                                feedbackCoaching = "看看 (kànkan) repeats the verb to soften it into 'take a quick look'.",
                                nextNodeId = null
                            )
                        )
                    )
                )
            )
        )
    )

    fun byId(id: String): RichNpcProfile? = profiles.find { it.identity.id == id }
}
