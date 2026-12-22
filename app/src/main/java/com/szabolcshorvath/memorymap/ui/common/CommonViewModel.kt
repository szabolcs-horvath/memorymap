package com.szabolcshorvath.memorymap.ui.common

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.szabolcshorvath.memorymap.MemoryMapApplication
import com.szabolcshorvath.memorymap.appContainer
import com.szabolcshorvath.memorymap.data.AppPreferences
import com.szabolcshorvath.memorymap.data.MemoryGroupWithMedia
import com.szabolcshorvath.memorymap.data.MemoryRepository
import com.szabolcshorvath.memorymap.data.PresetRepository
import com.szabolcshorvath.memorymap.util.PreferencesKeys
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The activity's data, shared by its screens: the memories, the presets and whether fragments show as markers, and deleting a memory for good. */
class CommonViewModel(
    application: Application,
    private val memories: MemoryRepository,
    private val presets: PresetRepository,
    preferences: AppPreferences
) : AndroidViewModel(application) {

    // Only the pager collects it. Without replayExpirationMillis = 0, a pager opened after it had been closed for a while
    // would start from the list it last saw, which lacks any memory added since (BUG-23).
    val allGroups = memories.allGroups.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STATE_FLOW_TIMEOUT_MILLIS, replayExpirationMillis = 0),
        emptyList()
    )
    val allPresets = presets.allPresets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STATE_FLOW_TIMEOUT_MILLIS), emptyList())

    val showFragmentsEnabled: StateFlow<Boolean> = preferences.showFragmentMarkers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STATE_FLOW_TIMEOUT_MILLIS),
            initialValue = PreferencesKeys.SHOW_FRAGMENT_MARKERS_DEFAULT_VALUE
        )

    /** Whether memory [id] is in the database now. */
    suspend fun memoryExists(id: Int): Boolean = memories.getGroupWithMedia(id) != null

    /** Adds the default colour presets when there are none, as on the first start. */
    suspend fun addDefaultPresetsIfEmpty() = presets.addDefaultsIfEmpty()

    // The application scope: an undo or the clean-up after a delete must finish even if the activity is destroyed
    // meanwhile (which also dismisses the Snackbar that offers the undo).
    private val applicationScope get() = getApplication<MemoryMapApplication>().applicationScope

    /** Puts back a deleted memory, unless a restore put another one under its id: then the delete is finished, keeping [keptUris]. */
    fun undoDelete(deleted: MemoryGroupWithMedia, keptUris: Set<String>) {
        applicationScope.launch { memories.undoDelete(deleted, keptUris) }
    }

    /** The delete can no longer be undone. [keptUris]: media still in use elsewhere (the Add form), whose grants stay. */
    fun finishDelete(deleted: MemoryGroupWithMedia, keptUris: Set<String>) {
        applicationScope.launch { memories.finishDelete(deleted, keptUris) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                CommonViewModel(app, app.appContainer.memories, app.appContainer.presets, app.appContainer.preferences)
            }
        }
    }
}
