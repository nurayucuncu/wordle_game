package com.example.wordle.ui.duel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.DuelPhase
import com.example.wordle.model.DuelResult
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterState
import com.example.wordle.ui.game.GameKeyboard
import com.example.wordle.ui.game.GuessGrid
import com.example.wordle.ui.game.stateColor

@Composable
fun DuelScreen(
    uiState: DuelUiState,
    onLetter: (Char) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onRematch: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("←", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Text(uiState.opponentName, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(8.dp))
            OpponentProgress(rows = uiState.opponentRows)
        }

        DuelStatus(uiState = uiState)
        GuessGrid(rows = uiState.rows, compact = uiState.compactCells)
        uiState.message?.let { Text(stringResource(it)) }
        Spacer(Modifier.weight(1f))

        if (uiState.showKeyboard) {
            GameKeyboard(
                language = uiState.language,
                keyStates = uiState.keyStates,
                onLetter = onLetter,
                onDelete = onDelete,
                onEnter = onEnter
            )
        }
        if (uiState.phase == DuelPhase.FINISHED) {
            Button(onClick = onRematch, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.duel_rematch))
            }
        }
    }
}

@Composable
private fun DuelStatus(uiState: DuelUiState, modifier: Modifier = Modifier) {
    val name = uiState.opponentName
    val text = when (uiState.phase) {
        DuelPhase.CHOOSE_WORD -> stringResource(R.string.duel_choose, name)
        DuelPhase.WAIT_WORD -> stringResource(R.string.duel_waiting_word, name)
        DuelPhase.PLAYING -> null
        DuelPhase.WAIT_FINISH -> stringResource(R.string.duel_waiting_finish, name)
        DuelPhase.FINISHED -> when (uiState.result) {
            DuelResult.WIN -> stringResource(R.string.duel_win)
            DuelResult.LOSE -> stringResource(R.string.duel_lose, name)
            else -> stringResource(R.string.duel_draw)
        }
    }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        text?.let {
            Text(it, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
        uiState.answer?.let { Text(stringResource(R.string.result_lost, it)) }
    }
}

// Rakibin tahminleri: sadece renkler, harfler yok
@Composable
private fun OpponentProgress(rows: List<GuessRow>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.cells.forEach { cell ->
                    val color =
                        if (cell.state == LetterState.EMPTY) MaterialTheme.colorScheme.surfaceVariant
                        else stateColor(cell.state)
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(color, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}
