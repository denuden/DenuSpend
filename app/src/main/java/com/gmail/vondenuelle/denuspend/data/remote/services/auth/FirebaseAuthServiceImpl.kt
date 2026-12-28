package com.gmail.vondenuelle.denuspend.data.remote.services.auth

import android.content.Context
import android.util.Log
import com.gmail.vondenuelle.denuspend.R
import com.gmail.vondenuelle.denuspend.data.remote.error.CannotLogoutException
import com.gmail.vondenuelle.denuspend.data.remote.error.CannotSendEmailVerification
import com.gmail.vondenuelle.denuspend.data.remote.error.InvalidCredentialsException
import com.gmail.vondenuelle.denuspend.data.remote.error.NoUserException
import com.gmail.vondenuelle.denuspend.data.remote.error.WeakPasswordException
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.EmailRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.LoginRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.RegisterRequest
import com.gmail.vondenuelle.denuspend.domain.models.UserModel
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthServiceImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val googleAccountPicker: GoogleAccountPicker,
    @ApplicationContext private val context: Context,
) : AuthService {

    override suspend fun login(request: LoginRequest): UserModel {
        try {
            // await will suspend until the Firebase task completes
            val result = firebaseAuth.signInWithEmailAndPassword(request.email, request.password)
                .await()

            val user = result.user ?: throw Exception("User is null after login")
            return user.toUserModel()
        } catch (e: FirebaseAuthException) {
            // Firebase-specific errors
            Log.e("Firebase", e.toString())
            // Wrong password, no such account or a disabled one: Firebase's own text is technical ("The supplied auth credential is incorrect…")
            if (e is FirebaseAuthInvalidCredentialsException || e is FirebaseAuthInvalidUserException) {
                throw InvalidCredentialsException(context.getString(R.string.error_wrong_login))
            }
            throw InvalidCredentialsException(e.message ?: "Invalid credentials")
        } catch (e: FirebaseNetworkException) {
            // Offline: Firebase's own text is technical ("A network error (such as timeout, interrupted connection…")
            Log.e("Firebase", e.toString())
            throw Exception(context.getString(R.string.error_no_internet))
        } catch (e: Exception) {
            Log.e("Firebase", e.toString())

            // rethrow error for custom exceptions
            throw e
        }
    }

    // Same path for new and existing users: Firebase creates the account, or opens the one with the same email
    override suspend fun loginWithGoogle(activity: Context): UserModel? {
        try {
            val idToken = googleAccountPicker.pickIdToken(activity)
            val result = firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                .await()

            val user = result.user ?: throw Exception("User is null after login")
            return user.toUserModel()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Firebase", e.toString())
            val message = googleSignInErrorRes(e) ?: return null
            // The next try starts from the picker again
            googleAccountPicker.forgetAccount()
            throw InvalidCredentialsException(context.getString(message))
        }
    }

    override suspend fun register(request: RegisterRequest): UserModel {
        try {
            // await will suspend until the Firebase task completes
            val result =
                firebaseAuth.createUserWithEmailAndPassword(request.email, request.password)
                    .await()

            val user = result.user ?: throw Exception("User is null after login")
            return user.toUserModel()
        } catch (e: FirebaseException) {
            // The project's password policy fails with a raw "PASSWORD_DOES_NOT_MEET_REQUIREMENTS" message, so it gets a readable one
            if (e.localizedMessage?.contains("PASSWORD_DOES_NOT_MEET_REQUIREMENTS") == true) {
                throw WeakPasswordException("Use at least 8 characters with an uppercase letter, a lowercase letter, a number and a symbol.")
            }
            // Firebase-specific errors
            if (e is FirebaseAuthException) throw InvalidCredentialsException(e.localizedMessage ?: "Invalid credentials")
            throw e
        } catch (e: Exception) {
            // rethrow error for custom exceptions
            throw e
        }
    }

    // Emits whether a user is signed in, every time Firebase signs someone in or out.
    // Also emits once right away with the current state when collected.
    override fun observeAuthState(): Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override suspend fun hasUser(): Boolean {
        return try {
            val user = firebaseAuth.currentUser
            user != null
        } catch (e: FirebaseAuthException) {
            // Firebase-specific errors
            throw InvalidCredentialsException(e.localizedMessage ?: "Cannot get current user")
        } catch (e: Exception) {
            // rethrow error for custom exceptions
            throw e
        }
    }

    override suspend fun getCurrentUser(): UserModel {
        try {
            val user = firebaseAuth.currentUser
            if (user != null) {
                user.getIdToken(false).await()
                
                return user.toUserModel()
            } else {
                throw NoUserException()
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            // Firebase no user found
            throw NoUserException(e.localizedMessage ?: "No user is signed in")
        } catch (e: FirebaseAuthException) {
            // Firebase-specific errors
            throw InvalidCredentialsException(e.localizedMessage ?: "Cannot get current user")
        } catch (e: Exception) {
            // rethrow error for custom exceptions
            throw e
        }
    }

    override suspend fun reAuthenticateUser(request: LoginRequest) {
        try {
            val user = firebaseAuth.currentUser

            if (user != null) {
                val credential = EmailAuthProvider
                    .getCredential(request.email, request.password)
                // Prompt the user to re-provide their sign-in credentials
                user.reauthenticate(credential).await()
            } else {
                throw NoUserException()
            }
        } catch (e: FirebaseAuthException) {
            // Firebase-specific errors
            throw InvalidCredentialsException(e.localizedMessage ?: "Invalid credentials")
        } catch (e: Exception) {
            // rethrow error for custom exceptions
            throw e
        }
    }

    override suspend fun sendPasswordReset(request: EmailRequest) {
        try {
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://denu-spend.firebaseapp.com")
                .setHandleCodeInApp(true)
                // Opens this build's app. packageName already has the ".debug" suffix on debug builds.
                .setAndroidPackageName(context.packageName, true, null)
                .build()

            firebaseAuth.sendPasswordResetEmail(request.email, actionCodeSettings).await()
        } catch (e: FirebaseAuthException) {
            // Firebase-specific errors
            throw CannotSendEmailVerification(e.localizedMessage ?: "Send email verification failed")
        } catch (e: Exception) {
            // rethrow error for custom exceptions
            throw e
        }
    }
}