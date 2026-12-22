package com.szabolcshorvath.memorymap.ui.settings

/**
 * What runs that a screen waits for, by the token [start] gives it, in the order started. The screen is busy while
 * any runs and shows the newest one's status, so one that ends doesn't end another's (BUG-28). Each change is passed
 * to [onChange]. Progress may come from any thread.
 */
internal class RunningOperations(private val onChange: (Busy?) -> Unit) {
    private val running = LinkedHashMap<Int, Busy>()
    private var nextToken = 0

    /** Starts an operation showing [status]; returns the token that [update] and [end] take. */
    fun start(status: String?): Int = change { nextToken++.also { running[it] = Busy(status) } }

    /** Shows [status] for operation [token], if it still runs (a progress message). */
    fun update(token: Int, status: String?) = change { if (token in running) running[token] = Busy(status) }

    fun end(token: Int) = change { running.remove(token) }

    private fun <T> change(block: () -> T): T {
        val (result, current) = synchronized(running) { block() to running.values.lastOrNull() }
        onChange(current)
        return result
    }
}
