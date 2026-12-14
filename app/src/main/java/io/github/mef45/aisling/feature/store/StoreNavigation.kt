package io.github.mef45.aisling.feature.store

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class StoreKey(val storeId: String) : NavKey

fun EntryProviderScope<NavKey>.storeEntry(onBack: () -> Unit) {
    entry<StoreKey> { key -> StoreRoute(storeId = key.storeId, onBack = onBack) }
}
