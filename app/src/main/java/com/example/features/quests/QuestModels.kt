package com.example.features.quests

import kotlinx.coroutines.flow.Flow

enum class QuestStatus {
    LOCKED,
    AVAILABLE,
    ACTIVE,
    COMPLETED
}

data class QuestProgress(
    val questId: String,
    val playerId: String,
    val title: String,
    val titleZh: String,
    val category: String,
    val status: QuestStatus,
    val currentStep: Int,
    val targetSteps: Int,
    val updatedAtMillis: Long
)

data class QuestRewardGrantResult(
    val granted: Boolean,
    val newLevel: Int = 1,
    val leveledUp: Boolean = false
)

interface QuestRepository {
    fun observeQuests(playerId: String): Flow<List<QuestProgress>>
    suspend fun getQuestOnce(playerId: String, questId: String): QuestProgress?
    suspend fun upsertQuest(quest: QuestProgress)
    suspend fun seedInitialQuests(playerId: String)
    suspend fun completeQuestOnce(
        playerId: String,
        questId: String,
        xpReward: Int,
        coinReward: Int,
        unlockQuestIds: List<String> = emptyList(),
        rewardItemId: String? = null,
        rewardItemQty: Int = 1
    ): QuestRewardGrantResult
}
