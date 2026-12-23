package com.example.wordle.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
fun GameScreen(
    uiState: GameUiState,
    onLetter: (Char) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onNewGame: () -> Unit,
    onLanguageChange: (GameLanguage) -> Unit,
    onLengthDecrease: () -> Unit,
    onLengthIncrease: () -> Unit,
    onBack: () -> Unit,
    onHelpClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Text("←", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "NUNIDLE",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
            Row(modifier = Modifier.align(Alignment.CenterEnd)) {
                TextButton(onClick = onHelpClick) {
                    Text("?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onSettingsClick) {
                    Text("⚙", fontSize = 22.sp)
                }
            }
        }
        LanguageSelector(selected = uiState.language, onSelect = onLanguageChange)
        LengthSelector(
            length = uiState.wordLength,
            canDecrease = uiState.canDecreaseLength,
            canIncrease = uiState.canIncreaseLength,
            onDecrease = onLengthDecrease,
            onIncrease = onLengthIncrease
        )
        Spacer(Modifier.height(8.dp))
        GuessGrid(rows = uiState.rows, compact = uiState.compactCells)
        Spacer(Modifier.height(16.dp))
        GameStatusArea(uiState = uiState, onNewGame = onNewGame)
        Spacer(Modifier.weight(1f))
        GameKeyboard(
            language = uiState.language,
            keyStates = uiState.keyStates,
            onLetter = onLetter,
            onDelete = onDelete,
            onEnter = onEnter
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
 fun LanguageSelector(
    selected: GameLanguage,
    onSelect: (GameLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GameLanguage.entries.forEach { language ->
            FilterChip(
                selected = language == selected,
                onClick = { onSelect(language) },
                label = {
                    Text(
                        stringResource(
                            when (language) {
                                GameLanguage.TURKISH -> R.string.language_turkish
                                GameLanguage.ENGLISH -> R.string.language_english
                            }
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun LengthSelector(
    length: Int,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onDecrease, enabled = canDecrease) {
            Text("−", fontSize = 22.sp)
        }
        Text(
            text = stringResource(R.string.word_length, length),
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onIncrease, enabled = canIncrease) {
            Text("+", fontSize = 22.sp)
        }
    }
}