package com.example.features.language

data class GrammarLesson(
    val id: String,
    val title: String,
    val zhTitle: String,
    val pattern: String,
    val explanation: String,
    val examples: List<GrammarExample>,
    val quizPromptEn: String,
    val quizOptionsZh: List<String>,
    val correctOptionIndex: Int,
    val quizFeedback: String
)

data class GrammarExample(
    val zh: String,
    val pinyin: String,
    val en: String
)

data class ToneGuide(
    val number: Int,
    val name: String,
    val markSample: String,
    val contour: String,
    val tip: String,
    val exampleZh: String,
    val examplePinyin: String,
    val exampleEn: String
)

data class SandhiRule(
    val id: String,
    val title: String,
    val ruleSummary: String,
    val examples: List<String>
)

data class StrokeGuide(
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val radical: String,
    val strokeCount: Int,
    val strokeOrderNames: List<String>,
    val guidePaths: List<List<Pair<Float, Float>>> // normalized 0..1 polyline guides
)

object GrammarAndPronunciationCatalog {
    val grammarLessons: List<GrammarLesson> = listOf(
        GrammarLesson(
            id = "gram_shi_identity",
            title = "Identifying People & Things with 是",
            zhTitle = "是字句",
            pattern = "Subject + 是 (shì) + Noun",
            explanation = "是 links a subject to a noun, similar to 'am / is / are'. Note that Mandarin does NOT use 是 before standalone adjectives like 'good' or 'tired'.",
            examples = listOf(
                GrammarExample("我是学生。", "Wǒ shì xuésheng.", "I am a student."),
                GrammarExample("她是林夏。", "Tā shì Lín Xià.", "She is Lin Xia."),
                GrammarExample("这是我的书。", "Zhè shì wǒ de shū.", "This is my book.")
            ),
            quizPromptEn = "How do you say 'I am a traveler'?",
            quizOptionsZh = listOf("我是旅行者。", "我很好旅行者。", "我叫旅行者吗。"),
            correctOptionIndex = 0,
            quizFeedback = "我是旅行者 uses 是 to link the subject 我 with the noun 旅行者."
        ),
        GrammarLesson(
            id = "gram_ma_questions",
            title = "Yes/No Questions with 吗",
            zhTitle = "吗字疑问句",
            pattern = "Statement + 吗 (ma)?",
            explanation = "Turn any statement into a yes/no question simply by placing 吗 at the end. Word order stays the same — no rearranging required!",
            examples = listOf(
                GrammarExample("你喝茶吗？", "Nǐ hē chá ma?", "Do you drink tea?"),
                GrammarExample("这是苹果吗？", "Zhè shì píngguǒ ma?", "Is this an apple?"),
                GrammarExample("你累吗？", "Nǐ lèi ma?", "Are you tired?")
            ),
            quizPromptEn = "Turn 'You like tea' (你喜欢茶) into a yes/no question:",
            quizOptionsZh = listOf("你喜欢茶吗？", "吗你喜欢茶？", "你喜欢吗茶？"),
            correctOptionIndex = 0,
            quizFeedback = "Add 吗 at the very end of the sentence: 你喜欢茶吗？"
        ),
        GrammarLesson(
            id = "gram_xiang_want",
            title = "Expressing Wishes with 想",
            zhTitle = "想 + 动词",
            pattern = "Subject + 想 (xiǎng) + Verb + Object",
            explanation = "想 gently expresses 'would like to' or 'want to'. It is softer and more polite than 要 when ordering food or making plans.",
            examples = listOf(
                GrammarExample("我想吃米饭。", "Wǒ xiǎng chī mǐfàn.", "I would like to eat rice."),
                GrammarExample("我想学中文。", "Wǒ xiǎng xué Zhōngwén.", "I want to learn Chinese."),
                GrammarExample("我们想去集市。", "Wǒmen xiǎng qù jíshì.", "We would like to go to the market.")
            ),
            quizPromptEn = "Politely say 'I would like to drink tea':",
            quizOptionsZh = listOf("我想喝茶。", "我喝想茶。", "茶我想喝。"),
            correctOptionIndex = 0,
            quizFeedback = "Place 想 right before the action verb 喝: 我想喝茶。"
        ),
        GrammarLesson(
            id = "gram_measure_ge",
            title = "Counting with Measure Words",
            zhTitle = "数量结构",
            pattern = "Number + Measure Word + Noun",
            explanation = "Between a number and a noun, Mandarin uses a measure word. 个 (gè) is the most common general measure word; 杯 (bēi) is for cups, 碗 (wǎn) for bowls, and 本 (běn) for books.",
            examples = listOf(
                GrammarExample("两个包子", "liǎng gè bāozi", "Two steamed buns"),
                GrammarExample("一杯水", "yì bēi shuǐ", "One cup of water"),
                GrammarExample("一碗面条", "yì wǎn miàntiáo", "One bowl of noodles")
            ),
            quizPromptEn = "Choose the natural way to order 'two steamed buns':",
            quizOptionsZh = listOf("两个包子", "二包子", "包二个子"),
            correctOptionIndex = 0,
            quizFeedback = "Use 两 (liǎng) before measure words like 个: 两个包子."
        ),
        GrammarLesson(
            id = "gram_zai_location",
            title = "Location with 在",
            zhTitle = "在 + 地点",
            pattern = "Subject + 在 (zài) + Place",
            explanation = "在 states where someone or something is located. To ask 'where', place 哪里 (nǎlǐ) right after 在.",
            examples = listOf(
                GrammarExample("饭馆在东边。", "Fànguǎn zài dōngbiān.", "The restaurant is on the east side."),
                GrammarExample("陈师傅在茶铺。", "Chén shīfu zài chápù.", "Master Chen is at the tea shop."),
                GrammarExample("学堂在哪里？", "Xuétáng zài nǎlǐ?", "Where is the training hall?")
            ),
            quizPromptEn = "Ask 'Where is the market?':",
            quizOptionsZh = listOf("集市在哪里？", "哪里在集市？", "集市是哪里？"),
            correctOptionIndex = 0,
            quizFeedback = "Keep the topic first, then 在哪里: 集市在哪里？"
        ),
        GrammarLesson(
            id = "gram_duoshao_price",
            title = "Asking Prices with 多少钱",
            zhTitle = "询问价格",
            pattern = "Item + 多少钱 (duōshao qián)?",
            explanation = "Simply name the item (or point and say 这个, 'this one') followed by 多少钱 to ask how much it costs.",
            examples = listOf(
                GrammarExample("这个多少钱？", "Zhège duōshao qián?", "How much is this?"),
                GrammarExample("一杯茶多少钱？", "Yì bēi chá duōshao qián?", "How much is one cup of tea?"),
                GrammarExample("一共二十块。", "Yígòng èrshí kuài.", "Twenty yuan altogether.")
            ),
            quizPromptEn = "Ask 'How much is this apple?':",
            quizOptionsZh = listOf("这个苹果多少钱？", "这个苹果几点？", "这个苹果是谁？"),
            correctOptionIndex = 0,
            quizFeedback = "多少钱 asks for a price: 这个苹果多少钱？"
        )
    )

