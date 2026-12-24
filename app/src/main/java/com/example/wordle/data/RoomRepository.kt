package com.example.wordle.data

import com.example.wordle.model.GameLanguage
import com.example.wordle.model.MatchScore
import com.example.wordle.model.Room
import com.example.wordle.model.RoomError
import com.example.wordle.model.RoomPlayer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class RoomRepository {

    private val auth = FirebaseAuth.getInstance()
    private val rooms = FirebaseDatabase.getInstance().getReference("rooms")

    val myId: String get() = auth.currentUser?.uid.orEmpty()
    private val myName: String get() = auth.currentUser?.displayName.orEmpty()

    // Oda kodunu döner, kurulamazsa null
    suspend fun createRoom(language: GameLanguage, wordLength: Int): String? = try {
        val code = findFreeCode()
        rooms.child(code).setValue(
            mapOf(
                "language" to language.name,
                "wordLength" to wordLength,
                "hostId" to myId,
                "players" to mapOf(myId to mapOf("name" to myName))
            )
        ).awaitResult()
        code
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    // Başarılıysa null, değilse hatanın türü döner
    suspend fun joinRoom(code: String): RoomError? = try {
        val room = rooms.child(code).get().awaitResult()?.toRoom(code)
        when {
            room == null -> RoomError.NOT_FOUND
            room.players.size >= 2 && room.players.none { it.id == myId } -> RoomError.FULL
            else -> {
                rooms.child(code).child("players").child(myId).child("name")
                    .setValue(myName).awaitResult()
                null
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        RoomError.CONNECTION
    }

    // Odadaki her değişikliği canlı iletir, oda silinirse null gelir
    fun observeRoom(code: String): Flow<Room?> = callbackFlow {
        val ref = rooms.child(code)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.toRoom(code))
            }

            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // Bağlantı durumunu izler. Bağlantı koparsa "offline" işaretini Firebase sunucusu koyar,
    // böylece uygulama kapansa bile rakip bunu görür
    fun observeConnection(code: String): Flow<Boolean> = callbackFlow {
        val offline = rooms.child(code).child("players").child(myId).child("offline")
        val connection = FirebaseDatabase.getInstance().getReference(".info/connected")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isConnected = snapshot.getValue(Boolean::class.java) == true
                if (isConnected) {
                    offline.onDisconnect().setValue(true)
                    offline.removeValue()
                }
                trySend(isConnected)
            }

            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        connection.addValueEventListener(listener)
        awaitClose {
            connection.removeEventListener(listener)
            offline.onDisconnect().cancel()
        }
    }

    suspend fun isPlayerInRoom(code: String, playerId: String): Boolean = try {
        rooms.child(code).child("players").child(playerId).get().awaitResult()?.exists() == true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    fun setWord(code: String, word: String) {
        rooms.child(code).child("players").child(myId).child("word").setValue(word)
    }

    fun submitGuess(code: String, index: Int, guess: String, finished: Boolean) {
        val changes = mutableMapOf<String, Any>("guesses/$index" to guess)
        if (finished) changes["finishedAt"] = ServerValue.TIMESTAMP
        rooms.child(code).child("players").child(myId).updateChildren(changes)
    }

    // Yeni raund için kelimeleri ve tahminleri temizler, skoru da aynı anda yazar
    fun resetPlayers(code: String, playerIds: List<String>, score: MatchScore?) {
        val changes = mutableMapOf<String, Any?>()
        playerIds.forEach { id ->
            changes["$id/word"] = null
            changes["$id/guesses"] = null
            changes["$id/finishedAt"] = null
        }
        changes["$myId/score"] = score?.let {
            mapOf("match" to it.match, "won" to it.won, "lost" to it.lost, "draw" to it.draw)
        }
        rooms.child(code).child("players").updateChildren(changes)
    }

    // Odayı kuran çıkarsa oda silinir, diğer oyuncu çıkarsa sadece kendisi silinir
    suspend fun leaveRoom(code: String) {
        try {
            val room = rooms.child(code)
            val hostId = room.child("hostId").get().awaitResult()?.getValue(String::class.java)
            if (hostId == myId) room.removeValue().awaitResult()
            else room.child("players").child(myId).removeValue().awaitResult()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Bağlantı yoksa yapacak bir şey yok
        }
    }

    private suspend fun findFreeCode(): String {
        while (true) {
            val code = (1000..9999).random().toString()
            if (rooms.child(code).get().awaitResult()?.exists() != true) return code
        }
    }

    private fun DataSnapshot.toRoom(code: String): Room? {
        val languageName = child("language").getValue(String::class.java)
        val language = GameLanguage.entries.firstOrNull { it.name == languageName } ?: return null
        val wordLength = child("wordLength").getValue(Int::class.java) ?: return null
        val players = child("players").children.mapNotNull { player ->
            player.key?.let { id ->
                RoomPlayer(
                    id = id,
                    name = player.child("name").getValue(String::class.java).orEmpty(),
                    word = player.child("word").getValue(String::class.java),
                    guesses = player.child("guesses").children
                        .mapNotNull { it.getValue(String::class.java) },
                    finishedAt = player.child("finishedAt").getValue(Long::class.java),
                    score = player.child("score").toScore(),
                    isOffline = player.child("offline").exists()
                )
            }
        }
        return Room(code, language, wordLength, players)
    }

    private fun DataSnapshot.toScore(): MatchScore? {
        if (!exists()) return null
        return MatchScore(
            match = child("match").getValue(Int::class.java) ?: 1,
            won = child("won").getValue(Int::class.java) ?: 0,
            lost = child("lost").getValue(Int::class.java) ?: 0,
            draw = child("draw").getValue(Int::class.java) ?: 0
        )
    }
}
