package com.example.wordle.data

import com.example.wordle.model.Friend
import com.example.wordle.model.FriendError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

// friendCodes/{kod}          -> kodun sahibi
// friends/{kullanıcı}/{arkadaş} -> arkadaşlığı kuran kod
// users/{kullanıcı}/profile  -> arkadaşların görebildiği isim ve kod
class FriendsRepository {

    private val auth = FirebaseAuth.getInstance()
    private val root = FirebaseDatabase.getInstance().getReference()

    private val myId: String get() = auth.currentUser?.uid.orEmpty()
    private val myName: String get() = auth.currentUser?.displayName.orEmpty()

    // Arkadaş kodunu döner, ilk açılışta yeni kod oluşturur. Hata olursa null
    suspend fun getMyCode(): String? = try {
        val saved = root.child("users/$myId/profile/code").get().awaitResult()
            ?.getValue(String::class.java)
        saved ?: createCode()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    private suspend fun createCode(): String {
        val code = findFreeCode()
        root.updateChildren(
            mapOf<String, Any>(
                "friendCodes/$code" to myId,
                "users/$myId/profile" to mapOf("name" to myName, "code" to code)
            )
        ).awaitResult()
        return code
    }

    private suspend fun findFreeCode(): String {
        while (true) {
            val code = (10_000_000..99_999_999).random().toString()
            if (root.child("friendCodes/$code").get().awaitResult()?.exists() != true) return code
        }
    }

    // Başarılıysa null, değilse hatanın türü döner
    suspend fun addFriend(code: String): FriendError? = try {
        val friendId = root.child("friendCodes/$code").get().awaitResult()
            ?.getValue(String::class.java)
        when {
            friendId == null -> FriendError.NOT_FOUND
            friendId == myId -> FriendError.SELF
            root.child("friends/$myId/$friendId").get().awaitResult()?.exists() == true ->
                FriendError.ALREADY_ADDED
            else -> {
                // İki tarafın listesi tek seferde yazılır
                root.updateChildren(
                    mapOf<String, Any>(
                        "friends/$myId/$friendId" to code,
                        "friends/$friendId/$myId" to code
                    )
                ).awaitResult()
                null
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FriendError.CONNECTION
    }

    fun removeFriend(friendId: String) {
        root.updateChildren(
            mapOf<String, Any?>(
                "friends/$myId/$friendId" to null,
                "friends/$friendId/$myId" to null
            )
        )
    }

    // Arkadaş listesini canlı dinler
    fun observeFriends(): Flow<List<Friend>> = observeFriendIds().map { ids ->
        ids.map { id -> Friend(id, loadName(id)) }.sortedBy { it.name.lowercase() }
    }

    private fun observeFriendIds(): Flow<List<String>> = callbackFlow {
        val ref = root.child("friends/$myId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { it.key })
            }

            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private suspend fun loadName(id: String): String = try {
        root.child("users/$id/profile/name").get().awaitResult()
            ?.getValue(String::class.java) ?: UNKNOWN_NAME
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        UNKNOWN_NAME
    }

    private companion object {
        const val UNKNOWN_NAME = "?"
    }
}
