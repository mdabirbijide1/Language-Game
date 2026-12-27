package com.example.features.world

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.player.CharacterRoster
import kotlin.math.min

/**
 * Interactive 2D top-down RPG Canvas for Qinghe Village (清河村).
 * Supports tap-to-step/move, directional D-pad, collision boundaries, camera centering on small viewports,
 * and visual markers for NPCs, clues, shops, practice desks, and area portals.
 * Uses crisp solid colors (no gradients).
 */
@Composable
fun InteractiveWorldCanvas(
    area: VillageAreaMap,
    playerX: Int,
    playerY: Int,
    characterId: String,
    discoveredClueIds: Set<String>,
    onMoveStep: (dx: Int, dy: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val playerOption = CharacterRoster.byId(characterId)
    val playerColor = Color(playerOption.primaryColorHex)
    val trimColor = Color(playerOption.trimColorHex)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF2B3829),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(area.id, playerX, playerY) {
                    detectTapGestures { tap ->
                        val tileSize = min(size.width.toFloat() / area.width, size.height.toFloat() / area.height)
                        val offsetX = (size.width - tileSize * area.width) / 2f
                        val offsetY = (size.height - tileSize * area.height) / 2f
                        val tx = ((tap.x - offsetX) / tileSize).toInt().coerceIn(0, area.width - 1)
                        val ty = ((tap.y - offsetY) / tileSize).toInt().coerceIn(0, area.height - 1)
                        val dxRaw = tx - playerX
                        val dyRaw = ty - playerY
                        if (dxRaw != 0 || dyRaw != 0) {
                            if (kotlin.math.abs(dxRaw) >= kotlin.math.abs(dyRaw)) {
                                onMoveStep(if (dxRaw > 0) 1 else -1, 0)
                            } else {
                                onMoveStep(0, if (dyRaw > 0) 1 else -1)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tileSize = min(size.width / area.width, size.height / area.height)
                val gridW = tileSize * area.width
                val gridH = tileSize * area.height
                val originX = (size.width - gridW) / 2f
                val originY = (size.height - gridH) / 2f

                // Draw tiles
                for (y in 0 until area.height) {
                    for (x in 0 until area.width) {
                        val left = originX + x * tileSize
                        val top = originY + y * tileSize
                        val tile = area.tileAt(x, y)
                        val fill = when (tile) {
                            TileType.GRASS -> if ((x + y) % 2 == 0) Color(0xFF7CA16C) else Color(0xFF739763)
                            TileType.STONE_PATH -> if ((x + y) % 2 == 0) Color(0xFFD9CDBA) else Color(0xFFD1C3AE)
                            TileType.WOOD_FLOOR -> if (y % 2 == 0) Color(0xFFC7A479) else Color(0xFFBE996D)
                            TileType.WATER -> if ((x + y) % 2 == 0) Color(0xFF4F899B) else Color(0xFF477E90)
                            TileType.WALL -> Color(0xFF6B5D51)
                            TileType.ROOF -> Color(0xFF46525C)
                            TileType.TREE -> Color(0xFF6E9260)
                            TileType.STALL -> Color(0xFF965A38)
                            TileType.BRIDGE -> Color(0xFFA97B4F)
                        }
                        drawRect(color = fill, topLeft = Offset(left, top), size = Size(tileSize + 0.5f, tileSize + 0.5f))

                        // Subtle architectural details
                        when (tile) {
                            TileType.TREE -> {
                                drawCircle(
                                    color = Color(0xFF3E6942),
                                    radius = tileSize * 0.36f,
                                    center = Offset(left + tileSize / 2f, top + tileSize * 0.48f)
                                )
                                drawCircle(
                                    color = Color(0xFF4F7D50),
                                    radius = tileSize * 0.24f,
                                    center = Offset(left + tileSize * 0.44f, top + tileSize * 0.40f)
                                )
                            }
                            TileType.STALL -> {
                                drawRect(
                                    color = Color(0xFFB4332D),
                                    topLeft = Offset(left + tileSize * 0.08f, top + tileSize * 0.1f),
                                    size = Size(tileSize * 0.84f, tileSize * 0.34f)
                                )
                            }
                            TileType.ROOF -> {
                                drawLine(
                                    color = Color(0xFF313B44),
                                    start = Offset(left, top + tileSize * 0.5f),
                                    end = Offset(left + tileSize, top + tileSize * 0.5f),
                                    strokeWidth = 2f
                                )
                            }
                            TileType.BRIDGE -> {
                                drawLine(
                                    color = Color(0xFF6C4A2C),
                                    start = Offset(left + tileSize * 0.1f, top),
                                    end = Offset(left + tileSize * 0.1f, top + tileSize),
                                    strokeWidth = 3f
                                )
                                drawLine(
                                    color = Color(0xFF6C4A2C),
                                    start = Offset(left + tileSize * 0.9f, top),
                                    end = Offset(left + tileSize * 0.9f, top + tileSize),
                                    strokeWidth = 3f
                                )
                            }
                            TileType.WATER -> {
                                drawLine(
                                    color = Color(0xFF7CB4C4),
                                    start = Offset(left + tileSize * 0.2f, top + tileSize * 0.45f),
                                    end = Offset(left + tileSize * 0.7f, top + tileSize * 0.45f),
                                    strokeWidth = 2f
                                )
                            }
                            else -> Unit
                        }
                    }
                }

                // Draw interactables
                area.interactables.forEach { item ->
                    val cx = originX + (item.x + 0.5f) * tileSize
                    val cy = originY + (item.y + 0.5f) * tileSize
                    when (item.kind) {
                        InteractableKind.NPC -> {
                            drawCircle(Color(0xFF2B2118), tileSize * 0.34f, Offset(cx, cy + tileSize * 0.08f))
                            drawCircle(
                                color = when (item.targetId) {
                                    "lin_xia" -> Color(0xFF2A7B5F)
                                    "master_chen" -> Color(0xFF8C5327)
                                    else -> Color(0xFFB4332D)
                                },
                                radius = tileSize * 0.28f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(Color(0xFFF3DEC1), tileSize * 0.16f, Offset(cx, cy - tileSize * 0.14f))
                            // Golden chat indicator dot
                            drawCircle(Color(0xFFE5BD62), tileSize * 0.10f, Offset(cx + tileSize * 0.24f, cy - tileSize * 0.26f))
                        }
                        InteractableKind.PORTAL -> {
                            drawRoundRect(
                                color = Color(0xFF2A7B5F),
                                topLeft = Offset(cx - tileSize * 0.28f, cy - tileSize * 0.28f),
                                size = Size(tileSize * 0.56f, tileSize * 0.56f),
                                cornerRadius = CornerRadius(8f, 8f),
                                style = Stroke(width = 3.5f)
                            )
                            drawCircle(Color(0xFFE5BD62), tileSize * 0.12f, Offset(cx, cy))
                        }
                        InteractableKind.CLUE -> {
                            val discovered = item.targetId in discoveredClueIds
                            drawCircle(
                                color = if (discovered) Color(0xFF6B8A7A) else Color(0xFFB8821B),
                                radius = tileSize * 0.22f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color(0xFFFAF5EB),
                                radius = tileSize * 0.10f,
                                center = Offset(cx, cy)
                            )
                        }
                        InteractableKind.SHOP -> {
                            drawRoundRect(
                                color = Color(0xFFB4332D),
                                topLeft = Offset(cx - tileSize * 0.24f, cy - tileSize * 0.20f),
                                size = Size(tileSize * 0.48f, tileSize * 0.40f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawCircle(Color(0xFFE5BD62), tileSize * 0.08f, Offset(cx, cy))
                        }
                        InteractableKind.PRACTICE_DESK -> {
                            drawRoundRect(
                                color = Color(0xFF2F4D68),
                                topLeft = Offset(cx - tileSize * 0.26f, cy - tileSize * 0.18f),
                                size = Size(tileSize * 0.52f, tileSize * 0.36f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        InteractableKind.ROAD_SIGN -> {
                            drawRect(
                                color = Color(0xFF6C4A2C),
                                topLeft = Offset(cx - tileSize * 0.08f, cy - tileSize * 0.1f),
                                size = Size(tileSize * 0.16f, tileSize * 0.38f)
                            )
                            drawRect(
                                color = Color(0xFFFAF5EB),
                                topLeft = Offset(cx - tileSize * 0.26f, cy - tileSize * 0.28f),
                                size = Size(tileSize * 0.52f, tileSize * 0.24f)
                            )
                        }
                    }
                }

                // Draw player
                val px = originX + (playerX + 0.5f) * tileSize
                val py = originY + (playerY + 0.5f) * tileSize
                drawCircle(Color(0x33000000), tileSize * 0.32f, Offset(px, py + tileSize * 0.22f))
                drawCircle(Color.White, tileSize * 0.34f, Offset(px, py))
                drawCircle(playerColor, tileSize * 0.29f, Offset(px, py))
                drawCircle(trimColor, tileSize * 0.15f, Offset(px, py - tileSize * 0.12f))
                drawCircle(Color(0xFF3A2D24), tileSize * 0.08f, Offset(px, py - tileSize * 0.19f))
            }

            // Area badge overlay (top left)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC241C16))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = area.zhName,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFE5BD62),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = area.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFAF5EB)
                    )
                }
            }
        }
    }
}

@Composable
fun MovementDPad(
    onMove: (dx: Int, dy: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        FilledTonalIconButton(
            onClick = { onMove(0, -1) },
            modifier = Modifier
                .size(48.dp)
                .testTag("dpad_up")
        ) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move north")
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalIconButton(
                onClick = { onMove(-1, 0) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dpad_left")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Move west")
            }
            FilledTonalIconButton(
                onClick = { onMove(0, 1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dpad_down")
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move south")
            }
            FilledTonalIconButton(
                onClick = { onMove(1, 0) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("dpad_right")
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Move east")
            }
        }
    }
}
