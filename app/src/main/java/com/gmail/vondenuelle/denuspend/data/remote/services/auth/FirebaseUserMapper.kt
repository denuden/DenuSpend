package com.gmail.vondenuelle.denuspend.data.remote.services.auth

import com.gmail.vondenuelle.denuspend.domain.models.UserModel
import com.gmail.vondenuelle.denuspend.utils.orDefault
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider

fun FirebaseUser.toUserModel() = UserModel(
    uid = uid,
    name = displayName.orDefault(),
    email = email.orDefault(),
    isEmailVerified = isEmailVerified,
    photo = profilePhoto(
        own = photoUrl?.toString(),
        google = providerData.firstOrNull { it.providerId == GoogleAuthProvider.PROVIDER_ID }?.photoUrl?.toString()
    ),
    hasPassword = hasPassword(providerData.map { it.providerId }),
)

// An email account that Google was added to later can have no photo of its own, so it uses the Google one.
// Google's default is 96px, which is blurry on the Profile avatar, so it asks for 400px.
fun profilePhoto(own: String?, google: String?): String =
    (if (own.isNullOrBlank()) google else own).orEmpty().replace("=s96-c", "=s400-c")

// False only for Google-only accounts
fun hasPassword(providerIds: List<String>): Boolean =
    EmailAuthProvider.PROVIDER_ID in providerIds || GoogleAuthProvider.PROVIDER_ID !in providerIds
