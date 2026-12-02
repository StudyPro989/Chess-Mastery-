package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

data class LocalStudentSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val skillLevel: String
)

private const val PREFS_LOCAL_AUTH = "chess_mastery_local_auth"
private const val KEY_ACTIVE_UID = "active_uid"
private const val KEY_ACTIVE_NAME = "active_name"
private const val KEY_ACTIVE_EMAIL = "active_email"
private const val KEY_ACTIVE_LEVEL = "active_level"

fun getLocalSession(context: Context): LocalStudentSession? {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_LOCAL_AUTH, Context.MODE_PRIVATE)
    val uid = prefs.getString(KEY_ACTIVE_UID, null)?.trim().orEmpty()
    val name = prefs.getString(KEY_ACTIVE_NAME, null)?.trim().orEmpty()
    if (uid.isBlank() || name.isBlank()) return null
    return LocalStudentSession(
        userId = uid,
        displayName = name,
        email = prefs.getString(KEY_ACTIVE_EMAIL, "").orEmpty(),
        skillLevel = prefs.getString(KEY_ACTIVE_LEVEL, "Beginner").orEmpty().ifBlank { "Beginner" }
    )
}

fun saveLocalSignUp(
    context: Context,
    name: String,
    email: String,
    skillLevel: String
): LocalStudentSession {
    val cleanName = name.trim().take(60).ifBlank { "Academy Student" }
    val cleanEmail = email.trim().take(120)
    val cleanLevel = skillLevel.trim().ifBlank { "Beginner" }
    val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(16).ifBlank { "student" }
    val uid = "local_${slug}_${UUID.randomUUID().toString().take(6)}"
    context.applicationContext.getSharedPreferences(PREFS_LOCAL_AUTH, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_ACTIVE_UID, uid)
        .putString(KEY_ACTIVE_NAME, cleanName)
        .putString(KEY_ACTIVE_EMAIL, cleanEmail)
        .putString(KEY_ACTIVE_LEVEL, cleanLevel)
        .apply()
    return LocalStudentSession(uid, cleanName, cleanEmail, cleanLevel)
}

fun clearLocalSession(context: Context) {
    context.applicationContext.getSharedPreferences(PREFS_LOCAL_AUTH, Context.MODE_PRIVATE)
        .edit()
        .remove(KEY_ACTIVE_UID)
        .remove(KEY_ACTIVE_NAME)
        .remove(KEY_ACTIVE_EMAIL)
        .remove(KEY_ACTIVE_LEVEL)
        .apply()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (FirebaseApp.getApps(context.applicationContext).isEmpty()) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (FirebaseApp.getApps(context.applicationContext).isEmpty()) {
        onAuthError("Firebase is not configured in this build (missing google-services.json).")
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val activityContext = context.findActivity() ?: context
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = try {
                credentialManager.getCredential(activityContext, primaryRequest).credential
            } catch (noCred: NoCredentialException) {
                Log.w("Auth", "Primary Google Sign-In returned NoCredentialException; retrying with GetGoogleIdOption", noCred)
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activityContext, fallbackRequest).credential
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google account available on device for CredentialManager", e)
            onAuthError("No Google account found on this device. Please add a Google account in Android Settings -> Accounts and try again.")
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e("Auth", "Credential Manager provider configuration issue", e)
            onAuthError("Google Play Services Credential Manager is unavailable or needs updating on this device.")
        } catch (e: GetCredentialUnsupportedException) {
            Log.e("Auth", "Credential Manager unsupported on this device", e)
            onAuthError("Google Sign-In via Credential Manager is not supported on this device or emulator image.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager sign-in error (${e.type})", e)
            onAuthError(e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: e.localizedMessage ?: "Google Sign-In failed (${e.type}).")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please check Google Play Services and try again.")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

private fun resolveDefaultWebClientId(context: Context): String? {
    return runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.trim()
        ?.takeIf { it.isNotBlank() }
}
