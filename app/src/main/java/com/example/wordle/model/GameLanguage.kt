package com.example.wordle.model

enum class GameLanguage(
    val fileName: String,
    val answerFileName: String?,
    val alphabet: String,
    val localeTag: String
) {
    TURKISH("kelimeler.txt", null, "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ", "tr-TR"),
    ENGLISH("words_common.txt", null, "ABCDEFGHIJKLMNOPQRSTUVWXYZ", "en-US")
}