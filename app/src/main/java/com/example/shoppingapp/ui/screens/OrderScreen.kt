package com.example.shoppingapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.FilterOption
import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.UserSubCategory
import com.example.shoppingapp.ui.components.AddOrderDialog
import com.example.shoppingapp.ui.components.AnimatedOrderCard
import com.example.shoppingapp.ui.components.CategoryFilterChips
import com.example.shoppingapp.ui.components.CompactOrderItem
import com.example.shoppingapp.ui.components.EmptyOrdersCard
import com.example.shoppingapp.ui.components.EditOrderDialog
import com.example.shoppingapp.ui.components.GridOrderItem
import com.example.shoppingapp.ui.components.OrderSummaryCard
import com.example.shoppingapp.ui.components.SearchBar
import com.example.shoppingapp.ui.components.ViewModeSelector
import com.example.shoppingapp.ui.theme.OrderListViewMode
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.SummaryCardDensity
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.util.OgPreviewImageExtractor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    mainCategories: List<MainCategory>,
    orders: SnapshotStateList<Order>,
    userSubCategories: List<UserSubCategory>,
    disabledBuiltInSubCategoryIds: Set<String>,
    builtInSubCategoryColors: Map<String, Int>,
    selectedMainCategoryId: Int?,
    summaryCardDensity: SummaryCardDensity,
    viewMode: OrderListViewMode,
    onViewModeChange: (OrderListViewMode) -> Unit,
    nextOrderId: Int,
    onNextOrderIdChange: (Int) -> Unit,
    onOrdersChange: (List<Order>) -> Unit,
    onMainCategoryChange: (Int?) -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var newOrderTitle by rememberSaveable { mutableStateOf("") }
    var newOrderPriority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var newOrderMainCategoryId by rememberSaveable { mutableStateOf(selectedMainCategoryId) }
    var newOrderSubCategoryId by rememberSaveable { mutableStateOf(BuiltInSubCategoryIds.OTHER) }
    var newOrderNote by rememberSaveable { mutableStateOf("") }
    var newOrderBudget by rememberSaveable { mutableStateOf("") }
    var newOrderLink by rememberSaveable { mutableStateOf("") }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(FilterOption.ALL) }
    var selectedSubCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    var selectionMode by rememberSaveable { mutableStateOf(false) }
    val selectedOrderIds = remember { mutableStateListOf<Int>() }

    var editingOrderId by rememberSaveable { mutableIntStateOf(-1) }
    var editOrderTitle by rememberSaveable { mutableStateOf("") }
    var editOrderPriority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var editOrderMainCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }
    var editOrderSubCategoryId by rememberSaveable { mutableStateOf(BuiltInSubCategoryIds.OTHER) }
    var editOrderNote by rememberSaveable { mutableStateOf("") }
    var editOrderBudget by rememberSaveable { mutableStateOf("") }
    var editOrderLink by rememberSaveable { mutableStateOf("") }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var searchBarBounds by remember { mutableStateOf<Rect?>(null) }

    BackHandler(enabled = selectionMode && !showAddDialog && editingOrderId == -1) {
        // Match common UX: back closes multi-select rather than exiting the app.
        selectionMode = false
        selectedOrderIds.clear()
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

    val subCategoryOptions = remember(strings, userSubCategories, disabledBuiltInSubCategoryIds, builtInSubCategoryColors) {
        val builtIns = strings.builtInSubCategoryOptions
            .filter { it.id !in disabledBuiltInSubCategoryIds }
            .map { opt ->
                opt.copy(colorArgb = builtInSubCategoryColors[opt.id])
            }
        builtIns + userSubCategories.map {
            SubCategoryOption(id = it.id, name = it.name, iconId = it.iconId, colorArgb = it.colorArgb, isCustom = true)
        }
    }
    val subCategoryById = remember(subCategoryOptions) {
        subCategoryOptions.associateBy { it.id }
    }
    val otherSubCategoryOption = remember(subCategoryById, strings) {
        subCategoryById[BuiltInSubCategoryIds.OTHER]
            ?: SubCategoryOption(id = BuiltInSubCategoryIds.OTHER, name = "Other", iconId = com.example.shoppingapp.model.defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.OTHER), colorArgb = null, isCustom = false)
    }

    val filteredOrders by remember(orders, searchQuery, selectedFilter, selectedMainCategoryId, selectedSubCategoryId) {
        derivedStateOf {
            orders.filter { order ->
                val matchesSearch = order.title.contains(searchQuery, ignoreCase = true) ||
                        order.note.contains(searchQuery, ignoreCase = true) ||
                        order.link.contains(searchQuery, ignoreCase = true)
                val matchesFilter = when (selectedFilter) {
                    FilterOption.ALL -> true
                    FilterOption.PENDING -> !order.received
                    FilterOption.RECEIVED -> order.received
                }
                val matchesMainCategory = selectedMainCategoryId == null || order.mainCategoryId == selectedMainCategoryId
                val matchesSubCategory = selectedSubCategoryId == null || order.subCategoryId == selectedSubCategoryId
                matchesSearch && matchesFilter && matchesMainCategory && matchesSubCategory
            }.sortedWith(
                compareBy<Order> { it.received }
                    .thenBy { order ->
                        when (order.priority) {
                            Priority.HIGH -> 0
                            Priority.MEDIUM -> 1
                            Priority.LOW -> 2
                        }
                    }
                    .thenByDescending { it.createdAt }
            )
        }
    }

    fun fetchAndAttachPreviewImage(orderId: Int, link: String) {
        val normalizedLink = link.trim()
        if (normalizedLink.isEmpty()) return

        scope.launch {
            val previewUrl = OgPreviewImageExtractor.fetchPreviewImageUrl(normalizedLink)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: return@launch

            val index = orders.indexOfFirst { it.id == orderId }
            if (index == -1) return@launch

            // If the user edited the link while we were fetching, don't write stale data.
            if (orders[index].link.trim() != normalizedLink) return@launch

            if (orders[index].previewImageUrl != previewUrl) {
                orders[index] = orders[index].copy(
                    previewImageUrl = previewUrl
                )
                onOrdersChange(orders)
            }
        }
    }

    fun addOrder() {
        val title = newOrderTitle.trim()
        if (title.isEmpty()) return
        val newId = nextOrderId

        val budgetValue = newOrderBudget
            .trim()
            .takeIf { it.isNotEmpty() }
            ?.replace(',', '.')
            ?.toDoubleOrNull()

        val linkValue = newOrderLink.trim()

        orders.add(0, Order(
            id = newId,
            title = title,
            received = false,
            priority = newOrderPriority,
            mainCategoryId = newOrderMainCategoryId,
            subCategoryId = newOrderSubCategoryId,
            note = newOrderNote.trim(),
            budget = budgetValue,
            link = linkValue
        ))
        onNextOrderIdChange(newId + 1)
        onOrdersChange(orders)

        // Fetch OG preview image after saving (best-effort). Coil will take care of image caching.
        if (linkValue.isNotBlank()) {
            fetchAndAttachPreviewImage(orderId = newId, link = linkValue)
        }

        newOrderTitle = ""
        newOrderNote = ""
        newOrderBudget = ""
        newOrderLink = ""
        newOrderPriority = Priority.MEDIUM
        newOrderSubCategoryId = BuiltInSubCategoryIds.OTHER
        newOrderMainCategoryId = selectedMainCategoryId
        showAddDialog = false
    }

    fun openEdit(order: Order) {
        editingOrderId = order.id
        editOrderTitle = order.title
        editOrderPriority = order.priority
        editOrderMainCategoryId = order.mainCategoryId
        editOrderSubCategoryId = order.subCategoryId
        editOrderNote = order.note
        editOrderBudget = order.budget?.toString() ?: ""
        editOrderLink = order.link
    }

    fun saveEdit() {
        val id = editingOrderId
        if (id == -1) return

        val title = editOrderTitle.trim()
        if (title.isEmpty()) return

        val budgetValue = editOrderBudget
            .trim()
            .takeIf { it.isNotEmpty() }
            ?.replace(',', '.')
            ?.toDoubleOrNull()

        val linkValue = editOrderLink.trim()

        val index = orders.indexOfFirst { it.id == id }
        if (index != -1) {
            val previousLink = orders[index].link.trim()
            val linkChanged = previousLink != linkValue
            val nextPreviewUrl = when {
                linkValue.isBlank() -> null
                linkChanged -> null
                else -> orders[index].previewImageUrl
            }

            orders[index] = orders[index].copy(
                title = title,
                priority = editOrderPriority,
                mainCategoryId = editOrderMainCategoryId,
                subCategoryId = editOrderSubCategoryId,
                note = editOrderNote.trim(),
                budget = budgetValue,
                link = linkValue,
                previewImageUrl = nextPreviewUrl
            )
            onOrdersChange(orders)

            if (linkValue.isNotBlank() && (linkChanged || nextPreviewUrl == null)) {
                fetchAndAttachPreviewImage(orderId = id, link = linkValue)
            }
        }

        editingOrderId = -1
    }

    fun rebuy(order: Order) {
        val newId = nextOrderId
        orders.add(
            0,
            order.copy(
                id = newId,
                received = false,
                createdAt = System.currentTimeMillis()
            )
        )
        onNextOrderIdChange(newId + 1)
        onOrdersChange(orders)
    }

    fun exitSelectionMode() {
        selectionMode = false
        selectedOrderIds.clear()
    }

    fun toggleSelection(orderId: Int) {
        if (selectedOrderIds.contains(orderId)) {
            selectedOrderIds.remove(orderId)
        } else {
            selectedOrderIds.add(orderId)
        }
        if (selectedOrderIds.isEmpty()) selectionMode = false
    }

    fun startSelectionWith(orderId: Int) {
        if (!selectionMode) {
            selectionMode = true
            selectedOrderIds.clear()
            selectedOrderIds.add(orderId)
        } else {
            toggleSelection(orderId)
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
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            if (selectionMode) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = strings.selectedCountLabel(selectedOrderIds.size),
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    navigationIcon = {
                        IconButton(onClick = ::exitSelectionMode) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.multiSelectCloseContentDescription
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (selectedOrderIds.isNotEmpty()) {
                                    val ids = selectedOrderIds.toSet()
                                    orders.removeAll { it.id in ids }
                                    onOrdersChange(orders)
                                    exitSelectionMode()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = strings.multiSelectDeleteContentDescription
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            } else {
                CenterAlignedTopAppBar(
                    title = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    strings.orderScreenTitle,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    strings.pendingOrdersLabel(orders.count { !it.received }),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    navigationIcon = {
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                                .clickable { onNavigateToCategories() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onNavigateToSettings
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = strings.orderSettingsContentDescription
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        floatingActionButton = {
            if (!selectionMode) {
                ExtendedFloatingActionButton(
                    onClick = {
                        newOrderMainCategoryId = selectedMainCategoryId
                        newOrderSubCategoryId = BuiltInSubCategoryIds.OTHER
                        showAddDialog = true
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(strings.newOrder) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OrderSummaryCard(
                    total = orders.size,
                    pending = orders.count { !it.received },
                    received = orders.count { it.received },
                    highPriority = orders.count { !it.received && it.priority == Priority.HIGH },
                    selectedFilter = selectedFilter,
                    onFilterChange = { selectedFilter = it },
                    density = summaryCardDensity
                )
            }

            item {
                SearchBar(
                    modifier = Modifier.onGloballyPositioned { coords ->
                        searchBarBounds = coords.boundsInRoot()
                    },
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = ""; focusManager.clearFocus() }
                )
            }

            item {
                CategoryFilterChips(
                    selectedCategoryId = selectedSubCategoryId,
                    onCategoryChange = { selectedSubCategoryId = it },
                    categories = subCategoryOptions
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.orderListLabel(filteredOrders.size),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (searchQuery.isNotEmpty() || selectedFilter != FilterOption.ALL || selectedSubCategoryId != null) {
                            TextButton(onClick = {
                                searchQuery = ""
                                selectedFilter = FilterOption.ALL
                                selectedSubCategoryId = null
                                onMainCategoryChange(null)
                            }) {
                                Text(strings.clearFilters)
                            }
                        }
                        ViewModeSelector(
                            currentMode = viewMode,
                            onModeChange = onViewModeChange
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item { EmptyOrdersCard(hasFilters = searchQuery.isNotEmpty() || selectedFilter != FilterOption.ALL) }
            } else {
                when (viewMode) {
                    OrderListViewMode.CARD -> {
                        items(
                            items = filteredOrders,
                            key = { it.id }
                        ) { order ->
                            val resolvedSubCategory = subCategoryById[order.subCategoryId] ?: otherSubCategoryOption
                            AnimatedOrderCard(
                                order = order,
                                subCategory = resolvedSubCategory,
                                onMarkReceived = {
                                    val index = orders.indexOfFirst { it.id == order.id }
                                    if (index != -1 && !orders[index].received) {
                                        orders[index] = orders[index].copy(received = true)
                                        onOrdersChange(orders)
                                    }
                                },
                                onEdit = { openEdit(order) },
                                onRebuy = { rebuy(order) },
                                onRemove = {
                                    orders.remove(order)
                                    onOrdersChange(orders)
                                },
                                selectionMode = selectionMode,
                                selected = selectedOrderIds.contains(order.id),
                                onClick = { toggleSelection(order.id) },
                                onLongPress = { startSelectionWith(order.id) }
                            )
                        }
                    }
                    OrderListViewMode.COMPACT -> {
                        items(
                            items = filteredOrders,
                            key = { it.id }
                        ) { order ->
                            val resolvedSubCategory = subCategoryById[order.subCategoryId] ?: otherSubCategoryOption
                            CompactOrderItem(
                                order = order,
                                subCategory = resolvedSubCategory,
                                selectionMode = selectionMode,
                                selected = selectedOrderIds.contains(order.id),
                                onClick = {
                                    if (selectionMode) {
                                        toggleSelection(order.id)
                                    } else {
                                        openEdit(order)
                                    }
                                },
                                onLongPress = { startSelectionWith(order.id) }
                            )
                        }
                    }
                    OrderListViewMode.GRID -> {
                        // For grid, we'll use a nested grid pattern since we're in LazyColumn
                        // Group items in pairs and render each pair as a Row
                        val chunkedOrders = filteredOrders.chunked(2)
                        items(
                            items = chunkedOrders,
                            key = { chunk -> chunk.firstOrNull()?.id ?: 0 }
                        ) { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                chunk.forEach { order ->
                                    val resolvedSubCategory = subCategoryById[order.subCategoryId] ?: otherSubCategoryOption
                                    Box(modifier = Modifier.weight(1f)) {
                                        GridOrderItem(
                                            order = order,
                                            subCategory = resolvedSubCategory,
                                            selectionMode = selectionMode,
                                            selected = selectedOrderIds.contains(order.id),
                                            onClick = {
                                                if (selectionMode) {
                                                    toggleSelection(order.id)
                                                } else {
                                                    openEdit(order)
                                                }
                                            },
                                            onLongPress = { startSelectionWith(order.id) }
                                        )
                                    }
                                }
                                // If odd number of items, add empty spacer
                                if (chunk.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddOrderDialog(
            title = newOrderTitle,
            onTitleChange = { newOrderTitle = it },
            priority = newOrderPriority,
            onPriorityChange = { newOrderPriority = it },
            mainCategoryId = newOrderMainCategoryId,
            onMainCategoryChange = { newOrderMainCategoryId = it },
            mainCategories = mainCategories,
            subCategoryId = newOrderSubCategoryId,
            onSubCategoryChange = { newOrderSubCategoryId = it },
            subCategoryOptions = subCategoryOptions,
            note = newOrderNote,
            onNoteChange = { newOrderNote = it },
            budget = newOrderBudget,
            onBudgetChange = { newOrderBudget = it },
            link = newOrderLink,
            onLinkChange = { newOrderLink = it },
            onDismiss = { showAddDialog = false },
            onConfirm = ::addOrder
        )
    }

    if (editingOrderId != -1) {
        EditOrderDialog(
            title = editOrderTitle,
            onTitleChange = { editOrderTitle = it },
            priority = editOrderPriority,
            onPriorityChange = { editOrderPriority = it },
            mainCategoryId = editOrderMainCategoryId,
            onMainCategoryChange = { editOrderMainCategoryId = it },
            mainCategories = mainCategories,
            subCategoryId = editOrderSubCategoryId,
            onSubCategoryChange = { editOrderSubCategoryId = it },
            subCategoryOptions = subCategoryOptions,
            note = editOrderNote,
            onNoteChange = { editOrderNote = it },
            budget = editOrderBudget,
            onBudgetChange = { editOrderBudget = it },
            link = editOrderLink,
            onLinkChange = { editOrderLink = it },
            onDismiss = { editingOrderId = -1 },
            onConfirm = ::saveEdit
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderPreview() {
    ShoppingAppTheme {
        val previewOrders = remember {
            mutableStateListOf(
                Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK, note = "Taze kavrulmuş tercih edilsin"),
                Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK)
            )
        }
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            orders = previewOrders,
            userSubCategories = emptyList(),
            disabledBuiltInSubCategoryIds = emptySet(),
            builtInSubCategoryColors = emptyMap(),
            selectedMainCategoryId = null,
            summaryCardDensity = SummaryCardDensity.COMFORTABLE,
            viewMode = OrderListViewMode.CARD,
            onViewModeChange = {},
            nextOrderId = (previewOrders.maxOfOrNull { it.id } ?: 0) + 1,
            onNextOrderIdChange = {},
            onOrdersChange = {},
            onMainCategoryChange = {},
            onNavigateToCategories = {},
            onNavigateToSettings = {}
        )
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun OrderPreviewDark() {
    ShoppingAppTheme(themeMode = ThemeMode.DARK) {
        val previewOrders = remember {
            mutableStateListOf(
                Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK, note = "Taze kavrulmuş tercih edilsin"),
                Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK)
            )
        }
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            orders = previewOrders,
            userSubCategories = emptyList(),
            disabledBuiltInSubCategoryIds = emptySet(),
            builtInSubCategoryColors = emptyMap(),
            selectedMainCategoryId = null,
            summaryCardDensity = SummaryCardDensity.COMFORTABLE,
            viewMode = OrderListViewMode.CARD,
            onViewModeChange = {},
            nextOrderId = (previewOrders.maxOfOrNull { it.id } ?: 0) + 1,
            onNextOrderIdChange = {},
            onOrdersChange = {},
            onMainCategoryChange = {},
            onNavigateToCategories = {},
            onNavigateToSettings = {}
        )
    }
}
