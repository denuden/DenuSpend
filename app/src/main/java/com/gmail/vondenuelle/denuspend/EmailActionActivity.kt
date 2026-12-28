package com.gmail.vondenuelle.denuspend

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Password
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import com.gmail.vondenuelle.denuspend.data.remote.models.auth.request.LoginRequest
import com.gmail.vondenuelle.denuspend.data.remote.services.auth.emailLinkErrorRes
import com.gmail.vondenuelle.denuspend.data.storage.UserPreferences
import com.gmail.vondenuelle.denuspend.ui.auth.AuthScreenEvents
import com.gmail.vondenuelle.denuspend.ui.common.components.AppTextField
import com.gmail.vondenuelle.denuspend.ui.theme.DenuSpendTheme
import com.google.firebase.auth.ActionCodeResult
import com.google.firebase.auth.ActionCodeUrl
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject


@AndroidEntryPoint
class EmailActionActivity : ComponentActivity() {
    @Inject
    lateinit var firebaseAuth: FirebaseAuth
    @Inject
    lateinit var dataStore: DataStore<UserPreferences>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uri = intent?.getStringExtra(URI)

        setContent {
            DenuSpendTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (uri != null && uri.isNotBlank()) {
                        val outerUri = uri.toUri()
                        val encodedInnerLink = outerUri.getQueryParameter("link")
                        val decodedInnerLink = encodedInnerLink?.let {
                            Uri.decode(it)
                        }
                        val actionUri = decodedInnerLink?.toUri()

                        AuthActionScreen(
                            actionUri,
                            firebaseAuth,
                            dataStore
                        ) {
                            // After handling, navigate back to main or finish
                            finish()
                        }
                    } else {
                        Text(stringResource(R.string.error_link_generic))
                    }
                }
            }
        }
    }


    companion object {
        const val URI = "URI"
        fun newIntent(context: Context, uri: String): Intent {
            val intent = Intent(context, EmailActionActivity::class.java)
            return intent.apply {
                putExtra(URI, uri)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AuthActionScreen(
    actionUri: Uri?,
    firebaseAuth: FirebaseAuth,
    dataStore: DataStore<UserPreferences>,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    val mode = actionUri?.getQueryParameter("mode")
    val oobCode = actionUri?.getQueryParameter("oobCode")


    Column(
        modifier = Modifier.safeContentPadding()
    ) {
        when (mode) {
            "verifyEmail" -> {
                LaunchedEffect(Unit) {
                    val message = try {
                        firebaseAuth.applyActionCode(oobCode.orEmpty()).await()
                        refreshVerified(firebaseAuth, dataStore)
                        R.string.email_link_verified
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        emailLinkErrorRes(e)
                    }
                    Toast.makeText(context, context.getString(message), Toast.LENGTH_LONG).show()
                    onComplete()
                }
                EmailLinkProgress()
            }

            "verifyAndChangeEmail" -> {
                LaunchedEffect(Unit) {
                    val message = try {
                        firebaseAuth.applyActionCode(oobCode.orEmpty()).await()
                        refreshVerified(firebaseAuth, dataStore)
                        R.string.email_link_changed
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        emailLinkErrorRes(e)
                    }
                    Toast.makeText(context, context.getString(message), Toast.LENGTH_LONG).show()
                    onComplete()
                }
                EmailLinkProgress()
            }

            "resetPassword" -> {
                var newPassword by remember { mutableStateOf("") }
                var passwordError by remember { mutableStateOf("") }
                var isSaving by remember { mutableStateOf(false) }
                val onReset = {
                    // Trimmed like Login does, or a space at the end would lock the user out
                    val password = newPassword.trim()
                    if (password.isEmpty()) {
                        passwordError = context.getString(R.string.error_password_required)
                    } else if (!isSaving) {
                        isSaving = true
                        scope.launch {
                            try {
                                firebaseAuth.confirmPasswordReset(oobCode.orEmpty(), password).await()
                                Toast.makeText(context, context.getString(R.string.email_link_password_reset), Toast.LENGTH_LONG).show()
                                onComplete()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                passwordError = context.getString(emailLinkErrorRes(e))
                            }
                            isSaving = false
                        }
                    }
                }

                Column {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.height(56.dp)
                    ) {
                        IconButton(
                            onClick = {
                                onComplete()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                    ) {
                        AppTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                passwordError = ""
                            },
                            label = stringResource(R.string.lbl_new_password),
                            placeholder = stringResource(R.string.hint_password_reset),
                            leadingIcon = Icons.Filled.Password,
                            error = passwordError,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onImeAction = { onReset() },
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onReset() },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraLarge,
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            contentPadding = PaddingValues(vertical = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                stringResource(R.string.btn_reset_password).uppercase(),
                            )
                        }
                    }

                }
            }

            else -> {
                Text(stringResource(R.string.error_link_generic))
            }
        }
    }


}

// Best effort: the link already worked. The user may be signed out, and changing the email ends the session,
// so the app asks to sign in again the next time it loads the profile.
private suspend fun refreshVerified(firebaseAuth: FirebaseAuth, dataStore: DataStore<UserPreferences>) {
    try {
        val user = firebaseAuth.currentUser ?: return
        user.reload().await()
        dataStore.updateData { it.copy(isEmailVerified = user.isEmailVerified) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("EmailActionActivity", "refreshVerified failed", e)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmailLinkProgress() {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(16.dp),
    ) {
        ContainedLoadingIndicator()
        Spacer(modifier = Modifier.padding(6.dp))
        Text(stringResource(R.string.email_link_verifying))
    }
}
