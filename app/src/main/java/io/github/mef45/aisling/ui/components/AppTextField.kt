package io.github.mef45.aisling.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import io.github.mef45.aisling.R

@Composable
fun AppTextField(
    placeholder: String,
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        placeholder = { Text(text = placeholder) },
        lineLimits = TextFieldLineLimits.SingleLine,
        state = state,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
        ),
        contentPadding = OutlinedTextFieldDefaults.contentPaddingWithoutLabel(
            top = dimensionResource(R.dimen.padding_small),
            bottom = dimensionResource(R.dimen.padding_small),
        ),
        modifier = modifier
            .heightIn(dimensionResource(R.dimen.control_size)),
    )
}
