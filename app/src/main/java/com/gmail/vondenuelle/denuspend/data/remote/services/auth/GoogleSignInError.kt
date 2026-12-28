package com.gmail.vondenuelle.denuspend.data.remote.services.auth

import androidx.annotation.StringRes
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.gmail.vondenuelle.denuspend.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

/**
 * The message to show for a failed Google sign-in, or null when the user just closed the picker.
 * Android can also report a setup mistake (e.g. a missing SHA-1) as cancelled, and then nothing shows.
 */
@StringRes
fun googleSignInErrorRes(e: Exception): Int? = when (e) {
    is GetCredentialCancellationException -> null
    is NoCredentialException -> R.string.error_google_no_account
    is FirebaseNetworkException -> R.string.error_no_internet
    is FirebaseAuthUserCollisionException -> R.string.error_google_use_password
    is FirebaseAuthException -> when (e.errorCode) {
        "ERROR_USER_DISABLED" -> R.string.error_account_disabled
        // Only when confirming a delete: the chosen Google account isn't the signed in one
        "ERROR_USER_MISMATCH", "ERROR_USER_NOT_FOUND" -> R.string.error_google_different_account
        else -> R.string.error_google_generic
    }
    else -> R.string.error_google_generic
}
