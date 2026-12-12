package io.github.mef45.aisling.feature.shoppinglist

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object ShoppingListKey : NavKey

fun EntryProviderScope<NavKey>.shoppingListEntry(
    onOpenHistory: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    entry<ShoppingListKey> {
        ShoppingListRoute(
            onOpenHistory = onOpenHistory,
            onOpenStores = onOpenStores,
            onOpenSettings = onOpenSettings
        )
    }
}
