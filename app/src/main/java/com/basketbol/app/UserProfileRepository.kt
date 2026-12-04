package com.basketbol.app

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val favoriteTeamId: String = "",
    val favoriteTeamName: String = "",
    val favoriteTeamAbbr: String = "",
    val favoriteTeamLogo: String = ""
)

class UserProfileRepository(context: Context) {

    val isFirebaseConfigured: Boolean = try {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    } catch (_: Exception) {
        false
    }

    private fun auth(): FirebaseAuth = FirebaseAuth.getInstance()
    private fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun getCurrentProfile(): UserProfile? {
        if (!isFirebaseConfigured) return null
        val user = auth().currentUser ?: return null
        return loadOrCreateProfile(user)
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val result = auth().signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign-in succeeded without user")
            loadOrCreateProfile(user)
        }
    }

    suspend fun signUpWithEmail(
        displayName: String,
        email: String,
        password: String
    ): Result<UserProfile> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val result = auth().createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign-up succeeded without user")
            val trimmedName = displayName.trim()
            if (trimmedName.isNotEmpty()) {
                user.updateProfile(
                    userProfileChangeRequest { this.displayName = trimmedName }
                ).await()
            }
            val initialProfile = UserProfile(
                uid = user.uid,
                email = user.email.orEmpty(),
                displayName = trimmedName.ifEmpty { user.email?.substringBefore("@").orEmpty() }
            )
            saveProfileToFirestore(initialProfile)
            initialProfile
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<UserProfile> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth().signInWithCredential(credential).await()
            val user = result.user ?: error("Google sign-in succeeded without user")
            loadOrCreateProfile(user)
        }
    }

    suspend fun updateDisplayName(newName: String): Result<UserProfile> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val user = auth().currentUser ?: error("Not signed in")
            val trimmed = newName.trim()
            user.updateProfile(
                userProfileChangeRequest { displayName = trimmed }
            ).await()
            firestore().collection(USERS_COLLECTION)
                .document(user.uid)
                .set(mapOf("displayName" to trimmed), SetOptions.merge())
                .await()
            loadOrCreateProfile(user).copy(displayName = trimmed)
        }
    }

    suspend fun updateFavoriteTeam(team: NbaTeamInfo?): Result<UserProfile> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val user = auth().currentUser ?: error("Not signed in")
            val updates = mapOf(
                "favoriteTeamId" to (team?.id ?: ""),
                "favoriteTeamName" to (team?.displayName ?: ""),
                "favoriteTeamAbbr" to (team?.abbreviation ?: ""),
                "favoriteTeamLogo" to (team?.logos?.firstOrNull()?.href ?: "")
            )
            firestore().collection(USERS_COLLECTION)
                .document(user.uid)
                .set(updates, SetOptions.merge())
                .await()
            loadOrCreateProfile(user).copy(
                favoriteTeamId = team?.id ?: "",
                favoriteTeamName = team?.displayName ?: "",
                favoriteTeamAbbr = team?.abbreviation ?: "",
                favoriteTeamLogo = team?.logos?.firstOrNull()?.href ?: ""
            )
        }
    }

    fun signOut() {
        if (isFirebaseConfigured) {
            auth().signOut()
        }
    }

    suspend fun deleteAccount(): Result<Unit> {
        if (!isFirebaseConfigured) {
            return Result.failure(IllegalStateException("Firebase is not configured"))
        }
        return runCatching {
            val user = auth().currentUser ?: error("Not signed in")
            runCatching {
                firestore().collection(USERS_COLLECTION).document(user.uid).delete().await()
            }
            user.delete().await()
        }
    }

    private suspend fun loadOrCreateProfile(user: FirebaseUser): UserProfile {
        val docRef = firestore().collection(USERS_COLLECTION).document(user.uid)
        val snapshot = runCatching { docRef.get().await() }.getOrNull()
        if (snapshot != null && snapshot.exists()) {
            return UserProfile(
                uid = user.uid,
                email = snapshot.getString("email") ?: user.email.orEmpty(),
                displayName = snapshot.getString("displayName")
                    ?.takeIf { it.isNotBlank() }
                    ?: user.displayName
                    ?: user.email?.substringBefore("@").orEmpty(),
                favoriteTeamId = snapshot.getString("favoriteTeamId").orEmpty(),
                favoriteTeamName = snapshot.getString("favoriteTeamName").orEmpty(),
                favoriteTeamAbbr = snapshot.getString("favoriteTeamAbbr").orEmpty(),
                favoriteTeamLogo = snapshot.getString("favoriteTeamLogo").orEmpty()
            )
        }

        val fallbackProfile = UserProfile(
            uid = user.uid,
            email = user.email.orEmpty(),
            displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@").orEmpty()
        )
        runCatching { saveProfileToFirestore(fallbackProfile) }
        return fallbackProfile
    }

    private suspend fun saveProfileToFirestore(profile: UserProfile) {
        val payload = mapOf(
            "uid" to profile.uid,
            "email" to profile.email,
            "displayName" to profile.displayName,
            "favoriteTeamId" to profile.favoriteTeamId,
            "favoriteTeamName" to profile.favoriteTeamName,
            "favoriteTeamAbbr" to profile.favoriteTeamAbbr,
            "favoriteTeamLogo" to profile.favoriteTeamLogo
        )
        firestore().collection(USERS_COLLECTION)
            .document(profile.uid)
            .set(payload, SetOptions.merge())
            .await()
    }

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}
