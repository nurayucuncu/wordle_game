package com.example.wordle.data

import com.example.wordle.model.Invite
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

// Davetler invites/{davet edilen}/{davet eden} altında durur
class InviteRepository {

    private val auth = FirebaseAuth.getInstance()
    private val root = FirebaseDatabase.getInstance().getReference()

    private val myId: String get() = auth.currentUser?.uid.orEmpty()
    private val myName: String get() = auth.currentUser?.displayName.orEmpty()

    fun send(friendId: String, code: String) {
        root.child("invites/$friendId/$myId")
            .setValue(mapOf("name" to myName, "code" to code))
    }

    // Oda kapanınca gönderdiğim daveti geri çeker
    fun withdraw(friendId: String) {
        root.child("invites/$friendId/$myId").removeValue()
    }

    // Kabul ya da reddedilen daveti siler
    fun dismiss(invite: Invite) {
        root.child("invites/$myId/${invite.fromId}").removeValue()
    }

    // Bana gelen davetleri canlı dinler, odası kapanmış olanları göstermez
    fun observeInvites(): Flow<List<Invite>> = observeAll().map { invites ->
        invites.filter { isRoomOpen(it) }
    }

    private fun observeAll(): Flow<List<Invite>> = callbackFlow {
        val ref = root.child("invites/$myId")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { it.toInvite() })
            }

            override fun onCancelled(error: DatabaseError) {
                close()
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private suspend fun isRoomOpen(invite: Invite): Boolean = try {
        val sender = root.child("rooms/${invite.code}/players/${invite.fromId}").get().awaitResult()
        sender?.child("name")?.exists() == true && !sender.child("offline").exists()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    private fun DataSnapshot.toInvite(): Invite? {
        val fromId = key ?: return null
        val code = child("code").getValue(String::class.java) ?: return null
        val name = child("name").getValue(String::class.java).orEmpty()
        return Invite(fromId, name, code)
    }
}
