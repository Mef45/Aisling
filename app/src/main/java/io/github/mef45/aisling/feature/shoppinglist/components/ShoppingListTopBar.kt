package io.github.mef45.aisling.feature.shoppinglist.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.ui.theme.AislingTheme

@Composable
fun ShoppingListTopBar(
    mode: ListMode,
    modeSwitchEnabled: Boolean,
    onModeChange: (mode: ListMode) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        TopAppBar(
            title = {},
            actions = {
                when (mode) {
                    ListMode.EDIT -> IconButton(
                        enabled = modeSwitchEnabled,
                        shape = MaterialTheme.shapes.small,
                        onClick = { onModeChange(ListMode.SHOPPING) },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.shopping_cart),
                            contentDescription = stringResource(R.string.switch_to_shopping_mode)
                        )
                    }

                    ListMode.SHOPPING -> IconButton(
                        enabled = modeSwitchEnabled,
                        shape = MaterialTheme.shapes.small,
                        onClick = { onModeChange(ListMode.EDIT) },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.edit),
                            contentDescription = stringResource(R.string.switch_to_edit_mode),
                        )
                    }
                }

                IconButton(shape = MaterialTheme.shapes.small, onClick = onMenuClick) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        contentDescription = stringResource(R.string.more_options),
                    )
                }
            },
        )

        HorizontalDivider()
    }
}

@Preview
@Composable
private fun TopBarPreview() {
    AislingTheme {
        Surface {
            ShoppingListTopBar(
                mode = ListMode.EDIT,
                modeSwitchEnabled = true,
                onModeChange = {},
                onMenuClick = {}
            )
        }
    }
}
