package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.events.GameDomainEvent
import com.example.features.audio.AndroidAudioController
import com.example.features.inventory.EconomyRepository
import com.example.features.inventory.ItemCatalog
import com.example.features.inventory.PurchaseResult
import kotlinx.coroutines.launch

/**
 * Focused ViewModel for inventory actions and transactional shop purchases.
 */
class EconomyViewModel(
    private val economyRepository: EconomyRepository,
    private val audioController: AndroidAudioController
) : ViewModel() {

    fun buyItem(
        playerId: String,
        shopId: String,
        itemId: String,
        onMessage: (String) -> Unit,
        onEvent: (GameDomainEvent) -> Unit
    ) {
        viewModelScope.launch {
            when (val result = economyRepository.purchaseItem(playerId, itemId, 1)) {
                is PurchaseResult.Success -> {
                    audioController.playSfx(positive = true)
                    economyRepository.unlockAchievement(playerId, "ach_first_purchase")
                    onMessage("Purchased ${result.item.name} (${result.item.zhName}). Coins left: ${result.remainingCoins}.")
                    onEvent(GameDomainEvent.ItemPurchased(itemId, 1, result.item.buyPrice, shopId))
                }
                is PurchaseResult.InsufficientFunds -> {
                    audioController.playSfx(positive = false)
                    onMessage("Need ${result.needed} coins (you have ${result.current}). Complete quests to earn more!")
                }
                is PurchaseResult.InvalidItem -> {
                    onMessage("This item cannot be purchased here.")
                }
            }
        }
    }

    fun useItem(
        playerId: String,
        itemId: String,
        onMessage: (String) -> Unit
    ) {
        val def = ItemCatalog.byId(itemId) ?: return
        if (!def.isConsumable) {
            onMessage("${def.name} (${def.zhName}) is kept safely in your satchel.")
            return
        }
        viewModelScope.launch {
            val consumed = economyRepository.consumeItem(playerId, itemId)
            if (consumed) {
                audioController.playSfx(positive = true)
                onMessage("Enjoyed ${def.name} (${def.zhName})! Ready to keep exploring.")
            }
        }
    }
}
