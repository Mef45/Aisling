package io.github.mef45.aisling.feature.store

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.ResultEventBus
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.DeletedStoreMeta
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.ConfirmDialog
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.components.LabeledSection
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.tabular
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
        if (state is StoreUiState.Deleted) onBack()
    }

    StoreScreen(
        state = state,
        aisleNameState = viewModel.aisleNameState,
        onAddAisle = viewModel::addAisle,
        onStoreNameChange = viewModel::onStoreNameChange,
        onStoreColorChange = viewModel::onStoreColorChange,
        onAisleNameChange = viewModel::onAisleNameChange,
        onDeleteStore = viewModel::delete,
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
    onDeleteStore: (id: String) -> String,
    onDeleteAisle: (aisleId: String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val resultEventBus = LocalResultEventBus.current

    val store = (state as? StoreUiState.Success)?.store
    val isValid = (state as? StoreUiState.Success)?.isValid == true
    val title = (state as? StoreUiState.Success)?.title.orEmpty()

    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                actions = {
                    IconButton(
                        shape = MaterialTheme.shapes.small,
                        onClick = { showConfirmDialog = true },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = stringResource(
                                R.string.delete_store,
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
                    ),
                ) { size ->
                    IntOffset(x = size.width, y = size.height)
                },
                exit = slideOut(
                    tween(
                        200,
                        easing = FastOutLinearInEasing,
                    ),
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
            StoreUiState.Deleted,
            -> Box(modifier = Modifier.padding(padding))

            is StoreUiState.Success -> {
                StoreContent(
                    state = state,
                    onStoreNameChange = onStoreNameChange,
                    onStoreColorChange = onStoreColorChange,
                    onAisleNameChange = onAisleNameChange,
                    onDeleteAisle = onDeleteAisle,
                    contentPadding = padding,
                )

                if (showConfirmDialog) {
                    ConfirmDialog(
                        title = stringResource(R.string.item_delete_confirmation_title, state.store.name),
                        text = stringResource(R.string.store_delete_confirmation_desc) +
                            if (state.productCount > 0) {
                                "\n\n" + pluralStringResource(
                                    R.plurals.store_delete_confirmation_desc,
                                    state.productCount,
                                    state.productCount,
                                )
                            } else {
                                ""
                            },
                        onConfirm = {
                            showConfirmDialog = false

                            onDeleteStore(state.store.id).let { id ->
                                resultEventBus.sendResult(
                                    resultKey = "deleted_store_meta",
                                    result = DeletedStoreMeta(id = id, name = state.store.name),
                                )
                            }
                        },
                        onDismissRequest = { showConfirmDialog = false },
                    )
                }
            }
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
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
        modifier = modifier.padding(
            PaddingValues(
                top = contentPadding.calculateTopPadding() +
                    dimensionResource(R.dimen.spacing_small),
            ),
        ),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_small)),
        ) {
            LabeledSection(title = stringResource(R.string.store_name)) {
                val storeNameState = rememberTextFieldState(store.name)

                LaunchedEffect(storeNameState) {
                    snapshotFlow { storeNameState.text.toString() }
                        .collect { onStoreNameChange(it) }
                }

                AppTextField(
                    placeholder = stringResource(R.string.store_name),
                    state = storeNameState,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            LabeledSection(title = stringResource(R.string.store_color)) {
                StoreColorSelector(selectedColor = store.color, onColorSelect = onStoreColorChange)
            }
        }

        LabeledSection(
            title = stringResource(R.string.store_aisles),
            headerPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spacing_small)),
            modifier = Modifier.weight(1f),
        ) {
            if (aisles.isEmpty()) {
                EmptyState(
                    iconRes = R.drawable.list,
                    messageRes = R.string.empty_aisles,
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
                            AppListItem(
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.drag_indicator),
                                        contentDescription = stringResource(
                                            R.string.aisle_drag_to_reorder,
                                            aisle.name,
                                        ),
                                    )
                                },
                                content = {
                                    val aisleNameState = rememberTextFieldState(aisle.name)

                                    LaunchedEffect(aisleNameState) {
                                        snapshotFlow { aisleNameState.text.toString() }.collect {
                                            onAisleNameChange(aisle.id, it)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = aisle.pos.toString().padStart(2, '0'),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                        )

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
                                                top = dimensionResource(R.dimen.spacing_small),
                                                bottom = dimensionResource(R.dimen.spacing_small),
                                            ),
                                            modifier = Modifier
                                                .heightIn(40.dp)
                                                .weight(1f),
                                        )
                                    }
                                },
                                trailingContent = {
                                    IconButton(
                                        shape = MaterialTheme.shapes.small,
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
                                },
                            )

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
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
        modifier = modifier
            .selectableGroup()
            .horizontalScroll(rememberScrollState()),
    ) {
        StoreColor.entries.forEach { color ->
            val isSelected = color == selectedColor

            Box(
                modifier = Modifier
                    .clip(shape = RoundedCornerShape(6.dp))
                    .size(48.dp)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onColorSelect(color) },
                    )
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(dimensionResource(R.dimen.spacing_xsmall))
                    .background(
                        color = color.toColor(),
                        shape = RoundedCornerShape(4.dp),
                    )
                    .semantics { contentDescription = color.name },
            )
        }
    }
}

private class StoreParameterProvider : PreviewParameterProvider<StoreUiState> {
    private val store = PreviewData.stores.first()

    override val values: Sequence<StoreUiState> = sequenceOf(
        StoreUiState.Loading,
        StoreUiState.Success(
            store = store,
            aisles = emptyList(),
            title = store.name,
            productCount = 0,
            isValid = false,
        ),
        StoreUiState.Success(
            store = store,
            aisles = PreviewData.aisles.filter { it.storeId == store.id },
            title = store.name,
            productCount = 3,
            isValid = true,
        ),
    )

    override fun getDisplayName(index: Int): String? = listOf("Loading", "Empty", "Content").getOrNull(index)?.let {
        "${index + 1}: $it"
    }
}

@Preview
@Composable
private fun StoreScreenPreview(@PreviewParameter(StoreParameterProvider::class) state: StoreUiState) {
    AislingTheme {
        CompositionLocalProvider(LocalResultEventBus provides ResultEventBus()) {
            StoreScreen(
                state = state,
                aisleNameState = TextFieldState(),
                onAddAisle = {},
                onStoreNameChange = {},
                onStoreColorChange = {},
                onAisleNameChange = { _, _ -> },
                onDeleteStore = { "" },
                onDeleteAisle = {},
                onSave = {},
                onBack = {},
            )
        }
    }
}
