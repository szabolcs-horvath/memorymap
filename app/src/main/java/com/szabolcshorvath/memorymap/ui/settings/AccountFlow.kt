package com.szabolcshorvath.memorymap.ui.settings

import android.app.Activity
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.common.api.ApiException
import com.szabolcshorvath.memorymap.AppServices
import com.szabolcshorvath.memorymap.R
import com.szabolcshorvath.memorymap.auth.DriveAuthorization
import com.szabolcshorvath.memorymap.auth.SignInNotConfiguredException
import com.szabolcshorvath.memorymap.ui.common.LocalMessages
import com.szabolcshorvath.memorymap.ui.common.Messages
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Signing in and out, and Drive access, for Settings: what needs the activity (Credential Manager's account picker,
 * Drive's consent screen). The state they lead to is [viewModel]'s. Get it with [rememberAccountFlow].
 */
@Stable
class AccountFlow internal constructor(
    private val activity: Activity,
    private val scope: CoroutineScope,
    private val viewModel: SettingsViewModel,
    private val consentLauncher: ManagedActivityResultLauncher<IntentSenderRequest, ActivityResult>,
    private val messages: Messages,
) {
    // Credential Manager throws many kinds of exception: each is logged for "Send logs", and the user gets plain words.
    @Suppress("TooGenericExceptionCaught")
    fun signIn() {
        val busy = viewModel.startBusy(activity.getString(R.string.signing_in))
        scope.launch {
            try {
                val email = AppServices.accounts.signIn(activity)
                viewModel.signedIn(email)
                requestDriveAuthorization(isBackup = false, email = email)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                signInFailed(e)
            } finally {
                viewModel.endBusy(busy)
            }
        }
    }

    private fun signInFailed(e: Exception) {
        when (e) {
            is SignInNotConfiguredException -> {
                Log.e(TAG, "Sign in is not configured", e)
                say(R.string.sign_in_not_configured)
            }

            // The user closed the account picker: nothing to tell them.
            is GetCredentialCancellationException -> Log.i(TAG, "Sign in cancelled")

            is NoCredentialException -> {
                Log.w(TAG, "Sign in failed: no account", e)
                say(R.string.sign_in_no_account)
            }

            else -> {
                Log.e(TAG, "Sign in failed", e)
                say(R.string.sign_in_failed)
            }
        }
    }

    fun signOut() {
        scope.launch {
            AppServices.accounts.signOut(activity)
            viewModel.signedOut()
        }
    }

    fun backUpNow() = requestDriveAuthorization(isBackup = true)

    /**
     * Asks for Drive access again, then reloads the list: on the consent screen the failed call came with, or else as
     * the app usually does (which may find that access was granted meanwhile, or show the consent screen itself).
     */
    fun allowDriveAccess() {
        val consent = viewModel.driveConsent()
        if (consent != null) {
            viewModel.startDriveAuthorization(forBackup = false)
            consentLauncher.launch(IntentSenderRequest.Builder(consent).build())
        } else {
            requestDriveAuthorization(isBackup = false)
        }
    }

    /** [email]: the account to authorize, the signed-in one unless the user just signed in. */
    // Play services throws many kinds of exception: the cause is logged for "Send logs".
    @Suppress("TooGenericExceptionCaught")
    private fun requestDriveAuthorization(isBackup: Boolean, email: String? = viewModel.uiState.value.email) {
        if (email == null) {
            viewModel.onDriveAuthorization(granted = false)
            return
        }
        viewModel.startDriveAuthorization(forBackup = isBackup)
        scope.launch {
            try {
                when (val authorization = AppServices.accounts.authorizeDrive(activity, email)) {
                    DriveAuthorization.Granted -> viewModel.onDriveAuthorization(granted = true)

                    is DriveAuthorization.NeedsConsent ->
                        consentLauncher.launch(IntentSenderRequest.Builder(authorization.intentSender).build())
                }
            } catch (e: CancellationException) {
                // The activity was recreated while Play services answered: the screen stops waiting for it.
                viewModel.onDriveAuthorization(granted = false)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to authorize", e)
                viewModel.onDriveAuthorization(granted = false)
            }
        }
    }

    private fun say(@StringRes text: Int) = messages.show(text, long = true)

    internal companion object {
        const val TAG = "AccountFlow"
    }
}

/** The [AccountFlow] of Settings' [viewModel]. */
@Composable
fun rememberAccountFlow(viewModel: SettingsViewModel): AccountFlow {
    val activity = checkNotNull(LocalActivity.current) { "Settings must be shown in an activity" }
    val scope = rememberCoroutineScope()
    val messages = LocalMessages.current
    val consent = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        try {
            AppServices.accounts.checkDriveConsentResult(activity, result.data)
            viewModel.onDriveAuthorization(granted = true)
        } catch (e: ApiException) {
            Log.e(AccountFlow.TAG, "Authorization failed", e)
            viewModel.onDriveAuthorization(granted = false)
        }
    }
    return remember(activity, scope, viewModel, consent, messages) { AccountFlow(activity, scope, viewModel, consent, messages) }
}
