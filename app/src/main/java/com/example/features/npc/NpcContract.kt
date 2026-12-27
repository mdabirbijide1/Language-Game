package com.example.features.npc

/**
 * Clean contract for Milestone 2 NPC & branching dialogue implementation.
 */
data class NpcIdentity(
    val id: String,
    val name: String,
    val zhName: String,
    val role: String,
    val locationId: String
)

interface NpcRepository {
    suspend fun getNpcsInLocation(locationId: String): List<NpcIdentity>
}
