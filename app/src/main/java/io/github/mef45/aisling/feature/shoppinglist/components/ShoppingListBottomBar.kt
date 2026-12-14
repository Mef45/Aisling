package io.github.mef45.aisling.feature.shoppinglist.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.theme.AislingTheme

@Composable
fun ShoppingListBottomBar(
    productNameState: TextFieldState,
    onProductAdd: () -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        OutlinedIconButton(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
            onClick = onHistoryClick,
        ) {
            Icon(
                painter = painterResource(R.drawable.history),
                contentDescription = stringResource(R.string.history),
            )
        }

        AppTextField(
            placeholder = stringResource(R.string.add_item_placeholder),
            state = productNameState,
            modifier = Modifier.weight(1f),
        )

        FilledIconButton(
            enabled = productNameState.text.isNotEmpty(),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
            onClick = onProductAdd,
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = stringResource(R.string.add_item),
            )
        }
    }
}

@Preview
@Composable
private fun BottomBarPreview() {
    AislingTheme {
        Surface {
            ShoppingListBottomBar(
                productNameState = rememberTextFieldState(),
                onProductAdd = {},
                onHistoryClick = {},
            )
        }
    }
}
