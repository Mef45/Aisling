package io.github.mef45.aisling.feature.settings

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object SettingsKey : NavKey

fun EntryProviderScope<NavKey>.settingsEntry(onBack: () -> Unit) {
    entry<SettingsKey> {
        SettingsRoute(onBack)
    }
}
