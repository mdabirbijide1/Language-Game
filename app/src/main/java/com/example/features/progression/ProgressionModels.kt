package com.example.features.progression

import kotlinx.coroutines.flow.Flow

data class PlayerProgress(
    val playerId: String,
    val currentChapter: Int,
    val unlockedLocationsCsv: String,
    val totalPlayTimeSeconds: Long,
    val questsCompletedCount: Int,
    val vocabMasteredCount: Int,
    val lastUpdatedMillis: Long
)

data class GameSave(
    val saveId: String,
    val playerId: String,
    val slotName: String,
    val locationId: String,
    val positionX: Float,
    val positionY: Float,
    val snapshotVersion: Int,
    val savedAtMillis: Long
)

interface ProgressionRepository {
    fun observeLatestSave(): Flow<GameSave?>
    fun observeSaveForPlayer(playerId: String): Flow<GameSave?>
    fun observeProgress(playerId: String): Flow<PlayerProgress?>
    suspend fun hasSavedGame(): Boolean
    suspend fun getLatestSave(): GameSave?
    suspend fun getSaveForPlayer(playerId: String): GameSave?
    suspend fun saveGameSnapshot(save: GameSave)
    suspend fun upsertProgress(progress: PlayerProgress)
}
