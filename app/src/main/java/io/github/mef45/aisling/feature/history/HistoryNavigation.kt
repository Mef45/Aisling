package io.github.mef45.aisling.feature.history

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HistoryKey : NavKey

fun EntryProviderScope<NavKey>.historyEntry(onBack: () -> Unit) {
    entry<HistoryKey> {
        HistoryRoute(onBack = onBack)
    }
}
