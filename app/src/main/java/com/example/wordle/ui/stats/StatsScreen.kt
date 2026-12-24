package com.example.wordle.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.wordle.R
import com.example.wordle.model.LetterState
import com.example.wordle.model.PlayerStats
import com.example.wordle.ui.game.stateColor

@Composable
fun StatsScreen(
    stats: PlayerStats,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.stats_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        StatsPanel {
            Text(stringResource(R.string.stats_player), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem(stats.singlePlayed.toString(), stringResource(R.string.stats_played), Modifier.weight(1f))
                StatItem(stringResource(R.string.stats_percent, stats.singleWinRate), stringResource(R.string.stats_win_rate), Modifier.weight(1f))
                StatItem(stats.singleStreak.toString(), stringResource(R.string.stats_streak), Modifier.weight(1f))
            }

            Text(stringResource(R.string.stats_distribution))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                stats.guessCounts.forEachIndexed { index, count ->
                    DistributionRow(
                        label = (index + 1).toString(),
                        count = count,
                        fraction = stats.guessFractions[index]
                    )
                }
            }
        }

        StatsPanel {
            Text(stringResource(R.string.stats_duel), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem(stats.duelPlayed.toString(), stringResource(R.string.stats_played), Modifier.weight(1f))
                StatItem(stats.duelWon.toString(), stringResource(R.string.stats_won), Modifier.weight(1f))
                StatItem(stats.duelLost.toString(), stringResource(R.string.stats_lost), Modifier.weight(1f))
                StatItem(stats.duelDraw.toString(), stringResource(R.string.stats_draw), Modifier.weight(1f))
            }
        }

        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}

// Bölümleri arka plandan ayıran yuvarlak köşeli kutu
@Composable
fun StatsPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DistributionRow(
    label: String,
    count: Int,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(20.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                    .height(18.dp)
                    .background(stateColor(LetterState.CORRECT), RoundedCornerShape(4.dp))
            )
        }
        Text(count.toString(), textAlign = TextAlign.End, modifier = Modifier.width(36.dp))
    }
}
