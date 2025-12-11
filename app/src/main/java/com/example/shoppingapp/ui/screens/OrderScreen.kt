package com.example.shoppingapp.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.FilterOption
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategory
import com.example.shoppingapp.ui.components.AddOrderDialog
import com.example.shoppingapp.ui.components.AnimatedOrderCard
import com.example.shoppingapp.ui.components.CategoryFilterChips
import com.example.shoppingapp.ui.components.EmptyOrdersCard
import com.example.shoppingapp.ui.components.OrderSummaryCard
import com.example.shoppingapp.ui.components.SearchBar
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.ui.theme.TweenSettings
import com.example.shoppingapp.ui.strings.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    mainCategories: List<MainCategory>,
    orders: SnapshotStateList<Order>,
    selectedMainCategoryId: Int?,
    nextOrderId: Int,
    onNextOrderIdChange: (Int) -> Unit,
    onOrdersChange: (List<Order>) -> Unit,
    onMainCategoryChange: (Int?) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    var newOrderTitle by rememberSaveable { mutableStateOf("") }
    var newOrderPriority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var newOrderMainCategoryId by rememberSaveable { mutableStateOf(selectedMainCategoryId) }
    var newOrderSubCategory by rememberSaveable { mutableStateOf(SubCategory.OTHER) }
    var newOrderNote by rememberSaveable { mutableStateOf("") }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(FilterOption.ALL) }
    var selectedSubCategory by rememberSaveable { mutableStateOf<SubCategory?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    var settingsClicked by remember { mutableStateOf(false) }
    val settingsRotation by animateFloatAsState(
        targetValue = if (settingsClicked) 180f else 0f,
        animationSpec = TweenSettings,
        finishedListener = { settingsClicked = false },
        label = "settingsRotation"
    )

    val filteredOrders by remember(orders, searchQuery, selectedFilter, selectedMainCategoryId, selectedSubCategory) {
        derivedStateOf {
            orders.filter { order ->
                val matchesSearch = order.title.contains(searchQuery, ignoreCase = true) ||
                        order.note.contains(searchQuery, ignoreCase = true)
                val matchesFilter = when (selectedFilter) {
                    FilterOption.ALL -> true
                    FilterOption.PENDING -> !order.received
                    FilterOption.RECEIVED -> order.received
                }
                val matchesMainCategory = selectedMainCategoryId == null || order.mainCategoryId == selectedMainCategoryId
                val matchesSubCategory = selectedSubCategory == null || order.subCategory == selectedSubCategory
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

    fun addOrder() {
        val title = newOrderTitle.trim()
        if (title.isEmpty()) return
        val newId = nextOrderId
        orders.add(0, Order(
            id = newId,
            title = title,
            received = false,
            priority = newOrderPriority,
            mainCategoryId = newOrderMainCategoryId,
            subCategory = newOrderSubCategory,
            note = newOrderNote.trim()
        ))
        onNextOrderIdChange(newId + 1)
        onOrdersChange(orders)
        newOrderTitle = ""
        newOrderNote = ""
        newOrderPriority = Priority.MEDIUM
        newOrderSubCategory = SubCategory.OTHER
        newOrderMainCategoryId = selectedMainCategoryId
        showAddDialog = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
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
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(48.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            settingsClicked = true
                            onNavigateToSettings()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = strings.orderSettingsContentDescription,
                            modifier = Modifier.rotate(settingsRotation)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    newOrderMainCategoryId = selectedMainCategoryId
                    newOrderSubCategory = SubCategory.OTHER
                    showAddDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(strings.newOrder) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                    onFilterChange = { selectedFilter = it }
                )
            }

            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = ""; focusManager.clearFocus() }
                )
            }

            item {
                CategoryFilterChips(
                    selectedCategory = selectedSubCategory,
                    onCategoryChange = { selectedSubCategory = it },
                    categories = SubCategory.entries.toList()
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
                    if (searchQuery.isNotEmpty() || selectedFilter != FilterOption.ALL || selectedSubCategory != null) {
                        TextButton(onClick = {
                            searchQuery = ""
                            selectedFilter = FilterOption.ALL
                            selectedSubCategory = null
                            onMainCategoryChange(null)
                        }) {
                            Text(strings.clearFilters)
                        }
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item { EmptyOrdersCard(hasFilters = searchQuery.isNotEmpty() || selectedFilter != FilterOption.ALL) }
            } else {
                items(
                    items = filteredOrders,
                    key = { it.id }
                ) { order ->
                    AnimatedOrderCard(
                        order = order,
                        onMarkReceived = {
                            val index = orders.indexOfFirst { it.id == order.id }
                            if (index != -1 && !orders[index].received) {
                                orders[index] = orders[index].copy(received = true)
                                onOrdersChange(orders)
                            }
                        },
                        onRemove = {
                            orders.remove(order)
                            onOrdersChange(orders)
                        }
                    )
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
            subCategory = newOrderSubCategory,
            onSubCategoryChange = { newOrderSubCategory = it },
            note = newOrderNote,
            onNoteChange = { newOrderNote = it },
            onDismiss = { showAddDialog = false },
            onConfirm = ::addOrder
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderPreview() {
    ShoppingAppTheme {
        val previewOrders = remember {
            mutableStateListOf(
                Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategory = SubCategory.DRINK, note = "Taze kavrulmuş tercih edilsin"),
                Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.DRINK)
            )
        }
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            orders = previewOrders,
            selectedMainCategoryId = null,
            nextOrderId = (previewOrders.maxOfOrNull { it.id } ?: 0) + 1,
            onNextOrderIdChange = {},
            onOrdersChange = {},
            onMainCategoryChange = {},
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
                Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategory = SubCategory.DRINK, note = "Taze kavrulmuş tercih edilsin"),
                Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.DRINK)
            )
        }
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            orders = previewOrders,
            selectedMainCategoryId = null,
            nextOrderId = (previewOrders.maxOfOrNull { it.id } ?: 0) + 1,
            onNextOrderIdChange = {},
            onOrdersChange = {},
            onMainCategoryChange = {},
            onNavigateToSettings = {}
        )
    }
}
