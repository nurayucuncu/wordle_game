package com.example.wordle.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.GameStatus
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState
import kotlin.math.PI
import kotlin.math.sin

private const val FLIP_DURATION = 400
private const val FLIP_DELAY = 100
private const val POP_DURATION = 160
private const val POP_SCALE = 0.14f

@Composable
fun GuessGrid(rows: List<GuessRow>, compact: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                row.cells.forEachIndexed { index, cell ->
                    LetterBox(
                        cell = cell,
                        index = index,
                        compact = compact,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

// Harf yazılınca kutu hafifçe büyüyüp yerine oturur.
// Tahmin gönderilince dönerek rengini gösterir, harfler sırayla açılır.
@Composable
private fun LetterBox(
    cell: LetterCell,
    index: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val isRevealed = cell.state != LetterState.EMPTY
    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec =
            if (isRevealed) tween<Float>(FLIP_DURATION, delayMillis = index * FLIP_DELAY)
            else snap<Float>(),
        label = "flip"
    )
    val hasLetter = cell.letter != null
    val pop by animateFloatAsState(
        targetValue = if (hasLetter) 1f else 0f,
        animationSpec = if (hasLetter) tween<Float>(POP_DURATION) else snap<Float>(),
        label = "pop"
    )
    val showColor = isRevealed && rotation > 90f
    val emptyColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = modifier
            .widthIn(max = 56.dp)
            .aspectRatio(1f)
            .graphicsLayer {
                rotationX = if (rotation > 90f) rotation - 180f else rotation
                cameraDistance = 12f * density
                // 0'dan 1'e giderken önce büyür, sonra eski boyuna döner
                val scale = 1f + POP_SCALE * sin(pop * PI.toFloat())
                scaleX = scale
                scaleY = scale
            }
            .background(if (showColor) stateColor(cell.state) else emptyColor, shape)
            .border(
                2.dp,
                if (showColor) Color.Transparent else MaterialTheme.colorScheme.outline,
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = cell.letter?.toString() ?: "",
            fontSize = if (compact) 16.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (showColor) Color.White else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun GameStatusArea(
    uiState: GameUiState,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        when (uiState.status) {
            GameStatus.WON -> Text(stringResource(R.string.result_won), fontWeight = FontWeight.Bold)
            GameStatus.LOST -> Text(
                stringResource(R.string.result_lost, uiState.answer ?: ""),
                fontWeight = FontWeight.Bold
            )
            GameStatus.PLAYING -> uiState.message?.let { Text(stringResource(it)) }
        }
        if (uiState.status != GameStatus.PLAYING) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onNewGame) { Text(stringResource(R.string.new_game)) }
        }
    }
}
