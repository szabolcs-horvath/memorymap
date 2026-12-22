package com.szabolcshorvath.memorymap.ui.settings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Settings is busy while anything it waits for runs: one operation that ends doesn't end another's (BUG-28). */
class RunningOperationsTest {

    private var busy: Busy? = null
    private val operations = RunningOperations { busy = it }

    @Test
    fun `an operation that ends first doesn't end one still running, as a list load during a re-link`() {
        val relink = operations.start("Looking for photos…")
        val listLoad = operations.start("Loading backups…")

        operations.end(listLoad)

        assertEquals(Busy("Looking for photos…"), busy)
        operations.end(relink)
        assertNull(busy)
    }

    @Test
    fun `the newest running operation's status shows, and progress updates only its own`() {
        val backup = operations.start("Starting backup…")
        val listLoad = operations.start("Loading backups…")

        operations.update(backup, "Uploading backup…")
        assertEquals(Busy("Loading backups…"), busy)

        operations.end(listLoad)
        assertEquals(Busy("Uploading backup…"), busy)
    }

    @Test
    fun `ending an operation twice, or a progress update after its end, changes nothing`() {
        val first = operations.start("A")
        val second = operations.start("B")
        operations.end(first)
        operations.end(first)
        operations.update(first, "A again")

        assertEquals(Busy("B"), busy)
        operations.end(second)
        assertNull(busy)
    }
}
