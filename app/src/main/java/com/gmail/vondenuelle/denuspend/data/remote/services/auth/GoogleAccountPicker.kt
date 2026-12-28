package com.gmail.vondenuelle.denuspend.data.remote.services.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.gmail.vondenuelle.denuspend.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/** Google's account picker (Credential Manager). Used to sign in, and to confirm deleting a Google-only account. */
@Singleton
class GoogleAccountPicker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val credentialManager by lazy { CredentialManager.create(context) }

    /**
     * Opens the picker and returns the chosen account's ID token, which Firebase accepts as a credential.
     * It needs the Activity to draw over. Throws GetCredentialCancellationException when the user closes it.
     * default_web_client_id is generated from google-services.json.
     */
    suspend fun pickIdToken(activity: Context): String {
        val option = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val credential = credentialManager.getCredential(activity, request).credential
        return GoogleIdTokenCredential.createFrom(credential.data).idToken
    }

    // Best effort: a Google error or a slow Play Services must not keep the user signed in to the app
    suspend fun forgetAccount() {
        try {
            withTimeoutOrNull(2_000) {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }
        } catch (e: Exception) {
            Log.e("GoogleAccountPicker", "forgetAccount failed", e)
        }
    }
}
