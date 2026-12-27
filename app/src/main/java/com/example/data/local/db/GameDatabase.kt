package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        PlayerProgressEntity::class,
        GameSaveEntity::class,
        VocabularyEntity::class,
        LearningRecordEntity::class,
        QuestProgressEntity::class,
        NpcMemoryEntity::class,
        SkillMasteryEntity::class,
        DiscoveryClueEntity::class,
        WellbeingFeedbackEntity::class,
        InventoryItemEntity::class,
        ShopTransactionEntity::class,
        CharacterWritingEntity::class,
        GrammarLessonProgressEntity::class,
        DialogueHistoryEntity::class,
        WorldStateEntity::class,
        AchievementEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun progressionDao(): ProgressionDao
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun learningDao(): LearningDao
    abstract fun questDao(): QuestDao
    abstract fun npcMemoryDao(): NpcMemoryDao
    abstract fun psychologyDao(): PsychologyDao
    abstract fun profileQueryDao(): ProfileQueryDao
    abstract fun economyDao(): EconomyDao
    abstract fun worldStateDao(): WorldStateDao
    abstract fun literacyDao(): LiteracyDao

    companion object {
        const val DATABASE_NAME = "mandarin_adventure_v1.db"

        @Volatile
        private var instance: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(*DatabaseMigrations.ALL)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
