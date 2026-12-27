package com.example.features.language

/**
 * 108 reviewed Standard Simplified Mandarin beginner entries across 12 practical categories.
 * Every vocabId is stable and unique; no duplicate simplified words.
 */
object CurriculumVocabulary {
    val categories: List<String> = listOf(
        "Greetings",
        "Pronouns",
        "Introductions",
        "Numbers",
        "Dates & Time",
        "Family",
        "Food",
        "Shopping",
        "Money",
        "Directions",
        "Transportation",
        "Daily Activities"
    )

    val entries: List<VocabularyItem> = listOf(
        // 1. Greetings (9)
        VocabularyItem("ni_hao", "你好", "nǐ hǎo", "Hello", 1, "Greetings", 1, "你好！欢迎来到清河村。", "Nǐ hǎo! Huānyíng láidào Qīnghé Cūn.", "Hello! Welcome to Qinghe Village."),
        VocabularyItem("nin_hao", "您好", "nín hǎo", "Hello (polite)", 1, "Greetings", 1, "陈师傅，您好！", "Chén shīfu, nín hǎo!", "Hello, Master Chen!"),
        VocabularyItem("xiexie", "谢谢", "xièxie", "Thank you", 1, "Greetings", 1, "谢谢你的帮助！", "Xièxie nǐ de bāngzhù!", "Thank you for your help!"),
        VocabularyItem("bu_keqi", "不客气", "bú kèqi", "You're welcome", 1, "Greetings", 1, "不客气，慢慢来。", "Bú kèqi, mànmàn lái.", "You're welcome, take your time."),
        VocabularyItem("zaijian", "再见", "zàijiàn", "Goodbye", 1, "Greetings", 1, "明天再见！", "Míngtiān zàijiàn!", "See you tomorrow!"),
        VocabularyItem("duibuqi", "对不起", "duìbuqǐ", "I'm sorry", 1, "Greetings", 1, "对不起，我来晚了。", "Duìbuqǐ, wǒ lái wǎn le.", "Sorry, I arrived late."),
        VocabularyItem("mei_guanxi", "没关系", "méi guānxi", "It's okay / No problem", 1, "Greetings", 1, "没关系，我们一起学。", "Méi guānxi, wǒmen yìqǐ xué.", "No problem, let's learn together."),
        VocabularyItem("zaoshang_hao", "早上好", "zǎoshang hǎo", "Good morning", 1, "Greetings", 1, "林夏，早上好！", "Lín Xià, zǎoshang hǎo!", "Good morning, Lin Xia!"),
        VocabularyItem("qing", "请", "qǐng", "Please", 1, "Greetings", 1, "请进，请坐！", "Qǐng jìn, qǐng zuò!", "Please come in and have a seat!"),

        // 2. Pronouns (9)
        VocabularyItem("wo", "我", "wǒ", "I / me", 1, "Pronouns", 1, "我是新来的旅行者。", "Wǒ shì xīn lái de lǚxíngzhě.", "I am a newly arrived traveler."),
        VocabularyItem("ni", "你", "nǐ", "You (singular)", 1, "Pronouns", 1, "你今天好吗？", "Nǐ jīntiān hǎo ma?", "How are you today?"),
        VocabularyItem("nin", "您", "nín", "You (respectful)", 1, "Pronouns", 1, "请问您贵姓？", "Qǐngwèn nín guìxìng?", "May I ask your surname?"),
        VocabularyItem("ta_he", "他", "tā", "He / him", 1, "Pronouns", 1, "他叫伟明。", "Tā jiào Wěi Míng.", "His name is Wei Ming."),
        VocabularyItem("ta_she", "她", "tā", "She / her", 1, "Pronouns", 1, "她是我的朋友。", "Tā shì wǒ de péngyou.", "She is my friend."),
        VocabularyItem("women", "我们", "wǒmen", "We / us", 1, "Pronouns", 1, "我们去集市吧。", "Wǒmen qù jíshì ba.", "Let's go to the market."),
        VocabularyItem("nimen", "你们", "nǐmen", "You (plural)", 1, "Pronouns", 1, "你们好！", "Nǐmen hǎo!", "Hello, everyone!"),
        VocabularyItem("zhe", "这", "zhè", "This", 1, "Pronouns", 1, "这是什么字？", "Zhè shì shénme zì?", "What character is this?"),
        VocabularyItem("na", "那", "nà", "That", 1, "Pronouns", 1, "那是古桥。", "Nà shì gǔqiáo.", "That is the old bridge."),

        // 3. Introductions (9)
        VocabularyItem("jiao", "叫", "jiào", "To be called", 1, "Introductions", 1, "你叫什么名字？", "Nǐ jiào shénme míngzi?", "What is your name?"),
        VocabularyItem("mingzi", "名字", "míngzi", "Name", 1, "Introductions", 1, "我的名字很好记。", "Wǒ de míngzi hěn hǎo jì.", "My name is easy to remember."),
        VocabularyItem("shi", "是", "shì", "To be (is/am/are)", 1, "Introductions", 1, "我是学生。", "Wǒ shì xuésheng.", "I am a student."),
        VocabularyItem("renshi", "认识", "rènshi", "To meet / know", 1, "Introductions", 1, "很高兴认识你！", "Hěn gāoxìng rènshi nǐ!", "Nice to meet you!"),
        VocabularyItem("gaoxing", "高兴", "gāoxìng", "Happy / glad", 1, "Introductions", 1, "我今天很高兴。", "Wǒ jīntiān hěn gāoxìng.", "I am very happy today."),
        VocabularyItem("pengyou", "朋友", "péngyou", "Friend", 1, "Introductions", 1, "她是我在清河村的朋友。", "Tā shì wǒ zài Qīnghé Cūn de péngyou.", "She is my friend in Qinghe Village."),
        VocabularyItem("laoshi", "老师", "lǎoshī", "Teacher", 1, "Introductions", 1, "陈师傅是好老师。", "Chén shīfu shì hǎo lǎoshī.", "Master Chen is a good teacher."),
        VocabularyItem("xuesheng", "学生", "xuésheng", "Student", 1, "Introductions", 1, "我是中文学生。", "Wǒ shì Zhōngwén xuésheng.", "I am a Chinese student."),
        VocabularyItem("zhongwen", "中文", "Zhōngwén", "Chinese language", 1, "Introductions", 1, "我喜欢学习中文。", "Wǒ xǐhuan xuéxí Zhōngwén.", "I enjoy learning Chinese."),

        // 4. Numbers (10)
        VocabularyItem("yi", "一", "yī", "One (1)", 1, "Numbers", 1, "一杯热茶。", "Yì bēi rè chá.", "One cup of hot tea."),
        VocabularyItem("er", "二", "èr", "Two (2)", 1, "Numbers", 1, "一、二、三。", "Yī, èr, sān.", "One, two, three."),
        VocabularyItem("san", "三", "sān", "Three (3)", 1, "Numbers", 1, "三个人在喝茶。", "Sān gè rén zài hē chá.", "Three people are drinking tea."),
        VocabularyItem("si", "四", "sì", "Four (4)", 1, "Numbers", 1, "四个包子。", "Sì gè bāozi.", "Four steamed buns."),
        VocabularyItem("wu", "五", "wǔ", "Five (5)", 1, "Numbers", 1, "五块钱。", "Wǔ kuài qián.", "Five yuan."),
        VocabularyItem("liu", "六", "liù", "Six (6)", 1, "Numbers", 1, "六点开门。", "Liù diǎn kāimén.", "It opens at six o'clock."),
        VocabularyItem("qi", "七", "qī", "Seven (7)", 1, "Numbers", 1, "七天是一周。", "Qī tiān shì yì zhōu.", "Seven days is one week."),
        VocabularyItem("ba", "八", "bā", "Eight (8)", 1, "Numbers", 1, "八个灯笼。", "Bā gè dēnglong.", "Eight lanterns."),
        VocabularyItem("jiu", "九", "jiǔ", "Nine (9)", 1, "Numbers", 1, "九月秋天来了。", "Jiǔyuè qiūtiān lái le.", "Autumn arrives in September."),
        VocabularyItem("shi_num", "十", "shí", "Ten (10)", 1, "Numbers", 1, "十个铜币。", "Shí gè tóngbì.", "Ten copper coins."),

        // 5. Dates & Time (9)
        VocabularyItem("jintian", "今天", "jīntiān", "Today", 1, "Dates & Time", 1, "今天天气很好。", "Jīntiān tiānqì hěn hǎo.", "The weather is nice today."),
        VocabularyItem("mingtian", "明天", "míngtiān", "Tomorrow", 1, "Dates & Time", 1, "明天我们去练字。", "Míngtiān wǒmen qù liànzì.", "Tomorrow we will practice writing."),
        VocabularyItem("zuotian", "昨天", "zuótiān", "Yesterday", 1, "Dates & Time", 1, "昨天我到了清河村。", "Zuótiān wǒ dào le Qīnghé Cūn.", "Yesterday I arrived in Qinghe Village."),
        VocabularyItem("xianzai", "现在", "xiànzài", "Now", 1, "Dates & Time", 1, "现在几点？", "Xiànzài jǐ diǎn?", "What time is it now?"),
        VocabularyItem("dian", "点", "diǎn", "O'clock", 1, "Dates & Time", 1, "现在八点。", "Xiànzài bā diǎn.", "It is eight o'clock now."),
        VocabularyItem("fenzhong", "分钟", "fēnzhōng", "Minute", 1, "Dates & Time", 1, "等我五分钟。", "Děng wǒ wǔ fēnzhōng.", "Wait five minutes for me."),
        VocabularyItem("yue", "月", "yuè", "Month", 1, "Dates & Time", 1, "八月有灯会。", "Bāyuè yǒu dēnghuì.", "There is a lantern festival in August."),
        VocabularyItem("hao_date", "号", "hào", "Day of month", 1, "Dates & Time", 1, "今天是十号。", "Jīntiān shì shí hào.", "Today is the tenth."),
        VocabularyItem("xingqi", "星期", "xīngqī", "Week", 1, "Dates & Time", 1, "星期天我不忙。", "Xīngqītiān wǒ bù máng.", "I am not busy on Sunday."),

        // 6. Family (8)
        VocabularyItem("jia", "家", "jiā", "Home / family", 1, "Family", 1, "欢迎来我家。", "Huānyíng lái wǒ jiā.", "Welcome to my home."),
        VocabularyItem("baba", "爸爸", "bàba", "Father / dad", 1, "Family", 1, "我爸爸喜欢喝茶。", "Wǒ bàba xǐhuan hē chá.", "My father likes drinking tea."),
        VocabularyItem("mama", "妈妈", "māma", "Mother / mom", 1, "Family", 1, "我妈妈会做面条。", "Wǒ māma huì zuò miàntiáo.", "My mother can make noodles."),
        VocabularyItem("gege", "哥哥", "gēge", "Older brother", 1, "Family", 1, "林夏的哥哥在玉城。", "Lín Xià de gēge zài Yùchéng.", "Lin Xia's older brother is in Jade City."),
        VocabularyItem("jiejie", "姐姐", "jiějie", "Older sister", 1, "Family", 1, "姐姐教我写字。", "Jiějie jiāo wǒ xiězì.", "Older sister teaches me to write."),
        VocabularyItem("didi", "弟弟", "dìdi", "Younger brother", 1, "Family", 1, "弟弟很聪明。", "Dìdi hěn cōngming.", "Younger brother is very clever."),
        VocabularyItem("meimei", "妹妹", "mèimei", "Younger sister", 1, "Family", 1, "妹妹喜欢红灯笼。", "Mèimei xǐhuan hóng dēnglong.", "Younger sister likes red lanterns."),
        VocabularyItem("ren", "人", "rén", "Person / people", 1, "Family", 1, "我家有四口人。", "Wǒ jiā yǒu sì kǒu rén.", "There are four people in my family."),

        // 7. Food (10)
        VocabularyItem("cha", "茶", "chá", "Tea", 1, "Food", 1, "这杯茶很好喝。", "Zhè bēi chá hěn hǎohē.", "This cup of tea is delicious."),
        VocabularyItem("shui", "水", "shuǐ", "Water", 1, "Food", 1, "请给我一杯水。", "Qǐng gěi wǒ yì bēi shuǐ.", "Please give me a glass of water."),
        VocabularyItem("mifan", "米饭", "mǐfàn", "Steamed rice", 1, "Food", 1, "我想吃米饭。", "Wǒ xiǎng chī mǐfàn.", "I want to eat steamed rice."),
        VocabularyItem("baozi", "包子", "bāozi", "Steamed bun", 1, "Food", 1, "我要两个包子。", "Wǒ yào liǎng gè bāozi.", "I want two steamed buns."),
        VocabularyItem("miantiao", "面条", "miàntiáo", "Noodles", 1, "Food", 1, "清河面馆的面条真香。", "Qīnghé miànguǎn de miàntiáo zhēn xiāng.", "The noodles at Qinghe Noodle House smell great."),
        VocabularyItem("pingguo", "苹果", "píngguǒ", "Apple", 1, "Food", 1, "这个苹果很甜。", "Zhège píngguǒ hěn tián.", "This apple is very sweet."),
        VocabularyItem("chi", "吃", "chī", "To eat", 1, "Food", 1, "你想吃什么？", "Nǐ xiǎng chī shénme?", "What do you want to eat?"),
        VocabularyItem("he", "喝", "hē", "To drink", 1, "Food", 1, "我喜欢喝热茶。", "Wǒ xǐhuan hē rè chá.", "I like drinking hot tea."),
        VocabularyItem("haochi", "好吃", "hǎochī", "Delicious (food)", 1, "Food", 1, "包子很好吃！", "Bāozi hěn hǎochī!", "The steamed buns are delicious!"),
        VocabularyItem("fanguan", "饭馆", "fànguǎn", "Restaurant", 1, "Food", 1, "饭馆在广场东边。", "Fànguǎn zài guǎngchǎng dōngbiān.", "The restaurant is east of the square."),

        // 8. Shopping (9)
        VocabularyItem("mai_buy", "买", "mǎi", "To buy", 1, "Shopping", 1, "我想买一支毛笔。", "Wǒ xiǎng mǎi yì zhī máobǐ.", "I want to buy a calligraphy brush."),
        VocabularyItem("mai_sell", "卖", "mài", "To sell", 1, "Shopping", 1, "这个铺子卖茶。", "Zhège pùzi mài chá.", "This shop sells tea."),
        VocabularyItem("shangdian", "商店", "shāngdiàn", "Shop / store", 1, "Shopping", 1, "商店在那边。", "Shāngdiàn zài nàbiān.", "The shop is over there."),
        VocabularyItem("dongxi", "东西", "dōngxi", "Thing / item", 1, "Shopping", 1, "你要买什么东西？", "Nǐ yào mǎi shénme dōngxi?", "What things do you want to buy?"),
        VocabularyItem("yao", "要", "yào", "To want / need", 1, "Shopping", 1, "我要一杯茶。", "Wǒ yào yì bēi chá.", "I want one cup of tea."),
        VocabularyItem("gei", "给", "gěi", "To give", 1, "Shopping", 1, "请给我一个苹果。", "Qǐng gěi wǒ yí gè píngguǒ.", "Please give me one apple."),
        VocabularyItem("da", "大", "dà", "Big / large", 1, "Shopping", 1, "这个灯笼很大。", "Zhège dēnglong hěn dà.", "This lantern is very big."),
        VocabularyItem("xiao", "小", "xiǎo", "Small / little", 1, "Shopping", 1, "这只小碗很可爱。", "Zhè zhī xiǎo wǎn hěn kě'ài.", "This small bowl is cute."),
        VocabularyItem("hong", "红", "hóng", "Red", 1, "Shopping", 1, "我喜欢红灯笼。", "Wǒ xǐhuan hóng dēnglong.", "I like red lanterns."),

        // 9. Money (8)
        VocabularyItem("qian", "钱", "qián", "Money", 1, "Money", 1, "我有五十块钱。", "Wǒ yǒu wǔshí kuài qián.", "I have fifty yuan."),
        VocabularyItem("duoshao_qian", "多少钱", "duōshao qián", "How much money?", 1, "Money", 1, "这个多少钱？", "Zhège duōshao qián?", "How much is this?"),
        VocabularyItem("kuai", "块", "kuài", "Yuan (colloquial unit)", 1, "Money", 1, "一共十五块。", "Yígòng shíwǔ kuài.", "Fifteen yuan in total."),
        VocabularyItem("gui", "贵", "guì", "Expensive", 1, "Money", 1, "这个有点贵。", "Zhège yǒudiǎn guì.", "This is a little expensive."),
        VocabularyItem("pianyi", "便宜", "piányi", "Cheap / affordable", 1, "Money", 1, "苹果很便宜。", "Píngguǒ hěn piányi.", "The apples are affordable."),
        VocabularyItem("yigong", "一共", "yígòng", "Altogether / in total", 1, "Money", 1, "一共多少钱？", "Yígòng duōshao qián?", "How much altogether?"),
        VocabularyItem("fuqian", "付钱", "fùqián", "To pay money", 1, "Money", 1, "在这里付钱。", "Zài zhèlǐ fùqián.", "Pay here."),
        VocabularyItem("duo", "多", "duō", "Many / much", 1, "Money", 1, "谢谢，你找多了。", "Xièxie, nǐ zhǎo duō le.", "Thanks, you gave me too much change."),

        // 10. Directions (9)
        VocabularyItem("nali", "哪里", "nǎlǐ", "Where?", 1, "Directions", 1, "饭馆在哪里？", "Fànguǎn zài nǎlǐ?", "Where is the restaurant?"),
        VocabularyItem("zheli", "这里", "zhèlǐ", "Here", 1, "Directions", 1, "我在这里等你。", "Wǒ zài zhèlǐ děng nǐ.", "I'm waiting for you here."),
        VocabularyItem("zuo", "左", "zuǒ", "Left", 1, "Directions", 1, "往左走。", "Wǎng zuǒ zǒu.", "Walk to the left."),
        VocabularyItem("you_dir", "右", "yòu", "Right", 1, "Directions", 1, "茶铺在右边。", "Chápù zài yòubiān.", "The tea shop is on the right."),
        VocabularyItem("qianmian", "前面", "qiánmiàn", "In front / ahead", 1, "Directions", 1, "学堂在前面。", "Xuétáng zài qiánmiàn.", "The training hall is ahead."),
        VocabularyItem("houmian", "后面", "hòumiàn", "Behind", 1, "Directions", 1, "古桥在后面。", "Gǔqiáo zài hòumiàn.", "The old bridge is behind."),
        VocabularyItem("dong", "东", "dōng", "East", 1, "Directions", 1, "饭馆在东边。", "Fànguǎn zài dōngbiān.", "The restaurant is on the east side."),
        VocabularyItem("xi", "西", "xī", "West", 1, "Directions", 1, "集市在西边。", "Jíshì zài xībiān.", "The market is on the west side."),
        VocabularyItem("bei", "北", "běi", "North", 1, "Directions", 1, "学堂在北边。", "Xuétáng zài běibiān.", "The training hall is on the north side."),

        // 11. Transportation (9)
        VocabularyItem("qu", "去", "qù", "To go", 1, "Transportation", 1, "我们去学堂吧。", "Wǒmen qù xuétáng ba.", "Let's go to the training hall."),
        VocabularyItem("lai", "来", "lái", "To come", 1, "Transportation", 1, "欢迎来清河村。", "Huānyíng lái Qīnghé Cūn.", "Welcome to Qinghe Village."),
        VocabularyItem("zou", "走", "zǒu", "To walk", 1, "Transportation", 1, "我们慢慢走。", "Wǒmen mànmàn zǒu.", "Let's walk slowly."),
        VocabularyItem("lu", "路", "lù", "Road / path", 1, "Transportation", 1, "这条路去玉城。", "Zhè tiáo lù qù Yùchéng.", "This road leads to Jade City."),
        VocabularyItem("che", "车", "chē", "Vehicle / cart", 1, "Transportation", 1, "去集市可以坐车。", "Qù jíshì kěyǐ zuò chē.", "You can take a cart to the market."),
        VocabularyItem("huoche", "火车", "huǒchē", "Train", 2, "Transportation", 3, "火车三点出发。", "Huǒchē sān diǎn chūfā.", "The train departs at three o'clock."),
        VocabularyItem("chuan", "船", "chuán", "Boat", 1, "Transportation", 2, "河上有小船。", "Hé shàng yǒu xiǎo chuán.", "There is a small boat on the river."),
        VocabularyItem("qiao", "桥", "qiáo", "Bridge", 1, "Transportation", 1, "过桥就到茶铺。", "Guò qiáo jiù dào chápù.", "Cross the bridge to reach the tea shop."),
        VocabularyItem("jin_near", "近", "jìn", "Near / close", 1, "Transportation", 1, "广场很近。", "Guǎngchǎng hěn jìn.", "The square is very close."),

        // 12. Daily Activities (9)
        VocabularyItem("xue", "学", "xué", "To learn / study", 1, "Daily Activities", 1, "我每天学中文。", "Wǒ měitiān xué Zhōngwén.", "I study Chinese every day."),
        VocabularyItem("xie", "写", "xiě", "To write", 1, "Daily Activities", 1, "请写“水”字。", "Qǐng xiě 'shuǐ' zì.", "Please write the character '水'."),
        VocabularyItem("du", "读", "dú", "To read aloud", 1, "Daily Activities", 1, "慢慢读一遍。", "Mànmàn dú yí biàn.", "Read aloud once slowly."),
        VocabularyItem("ting", "听", "tīng", "To listen", 1, "Daily Activities", 1, "请仔细听。", "Qǐng zǐxì tīng.", "Please listen carefully."),
        VocabularyItem("shuo", "说", "shuō", "To speak / say", 1, "Daily Activities", 1, "我会说一点中文。", "Wǒ huì shuō yìdiǎn Zhōngwén.", "I can speak a little Chinese."),
        VocabularyItem("kan", "看", "kàn", "To look / read", 1, "Daily Activities", 1, "我们看看灯笼。", "Wǒmen kànkan dēnglong.", "Let's look at the lanterns."),
        VocabularyItem("zuo_do", "做", "zuò", "To do / make", 1, "Daily Activities", 1, "你在做什么？", "Nǐ zài zuò shénme?", "What are you doing?"),
        VocabularyItem("xiuxi", "休息", "xiūxi", "To rest", 1, "Daily Activities", 1, "累了就休息一下。", "Lèi le jiù xiūxi yíxià.", "Rest a bit when you feel tired."),
        VocabularyItem("shu", "书", "shū", "Book", 1, "Daily Activities", 1, "这本书很有意思。", "Zhè běn shū hěn yǒuyìsi.", "This book is very interesting.")
    )
}
