package com.gmail.vondenuelle.denuspend.ui.auth

import com.gmail.vondenuelle.denuspend.domain.models.UserModel

data class AuthScreenState(
    val name : String = "",
    val nameError : String = "",
    val email : String = "",
    val emailError : String = "",
    val password : String = "",
    val passwordError : String = "",

    val isLoading : Boolean = false,

    val forgotPassEmail : String = "",
    val forgotPassEmailError : String = "",
    val isPasswordResetSent : Boolean = false,

    val isSigningIn : Boolean = false,
    val isSigningUp : Boolean = false,
    val isGoogleSigningIn : Boolean = false,
    val userModel : UserModel? = null,

) {
    // Any sign-in running. Both buttons are off then, so a second one can't start.
    val isBusy : Boolean get() = isSigningIn || isSigningUp || isGoogleSigningIn
}