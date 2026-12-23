package com.example.wordle.ui.game

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GuessRow
import com.example.wordle.model.LetterCell
import com.example.wordle.model.LetterState

private data class HelpExample(
    val row: GuessRow,
    val letter: Char,
    @param:StringRes val descriptionRes: Int
)

private fun example(word: String, index: Int, state: LetterState, @StringRes res: Int) =
    HelpExample(
        row = GuessRow(word.mapIndexed { i, c ->
            LetterCell(c, if (i == index) state else LetterState.EMPTY)
        }),
        letter = word[index],
        descriptionRes = res
    )

private val TURKISH_EXAMPLES = listOf(
    example("KALEM", 0, LetterState.CORRECT, R.string.help_correct),
    example("KİTAP", 1, LetterState.PRESENT, R.string.help_present),
    example("BALIK", 4, LetterState.ABSENT, R.string.help_absent)
)

private val ENGLISH_EXAMPLES = listOf(
    example("CRANE", 0, LetterState.CORRECT, R.string.help_correct),
    example("HOUSE", 2, LetterState.PRESENT, R.string.help_present),
    example("TABLE", 2, LetterState.ABSENT, R.string.help_absent)
)

@Composable
fun HelpDialog(
    language: GameLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val examples = when (language) {
        GameLanguage.TURKISH -> TURKISH_EXAMPLES
        GameLanguage.ENGLISH -> ENGLISH_EXAMPLES
    }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
        title = { Text(stringResource(R.string.help_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.help_goal))
                Text(stringResource(R.string.help_valid))
                Text(stringResource(R.string.help_colors))
                examples.forEach { item ->
                    GuessGrid(rows = listOf(item.row), compact = false)
                    Text(stringResource(item.descriptionRes, item.letter.toString()))
                }
            }
        }
    )
}