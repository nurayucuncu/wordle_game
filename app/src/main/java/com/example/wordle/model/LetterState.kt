package com.example.wordle.model

// Sıralama önemli: klavyede bir harfin en iyi durumu gösterilirken kullanılıyor
enum class LetterState { EMPTY, ABSENT, PRESENT, CORRECT }

enum class GameStatus { PLAYING, WON, LOST }