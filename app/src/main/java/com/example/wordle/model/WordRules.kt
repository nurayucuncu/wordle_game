package com.example.wordle.model

object WordRules {

    fun evaluate(guess: String, target: String): List<LetterState> {
        val result = MutableList(guess.length) { LetterState.ABSENT }
        val remaining = mutableMapOf<Char, Int>()

        // 1. tur: doğru yerdekiler (yeşil)
        for (i in guess.indices) {
            if (guess[i] == target[i]) {
                result[i] = LetterState.CORRECT
            } else {
                remaining[target[i]] = (remaining[target[i]] ?: 0) + 1
            }
        }

        // 2. tur: kelimede var ama yeri yanlış (sarı)
        for (i in guess.indices) {
            if (result[i] == LetterState.CORRECT) continue
            val count = remaining[guess[i]] ?: 0
            if (count > 0) {
                result[i] = LetterState.PRESENT
                remaining[guess[i]] = count - 1
            }
        }
        return result
    }

    // Zor mod: yeşiller aynı yerde, sarılar tahminde en az bulundukları sayıda olmalı
    fun violatesHardMode(guess: String, previousRows: List<GuessRow>): Boolean {
        val required = mutableMapOf<Char, Int>()

        previousRows.forEach { row ->
            row.cells.forEachIndexed { i, cell ->
                if (cell.state == LetterState.CORRECT && guess[i] != cell.letter) return true
            }
            row.cells
                .filter { it.state == LetterState.CORRECT || it.state == LetterState.PRESENT }
                .mapNotNull { it.letter }
                .groupingBy { it }
                .eachCount()
                .forEach { (letter, count) ->
                    required[letter] = maxOf(required[letter] ?: 0, count)
                }
        }
        return required.any { (letter, count) -> guess.count { it == letter } < count }
    }
}