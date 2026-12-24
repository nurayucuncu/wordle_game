package com.example.wordle.ui.duel

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.wordle.R

// Maç bitmeden çıkmak isteyene sonucu söyler
@Composable
fun LeaveMatchDialog(uiState: DuelUiState, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                if (uiState.isOpponentOffline) {
                    stringResource(R.string.forfeit_leave_offline, uiState.opponentName)
                } else {
                    stringResource(R.string.forfeit_leave_question)
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.forfeit_leave)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.forfeit_stay)) }
        }
    )
}

@Composable
fun MatchNoticeDialog(notice: MatchNotice, onDismiss: () -> Unit) {
    val text = when (notice) {
        MatchNotice.OPPONENT_LEFT -> R.string.forfeit_opponent_left
        MatchNotice.DISCONNECTED -> R.string.forfeit_disconnected
        MatchNotice.ABANDONED -> R.string.forfeit_abandoned
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(stringResource(text)) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.forfeit_ok)) }
        }
    )
}