    val pinyinInitials: List<String> = listOf("b p m f", "d t n l", "g k h", "j q x", "zh ch sh r", "z c s", "y w")
    val pinyinFinals: List<String> = listOf("a o e i u ü", "ai ei ao ou", "an en ang eng ong", "ia ie iu ian in iang", "ua uo ui uan un uang", "üe üan ün")

    val toneGuides: List<ToneGuide> = listOf(
        ToneGuide(1, "1st Tone (High Level)", "mā", "5 → 5 (steady high)", "Keep pitch high and level, like holding a calm singing note.", "妈", "mā", "Mother"),
        ToneGuide(2, "2nd Tone (Rising)", "má", "3 → 5 (rising)", "Rise smoothly upward, like asking 'What?' in English.", "茶", "chá", "Tea"),
        ToneGuide(3, "3rd Tone (Low Dipping)", "mǎ", "2 → 1 → 4 (low dip)", "In natural speech, it stays low and relaxed before other tones.", "水", "shuǐ", "Water"),
        ToneGuide(4, "4th Tone (Falling)", "mà", "5 → 1 (sharp fall)", "Drop pitch decisively from high to low, like a firm 'No!'.", "去", "qù", "To go"),
        ToneGuide(5, "Neutral Tone (Light)", "ma", "Short & unstressed", "Say it softly and briefly, letting the preceding tone lead.", "谢谢", "xièxie", "Thank you")
    )

