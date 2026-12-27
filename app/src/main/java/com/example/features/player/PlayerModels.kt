package com.example.features.player

import kotlinx.coroutines.flow.Flow

data class CharacterOption(
    val id: String,
    val title: String,
    val zhTitle: String,
    val roleDescription: String,
    val hanziBadge: String,
    val primaryColorHex: Long,
    val trimColorHex: Long
)

data class PlayerProfile(
    val playerId: String,
    val playerName: String,
    val characterId: String,
    val level: Int,
    val experience: Int,
    val coins: Int,
    val currentLocation: String,
    val createdAtMillis: Long
)

object CharacterRoster {
    val options: List<CharacterOption> = listOf(
        CharacterOption(
            id = "jade_scout",
            title = "Jade Scout",
            zhTitle = "翡翠行者",
            roleDescription = "Agile traveler attuned to mountain paths and village lore.",
            hanziBadge = "旅",
            primaryColorHex = 0xFF2A7B5F,
            trimColorHex = 0xFFF5EFE6
        ),
        CharacterOption(
            id = "lantern_scholar",
            title = "Lantern Scholar",
            zhTitle = "灯笼书生",
            roleDescription = "Curious reader skilled with scrolls, idioms, and etiquette.",
            hanziBadge = "文",
            primaryColorHex = 0xFFB4332D,
            trimColorHex = 0xFFE5BD62
        ),
        CharacterOption(
            id = "river_nomad",
            title = "River Nomad",
            zhTitle = "清河游侠",
            roleDescription = "Warm diplomat who learns quickly through lively conversation.",
            hanziBadge = "行",
            primaryColorHex = 0xFF2F4D68,
            trimColorHex = 0xFFD9C7A3
        )
    )

    fun byId(id: String): CharacterOption = options.find { it.id == id } ?: options.first()
}

interface PlayerRepository {
    fun observeActiveProfile(): Flow<PlayerProfile?>
    fun observeAllProfiles(): Flow<List<PlayerProfile>>
    fun observeProfileById(playerId: String): Flow<PlayerProfile?>
    suspend fun getActiveProfile(): PlayerProfile?
    suspend fun getProfileById(playerId: String): PlayerProfile?
    suspend fun createNewPlayer(name: String, characterId: String): PlayerProfile
    suspend fun updateProfile(profile: PlayerProfile)
}
