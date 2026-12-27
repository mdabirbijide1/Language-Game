package com.example.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Central migration registry for Mandarin Adventure's Room database.
 * Preserves all existing player profiles, saves, vocabulary, learning records, and quests.
 */
object DatabaseMigrations {

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `npc_memories` (
                    `playerId` TEXT NOT NULL,
                    `npcId` TEXT NOT NULL,
                    `trustScore` INTEGER NOT NULL,
                    `rememberedTagsCsv` TEXT NOT NULL,
                    `completedMomentIdsCsv` TEXT NOT NULL,
                    `lastMeaningfulInteractionMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `npcId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_npc_memories_playerId` ON `npc_memories` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `skill_mastery` (
                    `playerId` TEXT NOT NULL,
                    `dimension` TEXT NOT NULL,
                    `score` INTEGER NOT NULL,
                    `totalAttempts` INTEGER NOT NULL,
                    `successfulAttempts` INTEGER NOT NULL,
                    `recentStruggles` INTEGER NOT NULL,
                    `tier` TEXT NOT NULL,
                    PRIMARY KEY(`playerId`, `dimension`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_skill_mastery_playerId` ON `skill_mastery` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `discovery_clues` (
                    `playerId` TEXT NOT NULL,
                    `clueId` TEXT NOT NULL,
                    `discoveredAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `clueId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_discovery_clues_playerId` ON `discovery_clues` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `wellbeing_feedback` (
                    `id` TEXT NOT NULL,
                    `playerId` TEXT NOT NULL,
                    `satisfactionRating` INTEGER NOT NULL,
                    `difficultyFeeling` TEXT NOT NULL,
                    `optionalNote` TEXT NOT NULL,
                    `recordedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_wellbeing_feedback_playerId` ON `wellbeing_feedback` (`playerId`)")
        }
    }

    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `inventory_items` (
                    `playerId` TEXT NOT NULL,
                    `itemId` TEXT NOT NULL,
                    `quantity` INTEGER NOT NULL,
                    `updatedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `itemId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_items_playerId` ON `inventory_items` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `shop_transactions` (
                    `transactionId` TEXT NOT NULL,
                    `playerId` TEXT NOT NULL,
                    `itemId` TEXT NOT NULL,
                    `quantity` INTEGER NOT NULL,
                    `coinsSpent` INTEGER NOT NULL,
                    `createdAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`transactionId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_shop_transactions_playerId` ON `shop_transactions` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `character_writing_progress` (
                    `playerId` TEXT NOT NULL,
                    `hanzi` TEXT NOT NULL,
                    `strokePracticeCount` INTEGER NOT NULL,
                    `bestAccuracyPercent` INTEGER NOT NULL,
                    `mastered` INTEGER NOT NULL,
                    `lastPracticedMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `hanzi`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_character_writing_progress_playerId` ON `character_writing_progress` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `grammar_lesson_progress` (
                    `playerId` TEXT NOT NULL,
                    `lessonId` TEXT NOT NULL,
                    `completed` INTEGER NOT NULL,
                    `practiceAttempts` INTEGER NOT NULL,
                    `completedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `lessonId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_grammar_lesson_progress_playerId` ON `grammar_lesson_progress` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `dialogue_history` (
                    `playerId` TEXT NOT NULL,
                    `treeId` TEXT NOT NULL,
                    `currentNodeId` TEXT NOT NULL,
                    `completed` INTEGER NOT NULL,
                    `updatedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `treeId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_dialogue_history_playerId` ON `dialogue_history` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `world_state` (
                    `playerId` TEXT NOT NULL,
                    `currentLocationId` TEXT NOT NULL,
                    `playerX` INTEGER NOT NULL,
                    `playerY` INTEGER NOT NULL,
                    `unlockedLocationsCsv` TEXT NOT NULL,
                    `collectedObjectIdsCsv` TEXT NOT NULL,
                    `updatedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_world_state_playerId` ON `world_state` (`playerId`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `achievements` (
                    `playerId` TEXT NOT NULL,
                    `achievementId` TEXT NOT NULL,
                    `unlockedAtMillis` INTEGER NOT NULL,
                    PRIMARY KEY(`playerId`, `achievementId`),
                    FOREIGN KEY(`playerId`) REFERENCES `player_profiles`(`playerId`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_achievements_playerId` ON `achievements` (`playerId`)")
        }
    }

    val ALL: Array<Migration> = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3
    )
}
