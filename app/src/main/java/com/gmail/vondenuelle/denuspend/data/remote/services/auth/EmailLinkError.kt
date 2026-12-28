package com.gmail.vondenuelle.denuspend.data.remote.services.auth

import androidx.annotation.StringRes
import com.gmail.vondenuelle.denuspend.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthActionCodeException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// The message for a verify, change email or reset password link that failed
@StringRes
fun emailLinkErrorRes(e: Exception): Int = when {
    e is FirebaseNetworkException -> R.string.error_no_internet
    e is FirebaseAuthActionCodeException -> R.string.error_link_expired
    // The project's password policy arrives as a plain FirebaseException with this in its text
    e is FirebaseAuthWeakPasswordException ||
            e.message.orEmpty().contains("PASSWORD_DOES_NOT_MEET_REQUIREMENTS") -> R.string.error_password_weak
    else -> R.string.error_link_generic
}
