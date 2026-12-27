package com.example.features.world

import kotlinx.coroutines.flow.Flow

data class PersistentWorldState(
    val playerId: String,
    val currentLocationId: String,
    val playerX: Int,
    val playerY: Int,
    val unlockedLocationsCsv: String,
    val collectedObjectIdsCsv: String,
    val updatedAtMillis: Long
) {
    val unlockedLocations: Set<String>
        get() = unlockedLocationsCsv.split(",").filter { it.isNotBlank() }.toSet()

    val collectedObjectIds: Set<String>
        get() = collectedObjectIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
}

data class DialogueHistoryRecord(
    val playerId: String,
    val treeId: String,
    val currentNodeId: String,
    val completed: Boolean,
    val updatedAtMillis: Long
)

interface WorldStateRepository {
    fun observeWorldState(playerId: String): Flow<PersistentWorldState?>
    suspend fun getWorldStateOnce(playerId: String): PersistentWorldState?
    suspend fun upsertWorldState(state: PersistentWorldState)
    fun observeDialogueHistory(playerId: String): Flow<List<DialogueHistoryRecord>>
    suspend fun upsertDialogueHistory(record: DialogueHistoryRecord)
}
