package com.example.features.world

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.features.player.CharacterOption
import com.example.ui.theme.TileBamboo
import com.example.ui.theme.TileBlossom
import com.example.ui.theme.TileBridge
import com.example.ui.theme.TileGrass
import com.example.ui.theme.TileGrassAlt
import com.example.ui.theme.TilePath
import com.example.ui.theme.TileRoof
import com.example.ui.theme.TileRoofJade
import com.example.ui.theme.TileWall
import com.example.ui.theme.TileWater

/**
 * Milestone 1 2D Compose Canvas foundation renderer previewing Qingxi Village (青溪村)
 * and the player's selected traveler sprite. Ready to become interactive in Milestone 2.
 */
@Composable
fun VillagePreviewCanvas(
    character: CharacterOption,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .testTag("village_preview_canvas")
            .semantics { contentDescription = "2D preview map of Qingxi Village with ${character.title}" },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Canvas(modifier = Modifier.fillMaxWidth()) {
            val w = size.width
            val h = size.height

            // Soft daylight sky band + distant misty mountain silhouettes (solid layered tones, no gradients)
            drawRect(Color(0xFFCCE3DF), Offset.Zero, Size(w, h * 0.42f))
            val farMountain = Path().apply {
                moveTo(0f, h * 0.42f)
                lineTo(w * 0.18f, h * 0.18f)
                lineTo(w * 0.36f, h * 0.34f)
                lineTo(w * 0.56f, h * 0.12f)
                lineTo(w * 0.78f, h * 0.30f)
                lineTo(w, h * 0.16f)
                lineTo(w, h * 0.42f)
                close()
            }
            drawPath(farMountain, Color(0xFF91B6AC))

            // Rolling village meadow
            drawRect(TileGrass, Offset(0f, h * 0.38f), Size(w, h * 0.62f))
            drawRect(TileGrassAlt, Offset(0f, h * 0.54f), Size(w, h * 0.46f))

            // Serene Qingxi river across lower middle
            drawRect(TileWater, Offset(0f, h * 0.61f), Size(w, h * 0.17f))
            drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.08f, h * 0.67f), Offset(w * 0.28f, h * 0.67f), 2.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.70f, h * 0.72f), Offset(w * 0.90f, h * 0.72f), 2.dp.toPx())

            // Stone path leading to wooden arch bridge
            drawRect(TilePath, Offset(w * 0.43f, h * 0.46f), Size(w * 0.14f, h * 0.54f))
            drawRect(TileBridge, Offset(w * 0.41f, h * 0.59f), Size(w * 0.18f, h * 0.21f))
            drawRect(Color(0xFF7D5330), Offset(w * 0.41f, h * 0.59f), Size(w * 0.025f, h * 0.21f))
            drawRect(Color(0xFF7D5330), Offset(w * 0.565f, h * 0.59f), Size(w * 0.025f, h * 0.21f))

            // Left teahouse cottage (jade tiled roof)
            drawRect(TileWall, Offset(w * 0.13f, h * 0.36f), Size(w * 0.20f, h * 0.18f))
            drawRect(Color(0xFF6B422A), Offset(w * 0.20f, h * 0.43f), Size(w * 0.06f, h * 0.11f))
            val leftRoof = Path().apply {
                moveTo(w * 0.09f, h * 0.37f)
                lineTo(w * 0.23f, h * 0.25f)
                lineTo(w * 0.37f, h * 0.37f)
                close()
            }
            drawPath(leftRoof, TileRoofJade)

            // Right village hall (cinnabar red roof)
            drawRect(TileWall, Offset(w * 0.67f, h * 0.35f), Size(w * 0.21f, h * 0.19f))
            drawRect(Color(0xFF6B422A), Offset(w * 0.745f, h * 0.43f), Size(w * 0.06f, h * 0.11f))
            val rightRoof = Path().apply {
                moveTo(w * 0.63f, h * 0.36f)
                lineTo(w * 0.775f, h * 0.23f)
                lineTo(w * 0.92f, h * 0.36f)
                close()
            }
            drawPath(rightRoof, TileRoof)
            drawLine(Color(0xFFE5BD62), Offset(w * 0.63f, h * 0.36f), Offset(w * 0.92f, h * 0.36f), 2.5.dp.toPx())

            // Bamboo & Blossom trees framing the path
            drawCircle(TileBamboo, radius = h * 0.095f, center = Offset(w * 0.07f, h * 0.46f))
            drawCircle(TileBlossom, radius = h * 0.085f, center = Offset(w * 0.93f, h * 0.48f))
            drawCircle(Color(0xFFF6CCD6), radius = h * 0.048f, center = Offset(w * 0.91f, h * 0.45f))

            // Hanging red lanterns beside the bridge
            listOf(0.38f, 0.62f).forEach { lx ->
                drawRect(Color(0xFF5A3923), Offset(w * lx - 2.dp.toPx(), h * 0.48f), Size(4.dp.toPx(), h * 0.13f))
                drawRoundRect(
                    Color(0xFFB4332D),
                    Offset(w * lx - 7.dp.toPx(), h * 0.44f),
                    Size(14.dp.toPx(), 16.dp.toPx()),
                    CornerRadius(4.dp.toPx())
                )
            }

            // Player traveler sprite standing proudly on the southern village path
            val px = w * 0.50f
            val py = h * 0.84f
            drawOval(Color.Black.copy(alpha = 0.22f), Offset(px - 16.dp.toPx(), py + 11.dp.toPx()), Size(32.dp.toPx(), 9.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = 19.dp.toPx(), center = Offset(px, py), style = Stroke(2.dp.toPx()))
            drawRoundRect(
                Color(character.primaryColorHex),
                Offset(px - 13.dp.toPx(), py - 6.dp.toPx()),
                Size(26.dp.toPx(), 20.dp.toPx()),
                CornerRadius(6.dp.toPx())
            )
            drawRect(Color(character.trimColorHex), Offset(px - 13.dp.toPx(), py + 4.dp.toPx()), Size(26.dp.toPx(), 4.dp.toPx()))
            drawCircle(Color(0xFFF7DCC0), radius = 10.dp.toPx(), center = Offset(px, py - 14.dp.toPx()))
            drawArc(
                Color(0xFF1F2220), 180f, 180f, true,
                Offset(px - 10.5.dp.toPx(), py - 24.5.dp.toPx()),
                Size(21.dp.toPx(), 16.dp.toPx())
            )
        }
    }
}
