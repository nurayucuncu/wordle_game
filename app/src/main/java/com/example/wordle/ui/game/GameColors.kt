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
        LetterState.CORRECT -> if (colorBlind) Color(0xFFF5793A) else Color(0xFF1F9E89)
        LetterState.PRESENT -> if (colorBlind) Color(0xFF85C0F9) else Color(0xFF8E63D2)
        LetterState.ABSENT -> Color(0xFF565A73)
        LetterState.EMPTY -> Color.Transparent
    }
}
