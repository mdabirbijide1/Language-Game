package com.example.features.inventory

/**
 * Clean contract for collectibles, vocabulary cards, and shop items scheduled for Milestone 2.
 */
data class InventoryItem(
    val itemId: String,
    val name: String,
    val zhName: String,
    val category: String,
    val quantity: Int
)

interface InventoryRepository {
    suspend fun getInventoryItems(playerId: String): List<InventoryItem>
}
