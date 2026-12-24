package com.example.wordle.ui.journey

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.JourneyPhase
import com.example.wordle.ui.game.GameKeyboard
import com.example.wordle.ui.game.GuessGrid
import com.example.wordle.ui.game.LanguageSelector

@Composable
fun JourneyScreen(
    uiState: JourneyUiState,
    onLanguageChange: (GameLanguage) -> Unit,
    onPlay: () -> Unit,
    onRestartClick: () -> Unit,
    onRestartConfirm: () -> Unit,
    onRestartDismiss: () -> Unit,
    onLetter: (Char) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState.phase) {
        JourneyPhase.LOADING, JourneyPhase.START -> JourneyStart(
            uiState = uiState,
            onLanguageChange = onLanguageChange,
            onPlay = onPlay,
            onRestartClick = onRestartClick,
            onBack = onBack,
            modifier = modifier
        )

        else -> JourneyGame(
            uiState = uiState,
            onPlay = onPlay,
            onLetter = onLetter,
            onDelete = onDelete,
            onEnter = onEnter,
            onBack = onBack,
            modifier = modifier
        )
    }

    if (uiState.showRestartDialog) {
        AlertDialog(
            onDismissRequest = onRestartDismiss,
            text = { Text(stringResource(R.string.journey_restart_question)) },
            confirmButton = {
                TextButton(onClick = onRestartConfirm) {
                    Text(stringResource(R.string.journey_restart))
                }
            },
            dismissButton = {
                TextButton(onClick = onRestartDismiss) {
                    Text(stringResource(R.string.journey_cancel))
                }
            }
        )
    }
}

@Composable
private fun JourneyStart(
    uiState: JourneyUiState,
    onLanguageChange: (GameLanguage) -> Unit,
    onPlay: () -> Unit,
    onRestartClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.journey_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(stringResource(R.string.journey_info), textAlign = TextAlign.Center)

        if (uiState.phase == JourneyPhase.START) {
            JourneySteps(steps = uiState.steps)
            Text(
                stringResource(R.string.journey_best, uiState.best, uiState.lastLevel),
                fontWeight = FontWeight.Bold
            )
            if (uiState.canChangeLanguage) {
                LanguageSelector(selected = uiState.language, onSelect = onLanguageChange)
            }
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (uiState.canContinue) stringResource(R.string.journey_continue, uiState.level)
                    else stringResource(R.string.journey_start)
                )
            }
            if (uiState.canRestart) {
                TextButton(onClick = onRestartClick) {
                    Text(stringResource(R.string.journey_restart))
                }
            }
        } else {
            val message = uiState.message
            if (message == null) CircularProgressIndicator()
            else Text(stringResource(message), color = MaterialTheme.colorScheme.error)
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.room_leave)) }
    }
}

@Composable
private fun JourneyGame(
    uiState: JourneyUiState,
    onPlay: () -> Unit,
    onLetter: (Char) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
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
            Text(
                stringResource(R.string.journey_level, uiState.level, uiState.lastLevel),
                fontWeight = FontWeight.Bold
            )
        }
        JourneySteps(steps = uiState.steps)
        GuessGrid(rows = uiState.rows, compact = uiState.compactCells)
        uiState.message?.let { Text(stringResource(it)) }
        JourneyResult(uiState = uiState)
        Spacer(Modifier.weight(1f))

        if (uiState.phase == JourneyPhase.PLAYING) {
            GameKeyboard(
                language = uiState.language,
                keyStates = uiState.keyStates,
                onLetter = onLetter,
                onDelete = onDelete,
                onEnter = onEnter
            )
        } else {
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(
                        if (uiState.phase == JourneyPhase.PASSED) R.string.journey_next
                        else R.string.journey_restart
                    )
                )
            }
        }
    }
}

@Composable
private fun JourneyResult(uiState: JourneyUiState) {
    val text = when (uiState.phase) {
        JourneyPhase.PASSED -> R.string.journey_passed
        JourneyPhase.FAILED -> R.string.journey_failed
        JourneyPhase.COMPLETED -> R.string.journey_completed
        else -> null
    }
    text?.let {
        Text(
            stringResource(it),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
    uiState.answer?.let { Text(stringResource(R.string.result_lost, it)) }
    if (uiState.isNewRecord) {
        Text(
            stringResource(R.string.journey_new_record),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

// Seviye haritası: her daire o seviyedeki harf sayısını gösterir
@Composable
private fun JourneySteps(steps: List<JourneyStep>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        steps.forEach { step ->
            val isDone = step.state == StepState.DONE
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(if (isDone) colors.primary else Color.Transparent, CircleShape)
                    .border(
                        width = if (step.state == StepState.CURRENT) 2.dp else 1.dp,
                        color = if (step.state == StepState.LOCKED) colors.outlineVariant
                        else colors.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    step.wordLength.toString(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (step.state) {
                        StepState.DONE -> colors.onPrimary
                        StepState.CURRENT -> colors.primary
                        StepState.LOCKED -> colors.onSurfaceVariant
                    }
                )
            }
        }
    }
}
