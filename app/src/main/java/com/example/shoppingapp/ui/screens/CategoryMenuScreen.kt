package com.example.shoppingapp.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.ui.components.SearchBar
import com.example.shoppingapp.localization.LocalAppStrings
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryMenuScreen(
    mainCategories: List<MainCategory>,
    selectedMainCategoryId: Int?,
    onCategorySelected: (Int?) -> Unit,
    onAddCategory: (name: String, detail: String) -> Unit,
    onRenameCategory: (id: Int, name: String, detail: String) -> Unit,
    onDeleteCategory: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current

    var searchBarBounds by remember { mutableStateOf<Rect?>(null) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<MainCategory?>(null) }
    var nameInput by rememberSaveable { mutableStateOf("") }
    var detailInput by rememberSaveable { mutableStateOf("") }

    val filteredCategories by remember(mainCategories, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim()
            if (q.isBlank()) mainCategories
            else mainCategories.filter {
                it.name.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true)
            }
        }
    }

    fun openAdd() {
        nameInput = ""
        detailInput = ""
        showAddDialog = true
    }

    fun openEdit(category: MainCategory) {
        nameInput = category.name
        detailInput = category.detail
        showEditDialog = category
    }

    LaunchedEffect(listState, focusManager) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { it }
            .collect { focusManager.clearFocus() }
    }

    DisposableEffect(Unit) {
        onDispose {
            focusManager.clearFocus()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(searchBarBounds) {
                // Clear focus whenever the user taps outside the SearchBar (even on clickable cards).
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val down = event.changes.firstOrNull { it.changedToDownIgnoreConsumed() } ?: continue
                        val bounds = searchBarBounds ?: continue
                        if (!bounds.contains(down.position)) {
                            focusManager.clearFocus()
                        }
                    }
                }
            },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(strings.categoryTitle, fontWeight = FontWeight.Bold) },
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openAdd() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(strings.categoryAdd) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchBar(
                    modifier = Modifier.onGloballyPositioned { coords ->
                        searchBarBounds = coords.boundsInRoot()
                    },
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = {
                        searchQuery = ""
                        focusManager.clearFocus()
                    }
                )
            }

            item {
                Text(
                    text = strings.categoryInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                CategoryMenuCard(
                    title = strings.categoryAll,
                    subtitle = strings.categoryShowOrders,
                    selected = selectedMainCategoryId == null,
                    leading = {
                        CategoryBadge(icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                tint = Color.White
                            )
                        })
                    },
                    onClick = { onCategorySelected(null) },
                    trailing = {
                        if (selectedMainCategoryId == null) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }

            items(filteredCategories, key = { it.id }) { category ->
                val isSelected = selectedMainCategoryId == category.id
                CategoryMenuCard(
                    title = category.name,
                    subtitle = category.detail.trim().ifBlank { strings.categoryShowOrders },
                    selected = isSelected,
                    leading = {
                        CategoryBadge(text = category.name.take(1))
                    },
                    onClick = { onCategorySelected(category.id) },
                    trailing = {
                        IconButton(onClick = { openEdit(category) }) {
                            Icon(Icons.Default.Edit, contentDescription = strings.categoryEdit)
                        }
                        IconButton(onClick = { onDeleteCategory(category.id) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = strings.categoryDelete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        }
    }

    if (showAddDialog || showEditDialog != null) {
        val isEdit = showEditDialog != null
        val trimmedName = nameInput.trim()
        val trimmedDetail = detailInput.trim()
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                showEditDialog = null
            },
            title = { Text(if (isEdit) strings.categoryDialogEditTitle else strings.categoryDialogNewTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(strings.categoryNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    OutlinedTextField(
                        value = detailInput,
                        onValueChange = { detailInput = it },
                        label = { Text(strings.categoryDetailLabel) },
                        placeholder = { Text(strings.categoryDetailPlaceholder) },
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = trimmedName.isNotBlank(),
                    onClick = {
                        if (trimmedName.isNotBlank()) {
                            if (isEdit) {
                                showEditDialog?.let { onRenameCategory(it.id, trimmedName, trimmedDetail) }
                            } else {
                                onAddCategory(trimmedName, trimmedDetail)
                            }
                        }
                        showAddDialog = false
                        showEditDialog = null
                    }
                ) {
                    Text(strings.actionSave)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    showEditDialog = null
                }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun CategoryMenuCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    leading: @Composable () -> Unit,
    onClick: () -> Unit,
    trailing: @Composable RowScope.() -> Unit
) {
    val targetContainer = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val containerColor by animateColorAsState(targetValue = targetContainer, label = "category_card_container")
    val targetBorder = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderColor by animateColorAsState(targetValue = targetBorder, label = "category_card_border")

    val shape = RoundedCornerShape(20.dp)

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, borderColor), shape),
        onClick = onClick,
        shape = shape,
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

@Composable
private fun CategoryBadge(
    text: String? = null,
    icon: (@Composable () -> Unit)? = null
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        when {
            icon != null -> icon()
            !text.isNullOrBlank() -> Text(
                text = text.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
