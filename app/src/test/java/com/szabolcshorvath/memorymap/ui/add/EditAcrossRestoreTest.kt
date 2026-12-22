package com.szabolcshorvath.memorymap.ui.add

import androidx.work.testing.WorkManagerTestInitHelper
import com.szabolcshorvath.memorymap.data.DatabaseContents
import com.szabolcshorvath.memorymap.data.MemoryGroup
import com.szabolcshorvath.memorymap.data.MemoryGroupWithMedia
import com.szabolcshorvath.memorymap.data.MemoryMapDatabase
import com.szabolcshorvath.memorymap.data.MemoryRepository
import com.szabolcshorvath.memorymap.data.MemoryRepository.SavedAsNew
import com.szabolcshorvath.memorymap.inMemoryDatabase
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
import java.time.ZonedDateTime

/**
 * A restore keeps the backup's ids, so an edit or an Undo from before it must not write by its id into another memory
 * that has it now (DATA-13). The edit compares the stored memory with the one it loaded; the Undo checks the id is free.
 */
@ExtendWith(RobolectricExtension::class)
class EditAcrossRestoreTest {

    private lateinit var db: MemoryMapDatabase
    private lateinit var memories: MemoryRepository
    private val context get() = RuntimeEnvironment.getApplication()

    @BeforeEach
    fun setUp() {
        db = inMemoryDatabase()
        memories = MemoryRepository(context, db)
        // A save and an Undo schedule an automatic backup; the test WorkManager only records it.
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
    }

    @AfterEach
    fun tearDown() {
        db.close()
    }

    @Test
    fun `an edit saves into its memory when nothing changed it meanwhile`() = runBlocking {
        val id = stored(LAKE)
        val loaded = loadForEditing(id)

        val saved = saveEdit(id, loaded, "Lake at dusk")

        assertEquals(MemoryRepository.Saved(id, savedAsNew = null), saved)
        assertEquals(listOf("Lake at dusk"), titles())
    }

    @Test
    fun `an edit whose id a restore gave to another memory is saved as a new memory, leaving that one alone`() = runBlocking {
        val id = stored(LAKE)
        val loaded = loadForEditing(id)
        restore(group(CASTLE).copy(id = id))

        val saved = saveEdit(id, loaded, "Lake at dusk")

        assertEquals(SavedAsNew.REPLACED, saved.savedAsNew)
        assertEquals(CASTLE, memories.getGroupWithMedia(id)!!.group.title)
        assertEquals("Lake at dusk", memories.getGroupWithMedia(saved.groupId)!!.group.title)
    }

    @Test
    fun `an edit still saves into its memory after a restore that brought it back unchanged`() = runBlocking {
        val id = stored(LAKE)
        val loaded = loadForEditing(id)
        restore(memories.getGroupWithMedia(id)!!.group)

        val saved = saveEdit(id, loaded, "Lake at dusk")

        assertEquals(MemoryRepository.Saved(id, savedAsNew = null), saved)
        assertEquals(listOf("Lake at dusk"), titles())
    }

    @Test
    fun `a loaded all-day memory is still recognised after process death`() = runBlocking {
        val id = stored(LAKE, allDay = true)
        val stored = memories.getGroupWithMedia(id)!!.group

        val afterProcessDeath = loadForEditing(id).toBundle().toFormContent()

        assertTrue(afterProcessDeath.isMemory(stored))
        assertFalse(afterProcessDeath.isMemory(stored.copy(title = CASTLE)))
    }

    @Test
    fun `an Undo puts the memory back when nothing was restored meanwhile`() = runBlocking {
        val id = stored(LAKE)
        val deleted = memories.delete(id)!!

        memories.undoDelete(deleted, keptUris = emptySet())

        assertEquals(listOf(LAKE), titles())
    }

    @Test
    fun `an Undo after a restore that gave its id to another memory leaves that one alone`() = runBlocking {
        val id = stored(LAKE)
        val deleted = memories.delete(id)!!
        restore(group(CASTLE).copy(id = id))

        memories.undoDelete(deleted, keptUris = emptySet())

        assertEquals(listOf(CASTLE), titles())
    }

    private suspend fun stored(title: String, allDay: Boolean = false): Int =
        db.memoryGroupDao().insertGroup(FormContent.of(withoutMedia(group(title, allDay))).toGroup(0)).toInt()

    /** The form's content as Edit loads it, which the form keeps until it is cleared. */
    private suspend fun loadForEditing(id: Int) = FormContent.of(memories.getGroupWithMedia(id)!!).withoutLooks()

    private suspend fun restore(vararg groups: MemoryGroup) =
        DatabaseContents(groups.toList(), emptyList(), emptyList(), emptyList()).replaceAllIn(db.databaseContentsDao())

    private suspend fun saveEdit(id: Int, loaded: FormContent, title: String) =
        memories.save(loaded.copy(title = title).toGroup(id), MemoryRepository.Edit(id, loaded::isMemory), emptyList(), emptyList(), emptyList())

    private suspend fun titles() = memories.allGroups.first().map { it.title }

    private fun withoutMedia(group: MemoryGroup) = MemoryGroupWithMedia(group, emptyList(), emptyList())

    private fun group(title: String, allDay: Boolean = false) = MemoryGroup(
        title = title,
        description = null,
        latitude = 47.5,
        longitude = 19.05,
        placeName = null,
        address = null,
        startDate = START,
        endDate = START.plusDays(1),
        isAllDay = allDay
    )

    companion object {
        private const val LAKE = "Lake"
        private const val CASTLE = "Castle"
        private val START = ZonedDateTime.parse("2024-06-01T10:00:00+02:00[Europe/Budapest]")
    }
}
