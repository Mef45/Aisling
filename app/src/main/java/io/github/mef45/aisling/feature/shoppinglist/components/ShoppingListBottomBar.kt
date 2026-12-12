package io.github.mef45.aisling.feature.shoppinglist.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.theme.AislingTheme

@Composable
fun ShoppingListBottomBar(
    state: TextFieldState,
    onProductAdd: () -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        OutlinedIconButton(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_height)),
            onClick = onHistoryClick,
        ) {
            Icon(
                painter = painterResource(R.drawable.history),
                contentDescription = stringResource(R.string.history),
            )
        }

        OutlinedTextField(
            placeholder = { Text(text = stringResource(R.string.add_item_placeholder)) },
            lineLimits = TextFieldLineLimits.SingleLine,
            state = state,
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
            ),
            contentPadding = OutlinedTextFieldDefaults.contentPaddingWithoutLabel(
                top = 8.dp, bottom = 8.dp
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(dimensionResource(R.dimen.control_height))
        )

        FilledIconButton(
            enabled = state.text.isNotEmpty(),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_height)),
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
                state = rememberTextFieldState(),
                onProductAdd = {},
                onHistoryClick = {},
            )
        }
    }
}
