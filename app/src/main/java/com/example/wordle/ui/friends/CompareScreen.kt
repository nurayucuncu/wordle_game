package com.example.wordle.ui.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.VersusStats
import com.example.wordle.ui.stats.StatsPanel

@Composable
fun CompareScreen(
    uiState: FriendsUiState,
    onRemoveClick: () -> Unit,
    onRemoveConfirm: () -> Unit,
    onRemoveDismiss: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val friendName = uiState.selected?.name.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.friends_versus, friendName),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        uiState.versus?.let { versus ->
            StatsPanel {
                Text(
                    stringResource(R.string.friends_versus_info),
                    textAlign = TextAlign.Center
                )
                ScoreRow(friendName = friendName, versus = versus)
                Row(modifier = Modifier.fillMaxWidth()) {
                    InfoItem(
                        versus.played.toString(),
                        stringResource(R.string.stats_played),
                        Modifier.weight(1f)
                    )
                    InfoItem(
                        versus.draw.toString(),
                        stringResource(R.string.stats_draw),
                        Modifier.weight(1f)
                    )
                    InfoItem(
                        stringResource(R.string.stats_percent, versus.winRate),
                        stringResource(R.string.friends_my_win_rate),
                        Modifier.weight(1f)
                    )
                }
                if (versus.played == 0) {
                    Text(
                        stringResource(R.string.friends_no_duels),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        TextButton(onClick = onRemoveClick) {
            Text(
                stringResource(R.string.friends_remove),
                color = MaterialTheme.colorScheme.error
            )
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }

    if (uiState.showRemoveDialog) {
        AlertDialog(
            onDismissRequest = onRemoveDismiss,
            text = { Text(stringResource(R.string.friends_remove_question, friendName)) },
            confirmButton = {
                TextButton(onClick = onRemoveConfirm) {
                    Text(stringResource(R.string.friends_remove_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = onRemoveDismiss) {
                    Text(stringResource(R.string.friends_remove_no))
                }
            }
        )
    }
}

// Kazanılan düello sayıları: ben solda, arkadaşım sağda
@Composable
private fun ScoreRow(friendName: String, versus: VersusStats) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ScoreItem(
            name = stringResource(R.string.friends_me),
            score = versus.won,
            isAhead = versus.won > versus.lost,
            modifier = Modifier.weight(1f)
        )
        Text("-", style = MaterialTheme.typography.displayMedium)
        ScoreItem(
            name = friendName,
            score = versus.lost,
            isAhead = versus.lost > versus.won,
            modifier = Modifier.weight(1f)
        )
    }
}

// Önde olan taraf renkli yazılır
@Composable
private fun ScoreItem(
    name: String,
    score: Int,
    isAhead: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            score.toString(),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = if (isAhead) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun InfoItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
