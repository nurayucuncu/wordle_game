package com.example.wordle.data

import com.example.wordle.model.DuelResult
import com.example.wordle.model.GameRules
import com.example.wordle.model.PlayerStats
import com.example.wordle.model.VersusStats
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// users/{kullanıcı}/stats            -> genel istatistik
// users/{kullanıcı}/versus/{rakip}   -> yalnızca o rakibe karşı oynanan düellolar
// users/{kullanıcı}/activeMatch      -> süren maçtaki rakip, maç bitince silinir
class StatsRepository {

    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseDatabase.getInstance().getReference("users")

    private fun userRef(): DatabaseReference? =
        auth.currentUser?.let { users.child(it.uid) }

    private fun statsRef(): DatabaseReference? = userRef()?.child("stats")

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

    // Düello hem genel istatistiğe hem de rakiple olan geçmişe yazılır
    fun recordDuel(result: DuelResult, opponentId: String) {
        val field = when (result) {
            DuelResult.WIN -> "won"
            DuelResult.LOSE -> "lost"
            DuelResult.DRAW -> "draw"
        }
        userRef()?.updateChildren(
            mapOf<String, Any?>(
                "activeMatch" to null,
                "stats/duel/played" to ServerValue.increment(1),
                "stats/duel/$field" to ServerValue.increment(1),
                "versus/$opponentId/played" to ServerValue.increment(1),
                "versus/$opponentId/$field" to ServerValue.increment(1)
            )
        )
    }

    fun markMatchStarted(opponentId: String) {
        userRef()?.child("activeMatch")?.setValue(opponentId)
    }

    // Uygulama maç sürerken kapatıldıysa o maçı kayıp yazar ve true döner
    suspend fun settleAbandonedMatch(): Boolean = try {
        val opponentId = userRef()?.child("activeMatch")?.get()?.awaitResult()
            ?.getValue(String::class.java)
        if (opponentId != null) recordDuel(DuelResult.LOSE, opponentId)
        opponentId != null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    fun observeStats(): Flow<PlayerStats> = observe(statsRef()) { it.toStats() }

    fun observeVersus(opponentId: String): Flow<VersusStats> =
        observe(userRef()?.child("versus/$opponentId")) { it.toVersus() }

    private fun <T> observe(
        ref: DatabaseReference?,
        convert: (DataSnapshot) -> T
    ): Flow<T> = callbackFlow {
        if (ref == null) {
            close()
            return@callbackFlow
        }
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(convert(snapshot))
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

    private fun DataSnapshot.toVersus(): VersusStats = VersusStats(
        played = number("played"),
        won = number("won"),
        lost = number("lost"),
        draw = number("draw")
    )

    private fun DataSnapshot.number(path: String): Int =
        child(path).getValue(Long::class.java)?.toInt() ?: 0
}
