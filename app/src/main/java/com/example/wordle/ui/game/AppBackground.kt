package com.example.wordle.ui.game

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.model.LetterState
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val LETTERS = "ABCÇDEFGHIİKLMNOÖPRSŞTUÜYZ"
private val TILE_STATES = listOf(LetterState.CORRECT, LetterState.PRESENT, LetterState.ABSENT)

private const val LETTER_COUNT = 34
private const val LOOP_DURATION = 40_000 // büyütürsen harfler yavaşlar
private const val LETTER_ALPHA = 0.24f
private const val MAX_ANGLE = 22f

private val GlowPurple = Color(0xFF8E63D2)
private val GlowTeal = Color(0xFF1F9E89)
private const val DARK_GLOW_ALPHA = 0.40f
private const val LIGHT_GLOW_ALPHA = 0.22f

// Dökülen tek bir harfin yeri, boyu ve hızı
private data class FallingLetter(
    val letter: Char,
    val colorIndex: Int,
    val x: Float,      // ekran genişliğine oranı
    val start: Float,  // düşmeye başladığı nokta
    val turns: Int,    // bir döngüde kaç kez düşer, büyükse hızlıdır
    val scale: Float
)

// Sabit başlangıç değeri sayesinde harfler her açılışta aynı düzende dökülür
private fun createLetters(): List<FallingLetter> {
    val random = Random(7)
    return List(LETTER_COUNT) { i ->
        FallingLetter(
            letter = LETTERS[random.nextInt(LETTERS.length)],
            colorIndex = i % TILE_STATES.size,
            x = (i * 11 % LETTER_COUNT + random.nextFloat()) / LETTER_COUNT,
            start = random.nextFloat(),
            turns = random.nextInt(2, 6),
            scale = 0.6f + random.nextFloat() * 0.6f
        )
    }
}

// Uygulamanın arka planı: menüde dökülen harfler, diğer ekranlarda köşe ışığı
@Composable
fun AppBackground(
    showLetters: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // İki arka plan yumuşakça birbirine dönüşür
        Crossfade(targetState = showLetters, label = "background") { letters ->
            if (letters) FallingLetters(alpha = LETTER_ALPHA) else CornerGlow()
        }
        content()
    }
}

// Sağ üstte mor, sol altta turkuaz hafif bir ışık. Ekranın ortası düz kalır.
@Composable
private fun CornerGlow(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val glowAlpha = if (isDark) DARK_GLOW_ALPHA else LIGHT_GLOW_ALPHA

    Canvas(modifier = modifier.fillMaxSize()) {
        drawGlow(GlowPurple, glowAlpha, center = Offset(size.width, 0f))
        drawGlow(GlowTeal, glowAlpha, center = Offset(0f, size.height))
    }
}

private fun DrawScope.drawGlow(color: Color, alpha: Float, center: Offset) {
    drawRect(
        Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = 0f)),
            center = center,
            radius = size.width * 0.95f
        )
    )
}

@Composable
private fun FallingLetters(alpha: Float, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val letterColor = MaterialTheme.colorScheme.onBackground
    val tileColors = TILE_STATES.map { stateColor(it) }

    val fallingLetters = remember { createLetters() }

    // Her harf bir kez ölçülür, her karede yeniden ölçülmez
    val texts = remember(textMeasurer) {
        val style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
        LETTERS.toSet().associateWith { textMeasurer.measure(it.toString(), style) }
    }

    val progress = rememberInfiniteTransition(label = "falling").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(LOOP_DURATION, easing = LinearEasing)),
        label = "progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val tile = 44.dp.toPx()
        val distance = size.height + tile * 2

        fallingLetters.forEach { item ->
            // Tam sayı tur attığı için animasyon başa dönünce sıçrama olmaz
            val position = (progress.value * item.turns + item.start) % 1f
            val center = Offset(item.x * size.width, position * distance - tile)
            val angle = MAX_ANGLE * sin(position * 2 * PI.toFloat())
            val text = texts.getValue(item.letter)

            withTransform({
                rotate(angle, center)
                scale(item.scale, item.scale, center)
            }) {
                drawRoundRect(
                    color = tileColors[item.colorIndex],
                    topLeft = Offset(center.x - tile / 2, center.y - tile / 2),
                    size = Size(tile, tile),
                    cornerRadius = CornerRadius(9.dp.toPx()),
                    alpha = alpha
                )
                drawText(
                    textLayoutResult = text,
                    color = letterColor,
                    topLeft = Offset(
                        center.x - text.size.width / 2f,
                        center.y - text.size.height / 2f
                    ),
                    alpha = alpha
                )
            }
        }
    }
}
