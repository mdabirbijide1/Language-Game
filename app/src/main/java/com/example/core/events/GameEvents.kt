package com.example.core.events

/**
 * Loosely coupled domain events connecting Language, World, NPC, Quest, Inventory, and Progression
 * without forcing one feature to import another feature's internal logic.
 */
sealed class GameDomainEvent {
    data class ConversationCompleted(
        val npcId: String,
        val treeId: String,
        val correctTurns: Int
    ) : GameDomainEvent()

    data class ClueRead(val clueId: String, val locationId: String) : GameDomainEvent()
    data class LocationEntered(val locationId: String) : GameDomainEvent()
    data class ItemPurchased(val itemId: String, val quantity: Int, val totalCost: Int, val shopId: String = "") : GameDomainEvent()
    data class ItemDelivered(val itemId: String, val npcId: String) : GameDomainEvent()
    data class DialogueChoiceRecorded(val npcId: String, val questEventId: String) : GameDomainEvent()
    data class VocabPracticed(val vocabId: String, val skill: String, val succeeded: Boolean) : GameDomainEvent()
    data class CharacterWritten(val hanzi: String, val accuracyPercent: Int) : GameDomainEvent()
    data class ListeningPassed(val challengeId: String) : GameDomainEvent()
    data class SpeakingAttempted(val phraseZh: String, val matched: Boolean) : GameDomainEvent()
    data class ReadingPassed(val passageId: String) : GameDomainEvent()
    data class GrammarCompleted(val lessonId: String) : GameDomainEvent()
}
