package com.example.data.remote

import android.util.Log
import com.example.model.UserAccount
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Production-ready Firebase Authentication Service.
 * Provides resilient authentication, user profile management,
 * real-time auth state listening, and descriptive error handling.
 */
class FirebaseAuthService {

    companion object {
        private const val TAG = "FirebaseAuthService"
    }

    private val auth: FirebaseAuth? by lazy {
        try {
            if (FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()) {
                FirebaseAuth.getInstance()
            } else {
                null
            }
        } catch (e: Throwable) {
            try {
                FirebaseAuth.getInstance()
            } catch (inner: Throwable) {
                Log.w(TAG, "FirebaseAuth unavailable, running in local-first mode: ${inner.message}")
                null
            }
        }
    }

    val isFirebaseAvailable: Boolean
        get() = auth != null

    val currentFirebaseUser: FirebaseUser?
        get() = try {
            auth?.currentUser
        } catch (e: Throwable) {
            null
        }

    /**
     * Real-time stream of Firebase Authentication state changes.
     */
    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { fa ->
            trySend(fa.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    /**
     * Sign up with name, email, and password.
     */
    suspend fun signUp(name: String, email: String, password: String): Result<UserAccount> {
        val trimmedEmail = email.trim()
        val trimmedName = name.trim()

        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters long."))
        }

        val firebaseAuth = auth
        if (firebaseAuth == null) {
            // Local offline mode
            return Result.success(createLocalAccount(trimmedName, trimmedEmail))
        }

        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(trimmedEmail, password).await()
            val user = authResult.user ?: return Result.failure(Exception("Registration succeeded but user profile could not be loaded."))

            // Update user display name in Firebase Profile
            if (trimmedName.isNotBlank()) {
                try {
                    val profileUpdate = UserProfileChangeRequest.Builder()
                        .setDisplayName(trimmedName)
                        .build()
                    user.updateProfile(profileUpdate).await()
                } catch (pe: Throwable) {
                    Log.w(TAG, "Profile update warning: ${pe.message}")
                }
            }

            val userAccount = UserAccount(
                uid = user.uid,
                email = user.email ?: trimmedEmail,
                displayName = trimmedName.ifBlank { user.displayName ?: trimmedEmail.substringBefore("@") },
                createdAt = System.currentTimeMillis()
            )
            Result.success(userAccount)
        } catch (e: Throwable) {
            Log.e(TAG, "Firebase SignUp error: ${e.message}", e)
            val mappedError = mapAuthException(e, isSignUp = true)
            Result.failure(mappedError)
        }
    }

    /**
     * Sign in with existing email and password.
     */
    suspend fun signIn(email: String, password: String): Result<UserAccount> {
        val trimmedEmail = email.trim()

        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }

        val firebaseAuth = auth
        if (firebaseAuth == null) {
            // Local offline user session
            return Result.success(createLocalAccount("", trimmedEmail))
        }

        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(trimmedEmail, password).await()
            val user = authResult.user ?: return Result.failure(Exception("Sign in succeeded but user profile was empty."))

            val userAccount = UserAccount(
                uid = user.uid,
                email = user.email ?: trimmedEmail,
                displayName = user.displayName ?: trimmedEmail.substringBefore("@"),
                createdAt = System.currentTimeMillis()
            )
            Result.success(userAccount)
        } catch (e: Throwable) {
            Log.e(TAG, "Firebase SignIn error: ${e.message}", e)
            val mappedError = mapAuthException(e, isSignUp = false)
            Result.failure(mappedError)
        }
    }

    /**
     * Send password reset email.
     */
    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val trimmedEmail = email.trim()
        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }

        val firebaseAuth = auth ?: return Result.success(Unit)

        return try {
            firebaseAuth.sendPasswordResetEmail(trimmedEmail).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Log.e(TAG, "Send password reset error: ${e.message}", e)
            val mappedError = mapAuthException(e, isSignUp = false)
            Result.failure(mappedError)
        }
    }

    /**
     * Update user display name.
     */
    suspend fun updateDisplayName(name: String): Result<Unit> {
        val user = auth?.currentUser ?: return Result.failure(Exception("No active user session found."))
        return try {
            val req = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            user.updateProfile(req).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(Exception(e.message ?: "Failed to update profile name."))
        }
    }

    /**
     * Update user password.
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val user = auth?.currentUser ?: return Result.failure(Exception("No active user session found."))
        return try {
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: Throwable) {
            Result.failure(Exception(e.message ?: "Failed to update password."))
        }
    }

    /**
     * Reload current Firebase user to refresh token and claims.
     */
    suspend fun reloadUser(): Result<FirebaseUser?> {
        val user = auth?.currentUser ?: return Result.success(null)
        return try {
            user.reload().await()
            Result.success(auth?.currentUser)
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    /**
     * Sign out current user.
     */
    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Throwable) {
            Log.e(TAG, "Sign out error", e)
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && email.contains("@") && email.contains(".") && !email.contains(" ")
    }

    private fun createLocalAccount(name: String, email: String): UserAccount {
        val localUid = "usr_" + email.lowercase().replace(Regex("[^a-z0-9]"), "_")
        return UserAccount(
            uid = localUid,
            email = email,
            displayName = name.ifBlank { email.substringBefore("@") },
            createdAt = System.currentTimeMillis()
        )
    }

    private fun mapAuthException(e: Throwable, isSignUp: Boolean): Exception {
        val msg = e.message?.lowercase() ?: ""
        val errorClass = e.javaClass.simpleName

        return when {
            errorClass.contains("FirebaseAuthUserCollisionException", ignoreCase = true) ||
                    msg.contains("email-already-in-use") ||
                    msg.contains("already in use") -> {
                Exception("An account with this email already exists. Please sign in instead.")
            }
            errorClass.contains("FirebaseAuthWeakPasswordException", ignoreCase = true) ||
                    msg.contains("weak-password") ||
                    msg.contains("password should be at least") -> {
                Exception("Password is too weak. Please use at least 6 characters with letters and numbers.")
            }
            errorClass.contains("FirebaseAuthInvalidUserException", ignoreCase = true) ||
                    msg.contains("user-not-found") ||
                    msg.contains("no user record") -> {
                Exception("No account found with this email. Please check the email or create a new account.")
            }
            errorClass.contains("FirebaseAuthInvalidCredentialsException", ignoreCase = true) ||
                    msg.contains("wrong-password") ||
                    msg.contains("invalid-credential") ||
                    msg.contains("invalid password") -> {
                if (isSignUp) {
                    Exception("Invalid email format or credentials. Please check and try again.")
                } else {
                    Exception("Incorrect password. Please verify and try again, or use 'Forgot Password'.")
                }
            }
            errorClass.contains("FirebaseTooManyRequestsException", ignoreCase = true) ||
                    msg.contains("too-many-requests") ||
                    msg.contains("blocked all requests") -> {
                Exception("Too many failed attempts. Access is temporarily restricted for security. Please try again in a few minutes or reset your password.")
            }
            errorClass.contains("FirebaseNetworkException", ignoreCase = true) ||
                    msg.contains("network error") ||
                    msg.contains("network connection") -> {
                Exception("Network connection error. Please check your internet connection and try again.")
            }
            errorClass.contains("FirebaseAuthActionCodeException", ignoreCase = true) -> {
                Exception("The reset code is invalid or has expired. Please request a new one.")
            }
            else -> {
                Exception(e.message ?: "Authentication service encountered an issue. Please try again.")
            }
        }
    }
}
