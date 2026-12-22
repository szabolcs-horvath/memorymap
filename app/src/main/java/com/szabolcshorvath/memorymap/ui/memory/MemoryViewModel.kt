package com.szabolcshorvath.memorymap.ui.memory

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.szabolcshorvath.memorymap.appContainer
import com.szabolcshorvath.memorymap.data.MediaItem
import com.szabolcshorvath.memorymap.data.MemoryFragment
import com.szabolcshorvath.memorymap.data.MemoryGroup
import com.szabolcshorvath.memorymap.data.MemoryGroupWithMedia
import com.szabolcshorvath.memorymap.data.MemoryRepository
import com.szabolcshorvath.memorymap.ui.common.STATE_FLOW_TIMEOUT_MILLIS
import com.szabolcshorvath.memorymap.util.LocalMediaUtil
import com.szabolcshorvath.memorymap.util.MediaRelinker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * A photo or video of the memory. [missing] when it needs re-linking (`LocalMediaUtil.hasMissingMedia`): its tile
 * shows what it was, over its stored [thumbnail] if it has one, without loading it.
 */
class MediaTile(val item: MediaItem, val missing: Boolean, val thumbnail: ByteArray?) {
    override fun equals(other: Any?) = other is MediaTile && other.item == item && other.missing == missing &&
        other.thumbnail.contentEquals(thumbnail)

    override fun hashCode() = 31 * item.hashCode() + missing.hashCode()
}

/**
 * [media] as tiles, in this order: marks those that need re-linking and adds their stored thumbnails. A tile that
 * can't be loaded shows its thumbnail, if it has one, also when the check doesn't know yet: a photo deleted from the
 * gallery while the app runs fails only when it loads.
 */
suspend fun mediaTiles(application: Application, memories: MemoryRepository, media: List<MediaItem>): List<MediaTile> {
    val missing = withContext(Dispatchers.IO) {
        media.filter { LocalMediaUtil.hasMissingMedia(application, listOf(it)) }.mapTo(HashSet()) { it.id }
    }
    val thumbnails = memories.getThumbnails(media.map { it.mediaSignature })
    return media.map { MediaTile(it, it.id in missing, thumbnails[it.mediaSignature]) }
}

/** What the memory page shows. [group] is null until the memory is loaded, and once it has been deleted. */
data class MemoryUiState(
    val group: MemoryGroup? = null,
    val fragments: List<MemoryFragment> = emptyList(),
    val media: List<MediaTile> = emptyList(),
    /** A re-link runs, started from the could-not-load banner; [relinkStatus] says how far it got. */
    val relinking: Boolean = false,
    val relinkStatus: String? = null,
) {
    val hasMissingMedia get() = media.any { it.missing }
}

class MemoryViewModel(
    /** The memory this page shows. */
    val memoryId: Int,
    private val application: Application,
    private val memories: MemoryRepository,
) : ViewModel() {

    private data class Relink(val running: Boolean = false, val status: String? = null)

    private val relink = MutableStateFlow(Relink())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val content = memories.groupWithMediaFlow(memoryId).mapLatest { data -> data?.let { load(it) } ?: MemoryUiState() }

    val uiState: StateFlow<MemoryUiState> = combine(content, relink) { state, relink ->
        state.copy(relinking = relink.running, relinkStatus = relink.status)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STATE_FLOW_TIMEOUT_MILLIS), MemoryUiState())

    private var mediaOrderJob: Job? = null
    private var fragmentsOrderJob: Job? = null

    private suspend fun load(data: MemoryGroupWithMedia): MemoryUiState {
        return MemoryUiState(
            group = data.group,
            fragments = data.fragments.sortedWith(MemoryFragment.DISPLAY_ORDER),
            media = mediaTiles(application, memories, data.mediaItems.sortedWith(MediaItem.DISPLAY_ORDER)),
        )
    }

    /** Whether [item] needs re-linking, which opens the sheet that fixes it instead of the viewer. */
    suspend fun isMissing(item: MediaItem): Boolean =
        withContext(Dispatchers.IO) { LocalMediaUtil.hasMissingMedia(application, listOf(item)) }

    /** Re-links the media of every memory (through [MediaRelinker], so it outlives the screen). */
    fun relink() {
        if (relink.value.running) return
        viewModelScope.launch {
            relink.value = Relink(running = true)
            try {
                MediaRelinker.relink(application) { status -> relink.update { it.copy(status = status) } }
            } finally {
                relink.update { it.copy(running = false) }
            }
        }
    }

    /** Stores [items] in the order shown. */
    fun saveMediaOrder(items: List<MediaItem>) {
        mediaOrderJob?.cancel()
        mediaOrderJob = viewModelScope.launch { memories.saveMediaOrder(items) }
    }

    /** Stores [fragments] in the order shown. */
    fun saveFragmentsOrder(fragments: List<MemoryFragment>) {
        fragmentsOrderJob?.cancel()
        fragmentsOrderJob = viewModelScope.launch { memories.saveFragmentsOrder(fragments) }
    }

    /** Deletes the memory, and returns what was deleted for the undo, or null if it was already gone. */
    suspend fun delete(): MemoryGroupWithMedia? = memories.delete(memoryId)

    companion object {
        /** Creates the page's ViewModel for memory [memoryId]. */
        fun factory(memoryId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                MemoryViewModel(memoryId, application, application.appContainer.memories)
            }
        }
    }
}
