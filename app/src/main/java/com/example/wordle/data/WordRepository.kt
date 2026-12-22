package com.example.wordle.data

import android.content.Context
import com.example.wordle.model.GameLanguage
import com.example.wordle.model.GameRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale

class WordRepository(private val context: Context) {

    private class WordData(
        val valid: Map<Int, Set<String>>,
        val answers: Map<Int, List<String>>
    )

    private val mutex = Mutex()
    private val cache = mutableMapOf<GameLanguage, WordData>()

    private suspend fun loadWords(language: GameLanguage): WordData = mutex.withLock {
        cache[language] ?: withContext(Dispatchers.IO) {
            val valid = readFile(language.fileName, language)
            val answers = language.answerFileName
                ?.let { readFile(it, language) }
                ?.mapValues { (length, words) -> words.filter { it in valid[length].orEmpty() } }
                ?: valid
            WordData(
                valid = valid,
                answers = answers.mapValues { it.value.toList() }
            )
        }.also { cache[language] = it }
    }

    private fun readFile(fileName: String, language: GameLanguage): Map<Int, Set<String>> {
        val locale = Locale.forLanguageTag(language.localeTag)
        val lengthRange = GameRules.MIN_WORD_LENGTH..GameRules.MAX_WORD_LENGTH

        return context.assets.open(fileName).bufferedReader().useLines { lines ->
            lines
                .mapNotNull { extractWord(it) }
                .filter { it[0].isLowerCase() } // özel isimleri ele
                .map { normalize(it, locale) }
                .filter { word -> word.length in lengthRange && word.all { it in language.alphabet } }
                .toSet()
                .groupBy { it.length }
                .mapValues { it.value.toSet() }
        }
    }

    // "kitap, -bı" → "kitap", "kitap -bı" → "kitap", "ad koymak" → null (deyim)
    private fun extractWord(line: String): String? {
        val parts = line.substringBefore(',').trim().split(' ', '\t').filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> null
            parts.size == 1 || parts[1].startsWith("-") -> parts[0]
            else -> null
        }
    }

    // â, î, û gibi şapkalı harfleri sadeleştirip dilin kurallarıyla büyük harfe çevirir
    private fun normalize(word: String, locale: Locale): String =
        word.replace('â', 'a')
            .replace('î', 'i')
            .replace('û', 'u')
            .uppercase(locale)

    // Önce yaygın kelimelerden seçer; o uzunlukta yoksa kontrol listesine döner
    suspend fun randomWord(language: GameLanguage, length: Int): String {
        val data = loadWords(language)
        val answers = data.answers[length].orEmpty()
        return if (answers.isNotEmpty()) answers.random()
        else data.valid[length].orEmpty().random()
    }

    suspend fun isValidWord(word: String, language: GameLanguage): Boolean =
        loadWords(language).valid[word.length]?.contains(word) == true
}