package com.example.wordle.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.R
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.LetterState

private val TURKISH_ROWS = listOf("ERTYUIOPĞÜ", "ASDFGHJKLŞİ", "ZCVBNMÖÇ")
private val ENGLISH_ROWS = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

@Composable
fun GameKeyboard(
    language: GameLanguage,
    keyStates: Map<Char, LetterState>,
    onLetter: (Char) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyRows = when (language) {
        GameLanguage.TURKISH -> TURKISH_ROWS
        GameLanguage.ENGLISH -> ENGLISH_ROWS
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        keyRows.forEachIndexed { index, letters ->
            val isLastRow = index == keyRows.lastIndex
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isLastRow) {
                    KeyButton(
                        label = stringResource(R.string.key_enter),
                        onClick = onEnter,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1.5f)
                    )
                }
                letters.forEach { letter ->
                    KeyButton(
                        label = letter.toString(),
                        state = keyStates[letter] ?: LetterState.EMPTY,
                        onClick = { onLetter(letter) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isLastRow) {
                    KeyButton(
                        label = stringResource(R.string.key_delete),
                        onClick = onDelete,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: LetterState = LetterState.EMPTY,
    fontSize: TextUnit = 14.sp
) {
    val isEmpty = state == LetterState.EMPTY
    Box(
        modifier = modifier
            .height(52.dp)
            .background(
                if (isEmpty) MaterialTheme.colorScheme.surfaceVariant else stateColor(state),
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = if (isEmpty) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
        )
    }
}