package com.example.wordle.data

import com.example.wordle.model.GameLanguage
import com.example.wordle.model.JourneyProgress
import com.example.wordle.model.JourneyRules
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CancellationException

// Yolculuktaki seviye ve rekor users/{kullanıcı}/journey altında durur
class JourneyRepository {

    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseDatabase.getInstance().getReference("users")

    val myId: String get() = auth.currentUser?.uid.orEmpty()

    // Okunamazsa null döner
    suspend fun load(): JourneyProgress? = try {
        val data = users.child(myId).child("journey").get().awaitResult()
        val languageName = data?.child("language")?.getValue(String::class.java)
        JourneyProgress(
            level = (data?.child("level")?.getValue(Long::class.java)?.toInt() ?: 1)
                .coerceIn(1, JourneyRules.LAST_LEVEL),
            best = data?.child("best")?.getValue(Long::class.java)?.toInt() ?: 0,
            language = GameLanguage.entries.firstOrNull { it.name == languageName }
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    fun save(level: Int, best: Int, language: GameLanguage) {
        users.child(myId).child("journey").setValue(
            mapOf("level" to level, "best" to best, "language" to language.name)
        )
    }
}
