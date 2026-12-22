package com.szabolcshorvath.memorymap.ui.add

import android.net.Uri
import com.szabolcshorvath.memorymap.data.MediaType

/**
 * A photo or video in the Add form: picked in it, or loaded with the memory it edits. [itemId]: the saved item it was
 * loaded from, 0 for a pick. A save takes such an item as it is stored then, so a re-link or a replacement made
 * meanwhile on another screen isn't undone (DATA-14).
 */
data class SelectedMedia(
    val uri: Uri,
    val type: MediaType,
    val deviceId: String,
    val fileSize: Long = 0L,
    val dateTaken: Long = 0L,
    val mediaSignature: String = "",
    val itemId: Int = 0
)
