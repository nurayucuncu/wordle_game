package com.example.wordle.ui.game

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.GameStatus
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState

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
                row.cells.forEach { cell ->
                    LetterBox(
                        cell = cell,
                        compact = compact,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterBox(cell: LetterCell, compact: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(4.dp)
    val isEmpty = cell.state == LetterState.EMPTY

    Box(
        modifier = modifier
            .widthIn(max = 56.dp)
            .aspectRatio(1f)
            .background(if (isEmpty) Color.Transparent else stateColor(cell.state), shape)
            .border(2.dp, if (isEmpty) MaterialTheme.colorScheme.outline else Color.Transparent, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = cell.letter?.toString() ?: "",
            fontSize = if (compact) 16.sp else 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (isEmpty) MaterialTheme.colorScheme.onBackground else Color.White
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