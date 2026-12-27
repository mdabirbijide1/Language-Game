package com.example.data.repository

import com.example.data.local.db.DiscoveryClueEntity
import com.example.data.local.db.NpcMemoryDao
import com.example.data.local.db.NpcMemoryEntity
import com.example.data.local.db.PsychologyDao
import com.example.data.local.db.SkillMasteryEntity
import com.example.data.local.db.WellbeingFeedbackEntity
import com.example.features.npc.EmotionalNpcRepository
import com.example.features.npc.NpcMemoryState
import com.example.features.psychology.AdaptiveDifficultyEngine
import com.example.features.psychology.AdaptiveTier
import com.example.features.psychology.SkillDimension
import com.example.features.psychology.SkillMasteryState
import com.example.features.psychology.WellbeingCheckIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

interface PsychologyRepository {
    fun observeSkills(playerId: String): Flow<Map<SkillDimension, SkillMasteryState>>
    fun observeDiscoveredClueIds(playerId: String): Flow<Set<String>>
    fun observeCheckIns(playerId: String): Flow<List<WellbeingCheckIn>>
    suspend fun recordSkillAttempt(
        playerId: String,
        dimension: SkillDimension,
        succeeded: Boolean,
        independentUsage: Boolean = false
    ): SkillMasteryState
    suspend fun markClueDiscovered(playerId: String, clueId: String)
    suspend fun submitWellbeingCheckIn(
        playerId: String,
        satisfactionRating: Int,
        difficultyFeeling: String,
        optionalNote: String
    )
}

class RoomEmotionalNpcRepository(
    private val dao: NpcMemoryDao
) : EmotionalNpcRepository {

    override fun observeMemories(playerId: String): Flow<List<NpcMemoryState>> =
        dao.observeForPlayer(playerId).map { rows ->
            rows.map {
                NpcMemoryState(
                    npcId = it.npcId,
                    playerId = it.playerId,
                    trustScore = it.trustScore,
                    rememberedTagsCsv = it.rememberedTagsCsv,
                    completedMomentIdsCsv = it.completedMomentIdsCsv,
                    lastMeaningfulInteractionMillis = it.lastMeaningfulInteractionMillis
                )
            }
        }

    /**
     * Prevents relationship grinding via repetitive clicks:
     * Trust score increases ONLY the first time a meaningful moment is completed.
     */
    override suspend fun recordMeaningfulChoice(
        playerId: String,
        npcId: String,
        momentId: String,
        trustDelta: Int,
        memoryTag: String?
    ): Boolean {
        val current = dao.getOne(playerId, npcId) ?: NpcMemoryEntity(playerId = playerId, npcId = npcId)
        val completed = current.completedMomentIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val tags = current.rememberedTagsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val isNewMilestone = momentId !in completed && trustDelta > 0

        if (trustDelta > 0 && isNewMilestone) {
            completed.add(momentId)
        }
        if (!memoryTag.isNullOrBlank()) {
            tags.add(memoryTag)
        }

        dao.upsert(
            current.copy(
                trustScore = if (isNewMilestone) (current.trustScore + trustDelta).coerceAtMost(100) else current.trustScore,
                rememberedTagsCsv = tags.joinToString(","),
                completedMomentIdsCsv = completed.joinToString(","),
                lastMeaningfulInteractionMillis = System.currentTimeMillis()
            )
        )
        return isNewMilestone
    }
}

class RoomPsychologyRepository(
    private val dao: PsychologyDao,
    private val engine: AdaptiveDifficultyEngine
) : PsychologyRepository {

    override fun observeSkills(playerId: String): Flow<Map<SkillDimension, SkillMasteryState>> =
        dao.observeSkills(playerId).map { list ->
            val stored = list.associateBy { it.dimension }
            SkillDimension.entries.associateWith { dim ->
                val entity = stored[dim.name]
                if (entity == null) {
                    SkillMasteryState(dimension = dim)
                } else {
                    SkillMasteryState(
                        dimension = dim,
                        score = entity.score,
                        totalAttempts = entity.totalAttempts,
                        successfulAttempts = entity.successfulAttempts,
                        recentStruggles = entity.recentStruggles,
                        tier = AdaptiveTier.entries.find { it.name == entity.tier } ?: AdaptiveTier.SUPPORTIVE
                    )
                }
            }
        }

    override fun observeDiscoveredClueIds(playerId: String): Flow<Set<String>> =
        dao.observeClues(playerId).map { rows -> rows.map { it.clueId }.toSet() }

    override fun observeCheckIns(playerId: String): Flow<List<WellbeingCheckIn>> =
        dao.observeCheckIns(playerId).map { rows ->
            rows.map {
                WellbeingCheckIn(
                    id = it.id,
                    playerId = it.playerId,
                    satisfactionRating = it.satisfactionRating,
                    difficultyFeeling = it.difficultyFeeling,
                    optionalNote = it.optionalNote,
                    recordedAtMillis = it.recordedAtMillis
                )
            }
        }

    override suspend fun recordSkillAttempt(
        playerId: String,
        dimension: SkillDimension,
        succeeded: Boolean,
        independentUsage: Boolean
    ): SkillMasteryState {
        val currentEntity = dao.getSkill(playerId, dimension.name)
        val currentState = if (currentEntity == null) {
            SkillMasteryState(dimension = dimension)
        } else {
            SkillMasteryState(
                dimension = dimension,
                score = currentEntity.score,
                totalAttempts = currentEntity.totalAttempts,
                successfulAttempts = currentEntity.successfulAttempts,
                recentStruggles = currentEntity.recentStruggles,
                tier = AdaptiveTier.entries.find { it.name == currentEntity.tier } ?: AdaptiveTier.SUPPORTIVE
            )
        }
        val updated = engine.updateSkill(currentState, succeeded, independentUsage)
        dao.upsertSkill(
            SkillMasteryEntity(
                playerId = playerId,
                dimension = dimension.name,
                score = updated.score,
                totalAttempts = updated.totalAttempts,
                successfulAttempts = updated.successfulAttempts,
                recentStruggles = updated.recentStruggles,
                tier = updated.tier.name
            )
        )
        return updated
    }

    override suspend fun markClueDiscovered(playerId: String, clueId: String) {
        dao.insertClue(
            DiscoveryClueEntity(
                playerId = playerId,
                clueId = clueId,
                discoveredAtMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun submitWellbeingCheckIn(
        playerId: String,
        satisfactionRating: Int,
        difficultyFeeling: String,
        optionalNote: String
    ) {
        dao.insertCheckIn(
            WellbeingFeedbackEntity(
                id = UUID.randomUUID().toString(),
                playerId = playerId,
                satisfactionRating = satisfactionRating.coerceIn(1, 5),
                difficultyFeeling = difficultyFeeling,
                optionalNote = optionalNote.trim().take(200),
                recordedAtMillis = System.currentTimeMillis()
            )
        )
    }
}
