package com.gmail.vondenuelle.denuspend.auth

import com.gmail.vondenuelle.denuspend.R
import com.gmail.vondenuelle.denuspend.data.remote.services.auth.emailLinkErrorRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthActionCodeException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class EmailLinkTest {

    @Test
    fun `AUTH-16 an old or used link says so`() {
        val e = FirebaseAuthActionCodeException("ERROR_EXPIRED_ACTION_CODE", "raw text")
        assertEquals(R.string.error_link_expired, emailLinkErrorRes(e))
    }

    @Test
    fun `AUTH-15 a weak password explains the rules`() {
        val weak = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "raw text", "raw reason")
        assertEquals(R.string.error_password_weak, emailLinkErrorRes(weak))
        assertEquals(
            R.string.error_password_weak,
            emailLinkErrorRes(Exception("An internal error has occurred. [ PASSWORD_DOES_NOT_MEET_REQUIREMENTS:Missing ]"))
        )
    }

    @Test
    fun `AUTH-15 AUTH-16 no internet and unknown errors show friendly text`() {
        assertEquals(R.string.error_no_internet, emailLinkErrorRes(FirebaseNetworkException("raw text")))
        assertEquals(R.string.error_link_generic, emailLinkErrorRes(IllegalArgumentException("raw text")))
    }
}
