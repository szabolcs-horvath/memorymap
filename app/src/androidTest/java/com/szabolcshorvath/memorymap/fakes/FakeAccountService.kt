package com.szabolcshorvath.memorymap.fakes

import android.content.Context
import android.content.Intent
import com.szabolcshorvath.memorymap.auth.AccountService
import com.szabolcshorvath.memorymap.auth.DriveAuthorization
import kotlinx.coroutines.CompletableDeferred

/**
 * Sign-in without Google: signing in returns [signInEmail] at once, and Drive access is always granted.
 * The test orchestrator starts a new process for every test, so changes don't leak into the next test.
 */
object FakeAccountService : AccountService {
    const val DEFAULT_EMAIL = "test.user@example.com"

    @Volatile
    var signInEmail: String = DEFAULT_EMAIL

    /** When set, signing in fails with this, the way a cancelled or failed Google sign-in does. */
    @Volatile
    var signInError: Exception? = null

    override suspend fun signIn(activityContext: Context): String = signInError?.let { throw it } ?: signInEmail

    override suspend fun signOut(context: Context) = Unit

    /** When set, a Drive authorization waits for it, as one does while Play services answers. */
    @Volatile
    var authorizationGate: CompletableDeferred<Unit>? = null

    override suspend fun authorizeDrive(context: Context, email: String): DriveAuthorization {
        authorizationGate?.await()
        return DriveAuthorization.Granted
    }

    override fun checkDriveConsentResult(context: Context, data: Intent?) = Unit
}
