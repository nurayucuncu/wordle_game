package com.example.wordle.data

import com.example.wordle.model.AuthError
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepository {

    // Doğrulama maili telefonun dilinde gönderilir
    private val auth = FirebaseAuth.getInstance().apply { useAppLanguage() }
    private val users = FirebaseDatabase.getInstance().getReference("users")

    // Giriş yapılmamışsa veya e-posta doğrulanmamışsa null döner
    fun currentUsername(): String? = auth.currentUser
        ?.takeIf { it.isEmailVerified }
        ?.let { user -> user.displayName ?: user.email?.substringBefore('@') ?: "" }

    // Başarılıysa null, değilse hatanın türü döner
    suspend fun signIn(email: String, password: String): AuthError? = runAuth {
        auth.signInWithEmailAndPassword(email, password).awaitResult()
        val user = checkNotNull(auth.currentUser)
        if (!user.isEmailVerified) {
            try {
                user.sendEmailVerification().awaitResult()
            } catch (_: FirebaseException) {
                // Kısa sürede çok istek atılırsa gönderilmez, önceki link hâlâ geçerli
            }
            auth.signOut()
            throw EmailNotVerifiedException()
        }
    }

    suspend fun signUp(username: String, email: String, password: String): AuthError? = runAuth {
        auth.createUserWithEmailAndPassword(email, password).awaitResult()
        val user = checkNotNull(auth.currentUser)
        val profile = UserProfileChangeRequest.Builder().setDisplayName(username).build()
        user.updateProfile(profile).awaitResult()
        users.child(user.uid).child("username").setValue(username).awaitResult()
        user.sendEmailVerification().awaitResult()
        auth.signOut()
    }

    fun signOut() = auth.signOut()

    private suspend fun runAuth(block: suspend () -> Unit): AuthError? = try {
        block()
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        when (e) {
            is EmailNotVerifiedException -> AuthError.NOT_VERIFIED
            is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
            is FirebaseAuthUserCollisionException -> AuthError.EMAIL_USED
            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException -> AuthError.CREDENTIALS
            is FirebaseNetworkException -> AuthError.NETWORK
            else -> AuthError.UNKNOWN
        }
    }
}

private class EmailNotVerifiedException : Exception()

// Firebase işlemini coroutine içinde beklemeyi sağlar
private suspend fun <T> Task<T>.awaitResult(): T? = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) cont.resume(task.result)
        else cont.resumeWithException(task.exception ?: IllegalStateException())
    }
}