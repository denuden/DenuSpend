package com.gmail.vondenuelle.denuspend.data.remote.services.profile

import android.content.Context
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.LoginRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.profile.request.UpdateEmailRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.profile.request.UpdatePasswordRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.profile.request.UpdateProfileRequest
import com.gmail.vondenuelle.denuspend.domain.models.UserModel

interface ProfileService {
    suspend fun getUserProfile() : UserModel
    suspend fun updateUserProfile(request: UpdateProfileRequest)
    suspend fun updateEmail(request : UpdateEmailRequest)
    suspend fun updatePassword(request : UpdatePasswordRequest)
    suspend fun sendEmailVerification()
    suspend fun deleteAccount(request: LoginRequest)
    // Returns the Google ID token to delete with, or null when the user closed the picker
    suspend fun reauthenticateWithGoogle(activity: Context): String?
    suspend fun deleteAccountWithGoogle(idToken: String)
    suspend fun reauthenticateUser(request: LoginRequest)
    suspend fun logout()
    fun syncUserDoc()
}