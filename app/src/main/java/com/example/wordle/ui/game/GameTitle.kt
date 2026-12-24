package com.example.wordle.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordle.model.LetterState

private const val TITLE = "NUNIDLE"
private val TITLE_STATES = listOf(LetterState.CORRECT, LetterState.PRESENT, LetterState.ABSENT)

// Oyundaki kutularla yazılmış uygulama adı
@Composable
fun GameTitle(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        TITLE.forEachIndexed { index, letter ->
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 44.dp)
                    .aspectRatio(1f)
                    .background(
                        stateColor(TITLE_STATES[index % TITLE_STATES.size]),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.toString(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
