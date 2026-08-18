package com.example.data

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.model.UserProfile
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w("FirebaseAuthManager", "Firebase Auth init warning: ${e.message}")
        null
    }

    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        if (auth == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    suspend fun signInWithGoogleCredential(
        context: Context,
        serverClientId: String = "827081010584-dummy.apps.googleusercontent.com"
    ): Result<FirebaseUser?> {
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId).build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context = context, request = request)
            val credential = result.credential

            if (credential is androidx.credentials.CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth?.signInWithCredential(authCredential)?.await()
                Result.success(authResult?.user)
            } else {
                Result.failure(Exception("Unsupported credential type: ${credential.type}"))
            }
        } catch (e: GetCredentialException) {
            Log.e("FirebaseAuthManager", "Credential error: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Sign-in error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signInWithEmailDemo(name: String, email: String): UserProfile {
        return UserProfile(
            uid = auth?.currentUser?.uid ?: "user_${System.currentTimeMillis() % 10000}",
            email = email.ifEmpty { "foodie.lover@example.com" },
            displayName = name.ifEmpty { "Foodie Gourmet" },
            photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80",
            savedAddresses = SampleData.sampleAddresses
        )
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Error signing out: ${e.message}")
        }
    }
}
