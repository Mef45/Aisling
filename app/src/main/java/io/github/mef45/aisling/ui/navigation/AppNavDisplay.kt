package io.github.mef45.aisling.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.mef45.aisling.feature.history.HistoryKey
import io.github.mef45.aisling.feature.history.historyEntry
import io.github.mef45.aisling.feature.settings.SettingsKey
import io.github.mef45.aisling.feature.settings.settingsEntry
import io.github.mef45.aisling.feature.shoppinglist.ShoppingListKey
import io.github.mef45.aisling.feature.shoppinglist.shoppingListEntry
import io.github.mef45.aisling.feature.store.StoreKey
import io.github.mef45.aisling.feature.store.storeEntry
import io.github.mef45.aisling.feature.stores.StoresKey
import io.github.mef45.aisling.feature.stores.storesEntry

@Composable
fun AppNavDisplay() {
    val backStack = rememberNavBackStack(ShoppingListKey)

    val back: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberViewModelStoreNavEntryDecorator(),
            rememberResultEventBusNavEntryDecorator(),
            rememberSaveableStateHolderNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            shoppingListEntry(
                onOpenHistory = { backStack.add(HistoryKey) },
                onOpenStores = { backStack.add(StoresKey) },
                onOpenSettings = { backStack.add(SettingsKey) },
            )

            historyEntry(onBack = back)

            storesEntry(
                onOpenStore = { backStack.add(StoreKey(it)) },
                onBack = back,
            )

            storeEntry(onBack = back)

            settingsEntry(onBack = back)
        },
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) togetherWith ExitTransition.KeepUntilTransitionsFinished
        },
        popTransitionSpec = {
            EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
        },
        predictivePopTransitionSpec = {
            EnterTransition.None togetherWith slideOutHorizontally(targetOffsetX = { it })
        },
    )
}
