package com.gmail.vondenuelle.denuspend.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.gmail.vondenuelle.denuspend.R
import com.gmail.vondenuelle.denuspend.data.remote.services.auth.googleSignInErrorRes
import com.gmail.vondenuelle.denuspend.data.remote.services.auth.hasPassword
import com.gmail.vondenuelle.denuspend.data.remote.services.auth.profilePhoto
import com.gmail.vondenuelle.denuspend.ui.auth.AuthScreenState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoogleSignInTest {

    @Test
    fun `AUTH-3 closing the picker shows no message`() {
        assertNull(googleSignInErrorRes(GetCredentialCancellationException("closed")))
    }

    @Test
    fun `AUTH-4 any running sign-in makes the screen busy`() {
        assertFalse(AuthScreenState().isBusy)
        assertTrue(AuthScreenState(isGoogleSigningIn = true).isBusy)
        assertTrue(AuthScreenState(isSigningIn = true).isBusy)
        assertTrue(AuthScreenState(isSigningUp = true).isBusy)
    }

    @Test
    fun `AUTH-5 no Google account on the phone has its own message`() {
        assertEquals(R.string.error_google_no_account, googleSignInErrorRes(NoCredentialException("none")))
    }

    @Test
    fun `AUTH-5 an unknown error falls back to the friendly message`() {
        assertEquals(R.string.error_google_generic, googleSignInErrorRes(IllegalStateException("raw text")))
    }

    @Test
    fun `AUTH-10 the account's own photo wins over the Google one`() {
        assertEquals("content://mine", profilePhoto("content://mine", "https://google/photo"))
    }

    @Test
    fun `AUTH-10 the Google photo is used when the account has none, in a bigger size`() {
        assertEquals("https://google/photo=s400-c", profilePhoto(null, "https://google/photo=s96-c"))
        assertEquals("https://google/photo=s400-c", profilePhoto("", "https://google/photo=s96-c"))
    }

    @Test
    fun `AUTH-10 no photo anywhere is empty, so the placeholder shows`() {
        assertEquals("", profilePhoto(null, null))
    }

    @Test
    fun `AUTH-12 only a Google-only account has no password`() {
        assertFalse(hasPassword(listOf("firebase", "google.com")))
        assertTrue(hasPassword(listOf("firebase", "password")))
        assertTrue(hasPassword(listOf("firebase", "google.com", "password")))
    }
}
