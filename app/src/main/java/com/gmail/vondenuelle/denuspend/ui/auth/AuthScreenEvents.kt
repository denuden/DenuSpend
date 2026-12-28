package com.gmail.vondenuelle.denuspend.ui.auth

import android.content.Context
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.EmailRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.LoginRequest
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.RegisterRequest

sealed class AuthScreenEvents {
    data class OnChangeEmailField(val value: String) : AuthScreenEvents()
    data class OnChangePasswordField(val value: String) : AuthScreenEvents()
    data class OnChangeNameField(val value: String) : AuthScreenEvents()

    data class OnLoginWithEmailAndPassword(val request : LoginRequest) : AuthScreenEvents()
    data class OnRegisterWithEmailAndPassword(val request : RegisterRequest) : AuthScreenEvents()
    // The Google picker needs the Activity to draw over. It is only passed through, never stored.
    data class OnLoginWithGoogle(val activity : Context) : AuthScreenEvents()
    data class OnSendPasswordReset(val value : EmailRequest) : AuthScreenEvents()
    data class OnChangeForgotPassEmailField(val value: String) : AuthScreenEvents()
    //    Navigation
    object OnNavigateToRegister : AuthScreenEvents()
    object OnNavigateToLogin : AuthScreenEvents()
    object OnNavigateToForgotPassword : AuthScreenEvents()
    object OnNavigateBack : AuthScreenEvents()
}