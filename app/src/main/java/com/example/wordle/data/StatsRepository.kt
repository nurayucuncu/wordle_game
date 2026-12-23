package com.example.wordle.data

import com.example.wordle.model.DuelResult
import com.example.wordle.model.GameRules
import com.example.wordle.model.PlayerStats
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// İstatistikler Firebase'de users/{kullanıcı}/stats altında durur
class StatsRepository {

    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseDatabase.getInstance().getReference("users")

    private fun statsRef(): DatabaseReference? =
        auth.currentUser?.let { users.child(it.uid).child("stats") }

    fun recordSingleGame(won: Boolean, guessCount: Int) {
        val changes = mutableMapOf<String, Any>("single/played" to ServerValue.increment(1))
        if (won) {
            changes["single/won"] = ServerValue.increment(1)
            changes["single/streak"] = ServerValue.increment(1)
            changes["single/guesses/g$guessCount"] = ServerValue.increment(1)
        } else {
            changes["single/streak"] = 0
        }
        statsRef()?.updateChildren(changes)
    }

    fun recordDuel(result: DuelResult) {
        val field = when (result) {
            DuelResult.WIN -> "won"
            DuelResult.LOSE -> "lost"
            DuelResult.DRAW -> "draw"
        }
        statsRef()?.updateChildren(
            mapOf<String, Any>(
                "duel/played" to ServerValue.increment(1),
                "duel/$field" to ServerValue.increment(1)
            )
        )
    }

    fun observeStats(): Flow<PlayerStats> = callbackFlow {
        val ref = statsRef()
        if (ref == null) {
            close()
            return@callbackFlow
        }
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.toStats())
            }

            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private fun DataSnapshot.toStats(): PlayerStats = PlayerStats(
        singlePlayed = number("single/played"),
        singleWon = number("single/won"),
        singleStreak = number("single/streak"),
        guessCounts = (1..GameRules.MAX_GUESSES).map { number("single/guesses/g$it") },
        duelPlayed = number("duel/played"),
        duelWon = number("duel/won"),
        duelLost = number("duel/lost"),
        duelDraw = number("duel/draw")
    )

    private fun DataSnapshot.number(path: String): Int =
        child(path).getValue(Long::class.java)?.toInt() ?: 0
}
