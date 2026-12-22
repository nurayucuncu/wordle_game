package com.example.wordle.ui.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.wordle.model.LetterState

// Renk körü modunun açık olup olmadığını tüm ekrana tek yerden iletir
val LocalColorBlindMode = staticCompositionLocalOf { false }

@Composable
fun stateColor(state: LetterState): Color {
    val colorBlind = LocalColorBlindMode.current
    return when (state) {
        LetterState.CORRECT -> if (colorBlind) Color(0xFFF5793A) else Color(0xFF6AAA64)
        LetterState.PRESENT -> if (colorBlind) Color(0xFF85C0F9) else Color(0xFFC9B458)
        LetterState.ABSENT -> Color(0xFF787C7E)
        LetterState.EMPTY -> Color.Transparent
    }
}