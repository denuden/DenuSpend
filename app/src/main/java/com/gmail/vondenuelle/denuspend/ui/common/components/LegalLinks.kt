package com.gmail.vondenuelle.denuspend.ui.common.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gmail.vondenuelle.denuspend.R
import com.gmail.vondenuelle.denuspend.ui.theme.DenuSpendTheme

// The pages are in web/denu-spend-public. Google Play and Google sign-in link to the same addresses.
const val PRIVACY_POLICY_URL = "https://denu-spend.web.app/privacy"
const val TERMS_URL = "https://denu-spend.web.app/terms"

// openUri throws when the phone has no browser
fun UriHandler.openPage(url: String, context: Context) {
    try {
        openUri(url)
    } catch (_: IllegalArgumentException) {
        Toast.makeText(context, context.getString(R.string.error_no_browser), Toast.LENGTH_SHORT).show()
    }
}

// Shown under Login and Register
@Composable
fun LegalLinks(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        TextButton(onClick = { uriHandler.openPage(PRIVACY_POLICY_URL, context) }) {
            Text(stringResource(R.string.lbl_privacy_policy), style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = { uriHandler.openPage(TERMS_URL, context) }) {
            Text(stringResource(R.string.lbl_terms), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview
@Composable
private fun LegalLinksPreview() {
    DenuSpendTheme {
        LegalLinks()
    }
}
