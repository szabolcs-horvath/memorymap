package com.szabolcshorvath.memorymap.backup

import android.content.Context
import androidx.room.Room
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.szabolcshorvath.memorymap.AppServices
import com.szabolcshorvath.memorymap.appContainer
import com.szabolcshorvath.memorymap.data.MemoryMapDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import tech.apter.junit.jupiter.robolectric.RobolectricExtension
import java.io.File
import java.io.IOException
import com.google.api.services.drive.model.File as DriveFile

/**
 * An automatic backup that gives up is remembered until a backup succeeds, because WorkManager forgets the failed run
 * after a day (DATA-17).
 */
@ExtendWith(RobolectricExtension::class)
class AutomaticBackupFailureTest {

    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val preferences get() = context.appContainer.preferences
    private val storage = UploadOnly()
    private val realStorage = AppServices.backupStorage

    @BeforeEach
    fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        // Each test has app files of its own, while the app's database object is the first test's for the whole run:
        // this test's files get a database too, for the backup to copy.
        Room.databaseBuilder(context, MemoryMapDatabase::class.java, MemoryMapDatabase.DB_NAME).build().apply {
            openHelper.writableDatabase
            close()
        }
        AppServices.backupStorage = storage
        runBlocking {
            preferences.setEmail(EMAIL)
            preferences.setAutomaticBackupFailed(false)
        }
    }

    @AfterEach
    fun tearDown() {
        AppServices.backupStorage = realStorage
        runBlocking { preferences.setEmail(null) }
    }

    @Test
    fun `a backup that gives up is remembered, and shows as failed once WorkManager has forgotten it`() = runBlocking {
        storage.failure = IllegalStateException("Drive said no")

        assertTrue(runWorker() is ListenableWorker.Result.Failure)

        assertTrue(preferences.automaticBackupFailed.first())
        assertEquals(AutomaticBackupStatus.FAILED, AutomaticBackups.statusOf(emptyList(), failed = true))
    }

    @Test
    fun `a backup that will be retried isn't a failure yet`() = runBlocking {
        storage.failure = IOException("No connection")

        assertTrue(runWorker() is ListenableWorker.Result.Retry)

        assertFalse(preferences.automaticBackupFailed.first())
    }

    @Test
    fun `the next backup that succeeds clears it`() = runBlocking {
        preferences.setAutomaticBackupFailed(true)

        assertTrue(runWorker() is ListenableWorker.Result.Success)

        assertFalse(preferences.automaticBackupFailed.first())
        assertEquals(1, storage.uploads)
    }

    @Test
    fun `with nobody signed in, nothing is missing`() = runBlocking {
        preferences.setAutomaticBackupFailed(true)
        preferences.setEmail(null)

        assertTrue(runWorker() is ListenableWorker.Result.Success)

        assertFalse(preferences.automaticBackupFailed.first())
    }

    @Test
    fun `a pending or running backup shows as such, also after a failure`() {
        assertEquals(AutomaticBackupStatus.PENDING, AutomaticBackups.statusOf(listOf(WorkInfo.State.ENQUEUED), failed = true))
        assertEquals(AutomaticBackupStatus.RUNNING, AutomaticBackups.statusOf(listOf(WorkInfo.State.RUNNING), failed = true))
    }

    private suspend fun runWorker() = TestListenableWorkerBuilder<AutomaticBackupWorker>(context).build().doWork()

    /** Drive as far as an automatic backup with nothing to trim needs it: uploads, or fails with [failure]. */
    private class UploadOnly : BackupStorage {
        var failure: Exception? = null
        var uploads = 0

        override fun list(context: Context, email: String): List<DriveFile> = emptyList()

        override fun upload(context: Context, email: String, name: String, zipFile: File) {
            failure?.let { throw it }
            uploads++
        }

        override fun download(context: Context, email: String, fileId: String, target: File) = error("not used")

        override fun delete(context: Context, email: String, fileId: String) = error("not used")

        override fun trash(context: Context, email: String, fileId: String) = error("not used")
    }

    private companion object {
        const val EMAIL = "someone@example.com"
    }
}
