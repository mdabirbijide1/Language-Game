package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.features.language.CharacterWritingProgress
import com.example.features.language.GrammarAndPronunciationCatalog
import com.example.features.language.StrokeGuide
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive touch-input Character Writing Canvas (田字格).
 * Evaluates coverage proximity against normalized guide strokes and stroke count.
 */
@Composable
fun CharacterWritingPanel(
    writingProgress: List<CharacterWritingProgress>,
    onSpeak: (String) -> Unit,
    onSavePractice: (hanzi: String, accuracyPercent: Int) -> Unit
) {
    val guides = GrammarAndPronunciationCatalog.strokeGuides
    var selectedHanzi by remember { mutableStateOf(guides.first().hanzi) }
    val guide = remember(selectedHanzi) { guides.find { it.hanzi == selectedHanzi } ?: guides.first() }
    val progress = remember(writingProgress, selectedHanzi) { writingProgress.find { it.hanzi == selectedHanzi } }

    val userStrokes = remember(selectedHanzi) { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember(selectedHanzi) { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasWidth by remember { mutableStateOf(1f) }
    var canvasHeight by remember { mutableStateOf(1f) }
    var showGuide by remember { mutableStateOf(true) }
    var lastScoreMsg by remember(selectedHanzi) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Character Writing · 汉字书写练习", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(guides, key = { it.hanzi }) { item ->
                val done = writingProgress.any { it.hanzi == item.hanzi && it.mastered }
                FilterChip(
                    selected = item.hanzi == selectedHanzi,
                    onClick = { selectedHanzi = item.hanzi },
                    label = { Text(if (done) "${item.hanzi} ✓" else item.hanzi) },
                    modifier = Modifier.testTag("write_char_${item.hanzi}")
                )
            }
        }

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
                    Column {
                        Text("${guide.hanzi}  (${guide.pinyin}) — ${guide.meaning}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Radical: ${guide.radical} · ${guide.strokeCount} strokes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onSpeak(guide.hanzi) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to character pronunciation")
                    }
                }
                Text("Stroke order: ${guide.strokeOrderNames.joinToString("  •  ")}", style = MaterialTheme.typography.labelSmall)
                progress?.let {
                    Text(
                        "Saved practice: ${it.strokePracticeCount} tries · Best ${it.bestAccuracyPercent}% ${if (it.mastered) "· Mastered" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Drawing Grid (田字格)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFAF5EB))
                .border(2.dp, Color(0xFFB4332D), RoundedCornerShape(16.dp))
                .testTag("writing_canvas_box")
                .pointerInput(selectedHanzi) {
                    detectDragGestures(
                        onDragStart = { start ->
                            canvasWidth = size.width.toFloat().coerceAtLeast(1f)
                            canvasHeight = size.height.toFloat().coerceAtLeast(1f)
                            activeStroke = listOf(start)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            activeStroke = activeStroke + change.position
                        },
                        onDragEnd = {
                            if (activeStroke.size >= 2) {
                                userStrokes.add(activeStroke)
                            }
                            activeStroke = emptyList()
                        },
                        onDragCancel = { activeStroke = emptyList() }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                canvasWidth = size.width
                canvasHeight = size.height
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                // Crosshair guidelines (田字格)
                drawLine(Color(0xFFD9C7B8), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 2f, pathEffect = dash)
                drawLine(Color(0xFFD9C7B8), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 2f, pathEffect = dash)
                drawLine(Color(0xFFE7DCD0), Offset(0f, 0f), Offset(size.width, size.height), 1.5f, pathEffect = dash)
                drawLine(Color(0xFFE7DCD0), Offset(size.width, 0f), Offset(0f, size.height), 1.5f, pathEffect = dash)

                // Guide stroke order template
                if (showGuide) {
                    guide.guidePaths.forEach { poly ->
                        if (poly.size >= 2) {
                            val p = Path().apply {
                                moveTo(poly.first().first * size.width, poly.first().second * size.height)
                                poly.drop(1).forEach { lineTo(it.first * size.width, it.second * size.height) }
                            }
                            drawPath(
                                path = p,
                                color = Color(0x38B4332D),
                                style = Stroke(width = size.minDimension * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                // Completed user brush strokes
                (userStrokes + listOfNotNull(activeStroke.takeIf { it.size >= 2 })).forEach { pts ->
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF231D18),
                        style = Stroke(width = size.minDimension * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { showGuide = !showGuide },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text(if (showGuide) "Hide Guide" else "Show Guide")
            }
            OutlinedButton(
                onClick = {
                    if (userStrokes.isNotEmpty()) userStrokes.removeAt(userStrokes.lastIndex)
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text("Undo")
            }
            OutlinedButton(
                onClick = {
                    userStrokes.clear()
                    lastScoreMsg = null
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("writing_clear_btn")
            ) {
                Text("Clear")
            }
        }

        Button(
            onClick = {
                val accuracy = evaluateWritingCoverage(guide, userStrokes.toList(), canvasWidth, canvasHeight)
                onSavePractice(guide.hanzi, accuracy)
                lastScoreMsg = "Saved! Estimated stroke coverage: $accuracy% (you drew ${userStrokes.size} stroke(s), guide has ${guide.guidePaths.size})."
            },
            enabled = userStrokes.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("writing_submit_btn")
        ) {
            Text("Check & Save Stroke Practice")
        }

        lastScoreMsg?.let { msg ->
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }
    }
}

private fun evaluateWritingCoverage(
    guide: StrokeGuide,
    userStrokes: List<List<Offset>>,
    width: Float,
    height: Float
): Int {
    if (userStrokes.isEmpty() || guide.guidePaths.isEmpty()) return 0
    val normalizedUserPts = userStrokes.flatten().map { (it.x / width) to (it.y / height) }
    val guideSamplePts = guide.guidePaths.flatMap { poly ->
        buildList {
            for (i in 0 until poly.lastIndex) {
                val (ax, ay) = poly[i]
                val (bx, by) = poly[i + 1]
                for (s in 0..4) {
                    val t = s / 4f
                    add((ax + (bx - ax) * t) to (ay + (by - ay) * t))
                }
            }
        }
    }
    if (guideSamplePts.isEmpty() || normalizedUserPts.isEmpty()) return 0
    val matchedCount = guideSamplePts.count { (gx, gy) ->
        normalizedUserPts.any { (ux, uy) -> hypot(gx - ux, gy - uy) <= 0.14f }
    }
    val coverage = matchedCount.toFloat() / guideSamplePts.size.toFloat()
    val strokeRatio = (userStrokes.size.toFloat() / guide.guidePaths.size.toFloat()).let {
        if (it <= 1f) it else (1f / it).coerceAtLeast(0.55f)
    }
    return ((coverage * 0.78f + strokeRatio * 0.22f) * 100f).roundToInt().coerceIn(5, 100)
}
