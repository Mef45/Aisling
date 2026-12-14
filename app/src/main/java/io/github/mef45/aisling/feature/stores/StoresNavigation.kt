package io.github.mef45.aisling.feature.stores

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object StoresKey : NavKey

fun EntryProviderScope<NavKey>.storesEntry(
    onOpenStore: (storeId: String) -> Unit,
    onBack: () -> Unit,
) {
    entry<StoresKey> { StoresRoute(onOpenStore = onOpenStore, onBack = onBack) }
}
