package io.github.mef45.aisling.feature.store

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.toColor

@Composable
fun StoreRoute(
    storeId: String,
    onBack: () -> Unit,
) {
    val viewModel = hiltViewModel<StoreViewModel, StoreViewModel.Factory> {
        it.create(storeId = storeId)
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        if (state is StoreUiState.NotFound) onBack()
    }

    StoreScreen(
        state = state,
        aisleNameState = viewModel.aisleNameState,
        onAddAisle = viewModel::addAisle,
        onStoreNameChange = viewModel::onStoreNameChange,
        onStoreColorChange = viewModel::onStoreColorChange,
        onAisleNameChange = viewModel::onAisleNameChange,
        onDeleteStore = viewModel::deleteStore,
        onDeleteAisle = viewModel::deleteAisle,
        onSave = viewModel::save,
        onBack = onBack,
    )
}

@Composable
fun StoreScreen(
    state: StoreUiState,
    aisleNameState: TextFieldState,
    onAddAisle: () -> Unit,
    onStoreNameChange: (name: String) -> Unit,
    onStoreColorChange: (color: StoreColor) -> Unit,
    onAisleNameChange: (aisleId: String, name: String) -> Unit,
    onDeleteStore: () -> Unit,
    onDeleteAisle: (aisleId: String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val store = (state as? StoreUiState.Success)?.store
    val isValid = (state as? StoreUiState.Success)?.isValid == true
    val title = (state as? StoreUiState.Success)?.title.orEmpty()

    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                actions = {
                    IconButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = onDeleteStore
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(
                                R.string.delete_shop,
                                store?.name.orEmpty(),
                            ),
                        )
                    }
                },
                onBack = onBack,
            )
        },
        bottomBar = {
            BottomBar(
                aisleNameState = aisleNameState,
                onAddAisle = onAddAisle,
                modifier = Modifier.zIndex(1f),
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = isValid,
                enter = slideIn(
                    tween(
                        200,
                        easing = FastOutSlowInEasing,
                    )
                ) { size ->
                    IntOffset(x = size.width, y = size.height)
                },
                exit = slideOut(
                    tween(
                        200,
                        easing = FastOutLinearInEasing,
                    )
                ) { size ->
                    IntOffset(x = size.width, y = size.height)
                },
            ) {
                FloatingActionButton(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onSave,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.save),
                        contentDescription = stringResource(R.string.store_save_changes),
                    )
                }
            }
        },
    ) { padding ->
        when (state) {
            StoreUiState.Loading,
            StoreUiState.NotFound,
                -> Box(modifier = Modifier.padding(padding))

            is StoreUiState.Success -> StoreContent(
                state = state,
                onStoreNameChange = onStoreNameChange,
                onStoreColorChange = onStoreColorChange,
                onAisleNameChange = onAisleNameChange,
                onDeleteAisle = onDeleteAisle,
                contentPadding = padding,
            )
        }
    }
}

@Composable
fun BottomBar(
    aisleNameState: TextFieldState,
    onAddAisle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        AppTextField(
            placeholder = stringResource(R.string.new_aisle),
            state = aisleNameState,
            modifier = Modifier.weight(1f),
        )

        FilledIconButton(
            enabled = aisleNameState.text.isNotEmpty(),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
            onClick = onAddAisle,
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = stringResource(R.string.add_aisle),
            )
        }
    }
}

