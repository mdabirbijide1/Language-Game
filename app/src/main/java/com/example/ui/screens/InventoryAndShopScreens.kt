package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.util.TextDisplayFormatter
import com.example.features.inventory.ItemCatalog
import com.example.features.inventory.ShopCatalog
import com.example.ui.viewmodel.FoundationUiState

@Composable
fun InventoryTab(
    state: FoundationUiState,
    onUseItem: (String) -> Unit,
    onOpenShop: (String) -> Unit
) {
    val coins = state.activeProfile?.coins ?: 0
    val policy = remember(state.settings, state.languageMasteryPercent) {
        TextDisplayFormatter.resolvePolicy(state.settings, state.languageMasteryPercent)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Satchel · 背包", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(" $coins coins", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onOpenShop("shop_market") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_market_shop")
                ) {
                    Text("Market Shop")
                }
                OutlinedButton(
                    onClick = { onOpenShop("shop_restaurant") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_restaurant_shop")
                ) {
                    Text("Noodle House")
                }
            }
        }

        if (state.inventory.isEmpty()) {
            item {
                Text("Your satchel is empty. Visit Qinghe Market or complete quests to gather items.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(state.inventory, key = { it.itemId }) { owned ->
                val def = ItemCatalog.byId(owned.itemId) ?: return@items
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                def.badgeGlyph,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.padding(start = 10.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${def.name} · ${def.zhName} (×${owned.quantity})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (policy.showPinyin) {
                                Text(TextDisplayFormatter.formatPinyin(def.pinyin, policy.showToneMarks), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (def.isConsumable) {
                            Spacer(Modifier.padding(start = 8.dp))
                            Button(
                                onClick = { onUseItem(def.itemId) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("use_${def.itemId}")
                            ) {
                                Text("Use")
                            }
                        }
                    }
                }
            }
        }

        if (state.shopTransactions.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text("Recent Purchases · 交易记录", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            items(state.shopTransactions.take(5), key = { it.transactionId }) { tx ->
                val def = ItemCatalog.byId(tx.itemId)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${def?.name ?: tx.itemId} ×${tx.quantity}", style = MaterialTheme.typography.bodySmall)
                    Text("-${tx.coinsSpent} coins", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun ShopScreen(
    shopId: String,
    state: FoundationUiState,
    onBuyItem: (shopId: String, itemId: String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    val shop = ShopCatalog.byId(shopId) ?: ShopCatalog.shops.first()
    val coins = state.activeProfile?.coins ?: 0
    val policy = remember(state.settings, state.languageMasteryPercent) {
        TextDisplayFormatter.resolvePolicy(state.settings, state.languageMasteryPercent)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(shop.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(shop.zhTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Text("$coins coins", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(shop.greetingZh, style = MaterialTheme.typography.titleMedium)
                        if (policy.showPinyin) {
                            Text(TextDisplayFormatter.formatPinyin(shop.greetingPinyin, policy.showToneMarks), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (policy.showEnglish) {
                            Text(shop.greetingEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { onSpeak(shop.greetingZh) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to shop greeting")
                    }
                }
            }
        }

        items(shop.offers, key = { it.itemId }) { offer ->
            val def = ItemCatalog.byId(offer.itemId) ?: return@items
            val canAfford = coins >= offer.price
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${def.name} (${def.zhName})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Phrase: ${offer.promptZh}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            if (policy.showPinyin) {
                                Text(TextDisplayFormatter.formatPinyin(offer.promptPinyin, policy.showToneMarks), style = MaterialTheme.typography.labelSmall)
                            }
                            if (policy.showEnglish) {
                                Text(offer.promptEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onSpeak(offer.promptZh) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak phrase")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${offer.price} coins", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        Button(
                            onClick = { onBuyItem(shop.shopId, offer.itemId) },
                            enabled = canAfford,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("buy_${offer.itemId}")
                        ) {
                            Text(if (canAfford) "Buy" else "Need Coins")
                        }
                    }
                }
            }
        }
    }
}
