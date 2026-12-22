package com.szabolcshorvath.memorymap.backup

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.szabolcshorvath.memorymap.appContainer
import com.szabolcshorvath.memorymap.data.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

/**
 * Automatic backups run in the background through WorkManager, so they survive the screen (and the
 * process) that asked for them. Every change calls [schedule]; a burst of changes (reordering, several
 * saves) leads to a single upload [debounceSeconds] after the last one, once there is a network.
 */
object AutomaticBackups {
    const val UNIQUE_WORK_NAME = "automatic_backup"

    /** How long after the last change the backup starts. A UI test shortens it, so it doesn't wait 15 seconds. */
    @VisibleForTesting
    @Volatile
    internal var debounceSeconds = DEBOUNCE_SECONDS

    private const val DEBOUNCE_SECONDS = 15L
    private const val RETRY_BACKOFF_MINUTES = 1L
    internal const val MAX_ATTEMPTS = 5

    /**
     * Schedules an automatic backup. Replaces a pending one, which restarts the debounce delay, and also a
     * running one: its snapshot may already miss the newest change, and the replacement backs that up.
     * Does nothing when no user is signed in (checked when the backup runs).
     */
    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.REPLACE, request())
    }

    /**
     * After an automatic backup that gave up ([AppPreferences.automaticBackupFailed]): makes sure another one is
     * scheduled, keeping one that is pending or running already. Called when the app starts, so a failure doesn't wait
     * for the next change (DATA-17).
     */
    suspend fun retryIfFailed(context: Context) {
        if (!context.appContainer.preferences.automaticBackupFailed.first()) return
        WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.KEEP, request())
    }

    /**
     * The automatic backup's state, for showing it in the UI. A failure shows until a backup succeeds, also after
     * WorkManager has forgotten the failed run.
     */
    fun status(context: Context): Flow<AutomaticBackupStatus> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME)
            .combine(context.appContainer.preferences.automaticBackupFailed) { infos, failed ->
                statusOf(infos.map { it.state }, failed)
            }
            .distinctUntilChanged()

    internal fun request(): OneTimeWorkRequest = OneTimeWorkRequestBuilder<AutomaticBackupWorker>()
        .setInitialDelay(debounceSeconds, TimeUnit.SECONDS)
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_BACKOFF_MINUTES, TimeUnit.MINUTES)
        .build()

    /** [failed]: the last automatic backup gave up ([AppPreferences.automaticBackupFailed]). */
    internal fun statusOf(states: Collection<WorkInfo.State>, failed: Boolean = false): AutomaticBackupStatus = when {
        WorkInfo.State.RUNNING in states -> AutomaticBackupStatus.RUNNING
        states.any { it == WorkInfo.State.ENQUEUED || it == WorkInfo.State.BLOCKED } -> AutomaticBackupStatus.PENDING
        failed || WorkInfo.State.FAILED in states -> AutomaticBackupStatus.FAILED
        else -> AutomaticBackupStatus.IDLE
    }
}

enum class AutomaticBackupStatus { IDLE, PENDING, RUNNING, FAILED }

enum class AutomaticBackupOutcome { SUCCEEDED, NOT_SIGNED_IN, RETRY, FAILED }

class AutomaticBackupWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val outcome = applicationContext.appContainer.backupManager.runAutomaticBackup()
        val retries = outcome == AutomaticBackupOutcome.RETRY && runAttemptCount + 1 < AutomaticBackups.MAX_ATTEMPTS
        val gaveUp = outcome == AutomaticBackupOutcome.FAILED || (outcome == AutomaticBackupOutcome.RETRY && !retries)
        // A success clears the mark itself (BackupManager.performBackup); with nobody signed in, nothing is missing.
        val preferences = applicationContext.appContainer.preferences
        if (gaveUp) preferences.setAutomaticBackupFailed(true)
        if (outcome == AutomaticBackupOutcome.NOT_SIGNED_IN) preferences.setAutomaticBackupFailed(false)
        return when {
            gaveUp -> Result.failure()
            retries -> Result.retry()
            else -> Result.success()
        }
    }
}
