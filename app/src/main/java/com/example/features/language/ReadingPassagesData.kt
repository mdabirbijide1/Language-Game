package com.example.features.language

data class ReadingQuestion(
    val promptEn: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class ReadingPassage(
    val id: String,
    val title: String,
    val zhTitle: String,
    val kind: String, // "Sign", "Menu", "Letter", "Price List", "Inscription"
    val bodyZh: String,
    val bodyPinyin: String,
    val bodyEn: String,
    val keyVocabIds: List<String>,
    val question: ReadingQuestion
)

object ReadingPassagesCatalog {
    val all: List<ReadingPassage> = listOf(
        ReadingPassage(
            id = "read_village_sign",
            title = "Qinghe Village Gate Sign",
            zhTitle = "清河村路牌",
            kind = "Sign",
            bodyZh = "欢迎来到清河村！\n西边：集市和茶铺\n东边：清河面馆\n北边：学堂",
            bodyPinyin = "Huānyíng láidào Qīnghé Cūn!\nXībiān: jíshì hé chápù\nDōngbiān: Qīnghé miànguǎn\nBěibiān: xuétáng",
            bodyEn = "Welcome to Qinghe Village!\nWest: Market & Tea Shop\nEast: Qinghe Noodle House\nNorth: Training Hall",
            keyVocabIds = listOf("xi", "dong", "bei", "fanguan"),
            question = ReadingQuestion(
                promptEn = "According to the sign, which direction is the Noodle House?",
                options = listOf("East (东边)", "West (西边)", "North (北边)"),
                correctIndex = 0,
                explanation = "The sign reads 东边：清河面馆 — East: Qinghe Noodle House."
            )
        ),
        ReadingPassage(
            id = "read_menu",
            title = "Wei Ming's Morning Menu",
            zhTitle = "今日菜单",
            kind = "Menu",
            bodyZh = "清河面馆菜单：\n包子：八块\n米饭：十块\n面条：十五块\n热茶：十二块",
            bodyPinyin = "Qīnghé miànguǎn càidān:\nBāozi: bā kuài\nMǐfàn: shí kuài\nMiàntiáo: shíwǔ kuài\nRè chá: shí'èr kuài",
            bodyEn = "Qinghe Noodle House Menu:\nSteamed bun: 8 yuan\nSteamed rice: 10 yuan\nNoodles: 15 yuan\nHot tea: 12 yuan",
            keyVocabIds = listOf("baozi", "mifan", "miantiao", "cha", "kuai"),
            question = ReadingQuestion(
                promptEn = "How much does one bowl of noodles (面条) cost?",
                options = listOf("8 yuan", "12 yuan", "15 yuan"),
                correctIndex = 2,
                explanation = "十五块 means 15 yuan."
            )
        ),
        ReadingPassage(
            id = "read_letter",
            title = "Lin Xia's Letter from Jade City",
            zhTitle = "林夏的家书",
            kind = "Letter",
            bodyZh = "林夏：\n你好！我昨天到了玉城。这里很大，人很多。\n我不累，每天都喝茶。秋天见！\n哥哥",
            bodyPinyin = "Lín Xià:\nNǐ hǎo! Wǒ zuótiān dào le Yùchéng. Zhèlǐ hěn dà, rén hěn duō.\nWǒ bú lèi, měitiān dōu hē chá. Qiūtiān jiàn!\nGēge",
            bodyEn = "Lin Xia,\nHello! I arrived in Jade City yesterday. It is very big, with many people.\nI am not tired and drink tea every day. See you in autumn!\nOlder Brother",
            keyVocabIds = listOf("zuotian", "da", "duo", "gege"),
            question = ReadingQuestion(
                promptEn = "When did Lin Xia's brother say he will see her again?",
                options = listOf("Tomorrow", "Yesterday", "In autumn (秋天)"),
                correctIndex = 2,
                explanation = "He signs off with 秋天见！ — See you in autumn!"
            )
        ),
        ReadingPassage(
            id = "read_scroll_clue",
            title = "Lantern Scroll Inscription",
            zhTitle = "灯笼残卷铭文",
            kind = "Inscription",
            bodyZh = "水静心明，门开待归。\n八月灯会，三人共读此卷。",
            bodyPinyin = "Shuǐ jìng xīn míng, mén kāi dài guī.\nBāyuè dēnghuì, sān rén gòng dú cǐ juàn.",
            bodyEn = "Water still, heart clear; gate open, awaiting return.\nAt the August lantern festival, three friends read this scroll together.",
            keyVocabIds = listOf("shui", "yue", "san", "ren", "du"),
            question = ReadingQuestion(
                promptEn = "In which month is the lantern festival mentioned in the scroll?",
                options = listOf("July (七月)", "August (八月)", "September (九月)"),
                correctIndex = 1,
                explanation = "八月灯会 refers to the lantern festival in August."
            )
        )
    )
}
