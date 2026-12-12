package io.github.mef45.aisling.feature.shoppinglist.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.theme.AislingTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListMoreSheet(
    showMenu: Boolean,
    onOpenHistory: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!showMenu) return

    val bottomSheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        SheetContent(
            onOpenHistory = onOpenHistory,
            onOpenStores = onOpenStores,
            onOpenSettings = onOpenSettings,
        )
    }
}

@Composable
private fun SheetContent(
    onOpenHistory: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        MenuItem(icon = R.drawable.history, text = R.string.add_from_history, onOpenHistory)
        HorizontalDivider()
        MenuItem(icon = R.drawable.store, text = R.string.stores_and_aisles, onOpenStores)
        HorizontalDivider()
        MenuItem(icon = R.drawable.tune, text = R.string.settings, onOpenSettings)
    }
}

@Composable
fun MenuItem(
    @DrawableRes icon: Int,
    @StringRes text: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppListItem(
        leadingContent = { Icon(painter = painterResource(icon), contentDescription = null) },
        content = { Text(text = stringResource(text), style = MaterialTheme.typography.bodyLarge) },
        modifier = modifier,
        onClick = onClick,
    )
}

@Preview
@Composable
private fun SheetContentPreview() {
    AislingTheme {
        Surface {
            SheetContent(onOpenHistory = {}, onOpenStores = {}, onOpenSettings = {})
        }
    }
}
