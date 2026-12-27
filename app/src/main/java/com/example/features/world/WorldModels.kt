package com.example.features.world

data class WorldRegionSummary(
    val id: String,
    val name: String,
    val zhName: String,
    val chapter: Int,
    val description: String,
    val unlockRequirement: String,
    val playableNow: Boolean
)

object WorldCatalog {
    val regions: List<WorldRegionSummary> = listOf(
        WorldRegionSummary(
            id = "qinghe_village",
            name = "Qinghe Village",
            zhName = "清河村",
            chapter = 1,
            description = "A serene riverside village with 5 connected areas: Square, Market, Noodle House, Residential Lane, and Training Hall.",
            unlockRequirement = "Unlocked",
            playableNow = true
        ),
        WorldRegionSummary(
            id = "lantern_market",
            name = "Lantern Market",
            zhName = "灯笼集市",
            chapter = 2,
            description = "Bustling night market stalls for bargaining, food, and Lantern Scroll clues.",
            unlockRequirement = "Earn Lantern Market Token (Chapter 1 finale)",
            playableNow = false
        ),
        WorldRegionSummary(
            id = "jade_city",
            name = "Jade City",
            zhName = "玉城",
            chapter = 3,
            description = "Grand city avenues for directions, time expressions, and travel dialogues.",
            unlockRequirement = "Complete Chapter 2: Lantern Market",
            playableNow = false
        ),
        WorldRegionSummary(
            id = "bamboo_trail",
            name = "Bamboo Trail",
            zhName = "竹林小径",
            chapter = 4,
            description = "Quiet mountain path with nature idioms and traveler puzzles.",
            unlockRequirement = "Complete Chapter 3: Jade City",
            playableNow = false
        ),
        WorldRegionSummary(
            id = "cloud_peak_temple",
            name = "Cloud Peak Temple",
            zhName = "云峰寺",
            chapter = 5,
            description = "Ancient summit sanctuary where Master Chen trained forty years ago.",
            unlockRequirement = "Complete Chapter 4: Bamboo Trail",
            playableNow = false
        )
    )
}
