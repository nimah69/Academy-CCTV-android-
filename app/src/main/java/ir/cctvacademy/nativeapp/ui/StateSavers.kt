package ir.cctvacademy.nativeapp.ui

import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.toMutableStateList

// Lazy lists dispose off-screen items, so user input must survive through saveable state.
internal val IntStateListSaver = listSaver<SnapshotStateList<Int>, Int>(
    save = { it.toList() },
    restore = { it.toMutableStateList() },
)

internal val StringStateListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { it.toMutableStateList() },
)

internal val BooleanStateListSaver = listSaver<SnapshotStateList<Boolean>, Boolean>(
    save = { it.toList() },
    restore = { it.toMutableStateList() },
)

internal val ChecklistStatesSaver = listSaver<SnapshotStateMap<String, Boolean>, Any>(
    save = { map -> map.entries.flatMap { listOf<Any>(it.key, it.value) } },
    restore = { saved ->
        mutableStateMapOf<String, Boolean>().apply {
            saved.chunked(2).forEach { (key, value) -> put(key as String, value as Boolean) }
        }
    },
)