    val sandhiRules: List<SandhiRule> = listOf(
        SandhiRule(
            id = "sandhi_3rd",
            title = "Two 3rd Tones (3 + 3 → 2 + 3)",
            ruleSummary = "When two 3rd tones appear together, the first lifts into a rising 2nd tone for smoother speech.",
            examples = listOf("你好 (nǐ hǎo → spoken ní hǎo)", "很好 (hěn hǎo → spoken hén hǎo)")
        ),
        SandhiRule(
            id = "sandhi_bu",
            title = "Tone Shift of 不 (bù)",
            ruleSummary = "Before a 4th tone, 不 rises to bú. Before tones 1, 2, or 3, it stays falling bù.",
            examples = listOf("不客气 (bú kèqi)", "不对 (bú duì)", "不是 (bú shì)", "不好 (bù hǎo)")
        ),
        SandhiRule(
            id = "sandhi_yi",
            title = "Tone Shift of 一 (yī)",
            ruleSummary = "一 is 1st tone when counting alone, rising yí before a 4th tone, and falling yì before tones 1, 2, or 3.",
            examples = listOf("一二三 (yī èr sān)", "一共 (yígòng)", "一杯茶 (yì bēi chá)")
        )
    )

    val strokeGuides: List<StrokeGuide> = listOf(
        StrokeGuide(
            hanzi = "人", pinyin = "rén", meaning = "Person", radical = "人 (person)", strokeCount = 2,
            strokeOrderNames = listOf("1. Left-falling (撇 piě)", "2. Right-falling (捺 nà)"),
            guidePaths = listOf(
                listOf(0.50f to 0.18f, 0.42f to 0.50f, 0.20f to 0.84f),
                listOf(0.46f to 0.42f, 0.62f to 0.66f, 0.82f to 0.84f)
            )
        ),
        StrokeGuide(
            hanzi = "一", pinyin = "yī", meaning = "One", radical = "一 (one)", strokeCount = 1,
            strokeOrderNames = listOf("1. Horizontal left-to-right (横 héng)"),
            guidePaths = listOf(
                listOf(0.16f to 0.50f, 0.84f to 0.50f)
            )
        ),
        StrokeGuide(
            hanzi = "大", pinyin = "dà", meaning = "Big", radical = "大 (big)", strokeCount = 3,
            strokeOrderNames = listOf("1. Horizontal (横)", "2. Left-falling (撇)", "3. Right-falling (捺)"),
            guidePaths = listOf(
                listOf(0.18f to 0.36f, 0.82f to 0.36f),
                listOf(0.50f to 0.16f, 0.44f to 0.54f, 0.18f to 0.86f),
                listOf(0.50f to 0.42f, 0.66f to 0.66f, 0.84f to 0.86f)
            )
        ),
        StrokeGuide(
            hanzi = "口", pinyin = "kǒu", meaning = "Mouth / opening", radical = "口 (mouth)", strokeCount = 3,
            strokeOrderNames = listOf("1. Vertical left (竖)", "2. Horizontal-turn-down (横折)", "3. Closing horizontal (横)"),
            guidePaths = listOf(
                listOf(0.24f to 0.26f, 0.24f to 0.78f),
                listOf(0.24f to 0.26f, 0.76f to 0.26f, 0.76f to 0.78f),
                listOf(0.24f to 0.76f, 0.76f to 0.76f)
            )
        ),
        StrokeGuide(
            hanzi = "水", pinyin = "shuǐ", meaning = "Water", radical = "水 (water)", strokeCount = 4,
            strokeOrderNames = listOf("1. Center vertical-hook (竖钩)", "2. Left horizontal-sweep (横撇)", "3. Right short sweep (撇)", "4. Right dot-fall (捺)"),
            guidePaths = listOf(
                listOf(0.50f to 0.14f, 0.50f to 0.84f, 0.41f to 0.74f),
                listOf(0.18f to 0.44f, 0.38f to 0.44f, 0.18f to 0.76f),
                listOf(0.80f to 0.34f, 0.58f to 0.50f),
                listOf(0.56f to 0.48f, 0.84f to 0.78f)
            )
        ),
        StrokeGuide(
            hanzi = "山", pinyin = "shān", meaning = "Mountain", radical = "山 (mountain)", strokeCount = 3,
            strokeOrderNames = listOf("1. Center vertical (竖)", "2. Left vertical-turn-right (竖折)", "3. Right vertical (竖)"),
            guidePaths = listOf(
                listOf(0.50f to 0.18f, 0.50f to 0.78f),
                listOf(0.20f to 0.40f, 0.20f to 0.78f, 0.80f to 0.78f),
                listOf(0.80f to 0.40f, 0.80f to 0.80f)
            )
        ),
        StrokeGuide(
            hanzi = "日", pinyin = "rì", meaning = "Sun / day", radical = "日 (sun)", strokeCount = 4,
            strokeOrderNames = listOf("1. Left vertical (竖)", "2. Top-right turn (横折)", "3. Middle horizontal (横)", "4. Bottom horizontal (横)"),
            guidePaths = listOf(
                listOf(0.28f to 0.18f, 0.28f to 0.82f),
                listOf(0.28f to 0.18f, 0.72f to 0.18f, 0.72f to 0.82f),
                listOf(0.28f to 0.50f, 0.72f to 0.50f),
                listOf(0.28f to 0.80f, 0.72f to 0.80f)
            )
        ),
        StrokeGuide(
            hanzi = "木", pinyin = "mù", meaning = "Tree / wood", radical = "木 (wood)", strokeCount = 4,
            strokeOrderNames = listOf("1. Horizontal (横)", "2. Center vertical (竖)", "3. Left sweep (撇)", "4. Right fall (捺)"),
            guidePaths = listOf(
                listOf(0.18f to 0.38f, 0.82f to 0.38f),
                listOf(0.50f to 0.14f, 0.50f to 0.86f),
                listOf(0.49f to 0.40f, 0.18f to 0.76f),
                listOf(0.51f to 0.40f, 0.82f to 0.76f)
            )
        ),
        StrokeGuide(
            hanzi = "茶", pinyin = "chá", meaning = "Tea", radical = "艹 (grass)", strokeCount = 9,
            strokeOrderNames = listOf("1-3. Grass top (艹)", "4-5. Roof (人)", "6-9. Wood base (木)"),
            guidePaths = listOf(
                listOf(0.22f to 0.22f, 0.78f to 0.22f),
                listOf(0.50f to 0.30f, 0.20f to 0.54f),
                listOf(0.50f to 0.30f, 0.80f to 0.54f),
                listOf(0.28f to 0.62f, 0.72f to 0.62f),
                listOf(0.50f to 0.48f, 0.50f to 0.86f)
            )
        ),
        StrokeGuide(
            hanzi = "心", pinyin = "xīn", meaning = "Heart / mind", radical = "心 (heart)", strokeCount = 4,
            strokeOrderNames = listOf("1. Left dot (点)", "2. Curved hook (卧钩)", "3. Center dot (点)", "4. Right dot (点)"),
            guidePaths = listOf(
                listOf(0.22f to 0.50f, 0.18f to 0.68f),
                listOf(0.32f to 0.48f, 0.40f to 0.76f, 0.68f to 0.76f, 0.68f to 0.62f),
                listOf(0.46f to 0.36f, 0.50f to 0.48f),
                listOf(0.76f to 0.42f, 0.84f to 0.58f)
            )
        )
    )
}