@Composable
fun StoreContent(
    state: StoreUiState.Success,
    onStoreNameChange: (name: String) -> Unit,
    onStoreColorChange: (color: StoreColor) -> Unit,
    onAisleNameChange: (aisleId: String, name: String) -> Unit,
    onDeleteAisle: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val (store, aisles) = state

    Column(
        modifier = modifier.padding(
            PaddingValues(
                top = contentPadding.calculateTopPadding() + dimensionResource(
                    R.dimen.padding_small
                ),
            ),
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Section(
            header = stringResource(R.string.store_name),
            contentHorizontalPadding = dimensionResource(R.dimen.padding_small),
        ) {
            val storeNameState = rememberTextFieldState(store.name)

            LaunchedEffect(storeNameState) {
                snapshotFlow { storeNameState.text.toString() }
                    .collect { onStoreNameChange(it) }
            }

            AppTextField(
                placeholder = stringResource(R.string.store_name),
                state = storeNameState,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Section(
            header = stringResource(R.string.store_color),
            contentHorizontalPadding = dimensionResource(R.dimen.padding_small),
        ) {
            StoreColorSelector(selectedColor = store.color, onColorSelect = onStoreColorChange)
        }

        Section(header = stringResource(R.string.store_aisles), modifier = Modifier.weight(1f)) {
            if (aisles.isEmpty()) {
                EmptyState(
                    iconRes = R.drawable.list,
                    messageRes = R.string.no_aisles_yet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(PaddingValues(bottom = contentPadding.calculateBottomPadding())),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                    modifier = Modifier.weight(1f),
                ) {
                    item(key = "divider", contentType = "divider") {
                        HorizontalDivider()
                    }

                    items(key = { it.id }, items = aisles) { aisle ->
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dimensionResource(R.dimen.padding_small))
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.drag_indicator),
                                    contentDescription = stringResource(
                                        R.string.aisle_drag_to_reorder,
                                        aisle.name
                                    )
                                )

                                Text(
                                    text = aisle.pos.toString().padStart(2, '0'),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                )

                                val aisleNameState = rememberTextFieldState(aisle.name)

                                LaunchedEffect(aisleNameState) {
                                    snapshotFlow { aisleNameState.text.toString() }.collect {
                                        onAisleNameChange(aisle.id, it)
                                    }
                                }

                                TextField(
                                    state = aisleNameState,
                                    shape = MaterialTheme.shapes.small,
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                    contentPadding = TextFieldDefaults.contentPaddingWithLabel(
                                        top = dimensionResource(R.dimen.padding_small),
                                        bottom = dimensionResource(R.dimen.padding_small),
                                    ),
                                    modifier = Modifier
                                        .heightIn(36.dp)
                                        .weight(1f)
                                )

                                IconButton(
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
                                    onClick = { onDeleteAisle(aisle.id) },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.close),
                                        contentDescription = stringResource(
                                            R.string.delete_aisle,
                                            aisle.name,
                                        ),
                                    )
                                }
                            }

                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreColorSelector(
    selectedColor: StoreColor,
    onColorSelect: (color: StoreColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.selectableGroup()) {
        StoreColor.entries.forEach { color ->
            val isSelected = color == selectedColor

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(shape = RoundedCornerShape(6.dp))
                    .size(32.dp)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onColorSelect(color) },
                    )
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .padding(4.dp)
                    .background(
                        color = color.toColor(),
                        shape = RoundedCornerShape(2.dp),
                    )
                    .semantics { contentDescription = color.name },
            )
        }
    }
}

@Composable
private fun Section(
    header: String,
    modifier: Modifier = Modifier,
    contentHorizontalPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = header.uppercase(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_small)),
        )

        Column(modifier = Modifier.padding(horizontal = contentHorizontalPadding)) {
            content()
        }
    }
}

private class StoreParameterProvider : PreviewParameterProvider<StoreUiState> {
    override val values: Sequence<StoreUiState> = sequenceOf(
        StoreUiState.Loading,
        StoreUiState.Success(
            store = Store(id = "s1", name = "Store", color = StoreColor.ORANGE, pos = 1),
            aisles = emptyList(),
            title = "Store",
            isValid = false,
        ),
        StoreUiState.Success(
            store = Store(id = "s1", name = "Store", color = StoreColor.ORANGE, pos = 1),
            aisles = listOf(Aisle(id = "a1", storeId = "s1", name = "Aisle 1", pos = 1)),
            title = "Store",
            isValid = true,
        ),
    )

    override fun getDisplayName(index: Int): String? {
        return listOf("Loading", "Empty", "Content").getOrNull(index)?.let { "${index + 1}: $it" }
    }
}

@Preview
@Composable
private fun StoreScreenPreview(
    @PreviewParameter(StoreParameterProvider::class) state: StoreUiState,
) {
    AislingTheme {
        StoreScreen(
            state = state,
            aisleNameState = TextFieldState(),
            onAddAisle = {},
            onStoreNameChange = {},
            onStoreColorChange = {},
            onAisleNameChange = { _, _ -> },
            onDeleteStore = {},
            onDeleteAisle = {},
            onSave = {},
            onBack = {},
        )
    }
}
