package io.github.mef45.aisling.feature.shoppinglist.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.Chip
import io.github.mef45.aisling.ui.components.ColorSwatch
import io.github.mef45.aisling.ui.components.ConfirmDialog
import io.github.mef45.aisling.ui.components.LabeledSection
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.toColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorSheet(
    state: ProductEditorUiState,
    onSave: () -> Unit,
    onDelete: (id: String) -> Unit,
    onArchive: (id: String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded,
        ),
    )

    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        SheetContent(
            state = state,
            onSave = onSave,
            onDelete = { showConfirmDialog = true },
            onArchive = onArchive,
        )
    }

    if (showConfirmDialog) {
        ConfirmDialog(
            title = stringResource(R.string.item_delete_confirmation_title, state.product.name.text.toString()),
            text = stringResource(R.string.item_delete_confirmation_desc),
            onConfirm = { showConfirmDialog = false; onDelete(state.product.id) },
            onDismissRequest = { showConfirmDialog = false },
        )
    }
}

@Composable
private fun SheetContent(
    state: ProductEditorUiState,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onArchive: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.spacing_medium))
            .padding(bottom = dimensionResource(R.dimen.spacing_small)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Edit item",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )

            IconButton(shape = MaterialTheme.shapes.small, onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.delete),
                    contentDescription = "Delete from history",
                )
            }
        }

        val (product, stores, aisles) = state

        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))) {
            LabeledSection(
                title = "Name",
                modifier = Modifier.weight(3f),
            ) {
                AppTextField(
                    placeholder = "Product name",
                    state = product.name,
                )
            }

            LabeledSection(
                title = "Qty",
                modifier = Modifier.weight(1f),
            ) {
                AppTextField(
                    placeholder = "2, 1 kg",
                    state = product.qty,
                )
            }
        }

        val windowHeightPx = LocalWindowInfo.current.containerSize.height
        val maxSectionHeight = with(LocalDensity.current) { windowHeightPx.toDp() * 0.45f }

        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
            modifier = Modifier
                .weight(1f, fill = false)
                .heightIn(max = maxSectionHeight)
                .verticalScroll(rememberScrollState()),
        ) {
            LabeledSection(title = "Store") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
                ) {
                    Chip(
                        selected = product.storeId == null,
                        label = stringResource(R.string.chip_none),
                        onClick = { product.selectStore(null) },
                    )

                    for ((id, name, color) in stores) {
                        val isSelected = product.storeId == id

                        Chip(
                            selected = isSelected,
                            leadingIcon = { ColorSwatch(color = color.toColor()) },
                            label = name,
                            onClick = { product.selectStore(id) },
                        )
                    }
                }
            }

            LabeledSection(title = "Aisle") {
                if (product.storeId == null) {
                    Text(
                        text = "Pick store first",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
                    ) {
                        Chip(
                            selected = product.aisleId == null,
                            label = stringResource(R.string.chip_none),
                            onClick = { product.selectStore(null) },
                        )

                        for ((id, storeId, name, pos) in aisles.filter { it.storeId == product.storeId }) {
                            val selected = product.storeId == storeId && product.aisleId == id
                            Chip(
                                selected = selected,
                                label = "${pos.toString().padStart(2, '0')} $name",
                                onClick = { product.selectAisle(id) },
                            )
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { onArchive(product.id) }) {
                Text(text = "Remove from list")
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(shape = MaterialTheme.shapes.small, onClick = onSave) {
                Text(text = "Save")
            }
        }
    }
}

private class SheetContentParameterProvider : PreviewParameterProvider<ProductEditorUiState> {
    override val values: Sequence<ProductEditorUiState> = sequenceOf(
        ProductEditorUiState(
            product = ProductDraft(PreviewData.products.first()),
            stores = emptyList(),
            aisles = emptyList(),
        ),
        ProductEditorUiState(
            product = ProductDraft(PreviewData.products.first()),
            stores = PreviewData.stores,
            aisles = PreviewData.aisles,
        ),
        ProductEditorUiState(
            product = ProductDraft(PreviewData.products.first().copy(storeId = "s:1", qty = "1 l")),
            stores = PreviewData.stores,
            aisles = PreviewData.aisles,
        ),
        ProductEditorUiState(
            product = ProductDraft(PreviewData.products.first().copy(storeId = "s:2", aisleId = "s:3.a:1")),
            stores = PreviewData.stores,
            aisles = PreviewData.aisles,
        ),
    )

    override fun getDisplayName(index: Int): String? = listOf("No stores", "No store", "Store only", "Store + Aisle")
        .getOrNull(index)
        ?.let { "${index + 1}: $it" }
}

@Preview
@Composable
private fun SheetContentPreview(@PreviewParameter(SheetContentParameterProvider::class) state: ProductEditorUiState) {
    AislingTheme {
        Surface {
            SheetContent(
                state = state,
                onSave = {},
                onDelete = {},
                onArchive = {},
            )
        }
    }
}
