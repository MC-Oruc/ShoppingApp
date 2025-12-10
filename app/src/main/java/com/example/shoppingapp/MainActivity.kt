package com.example.shoppingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.ui.theme.*
import kotlinx.coroutines.launch

// Animasyon Spec'leri - Sabit tanımlar (her seferinde yeniden oluşturulmaz)
private val TweenFast = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
private val TweenMedium = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)
private val TweenSettings = tween<Float>(durationMillis = 400, easing = FastOutSlowInEasing)
private val ExpandEnterSpec = tween<IntSize>(durationMillis = 150, easing = FastOutSlowInEasing)
private val ExpandExitSpec = tween<IntSize>(durationMillis = 100, easing = FastOutSlowInEasing)
private val FadeEnterSpec = tween<Float>(durationMillis = 150, easing = FastOutSlowInEasing)
private val FadeExitSpec = tween<Float>(durationMillis = 100, easing = FastOutSlowInEasing)

// Öncelik Seviyesi
enum class Priority(val label: String, val icon: ImageVector) {
    HIGH("Yüksek", Icons.Default.KeyboardArrowUp),
    MEDIUM("Normal", Icons.Default.Done),
    LOW("Düşük", Icons.Default.KeyboardArrowDown)
}

// Filtre seçenekleri
enum class FilterOption(val label: String) {
    ALL("Tümü"),
    PENDING("Bekleyen"),
    RECEIVED("Alındı")
}

// Ana kategori
data class MainCategory(
    val id: Int,
    val name: String
)

// Alt kategori
enum class SubCategory(val label: String, val icon: ImageVector) {
    FOOD("Yiyecek", Icons.Default.Star),
    DRINK("İçecek", Icons.Default.Favorite),
    TOOL("Alet", Icons.Default.Build),
    PERSONAL("Kişisel", Icons.Default.Person),
    OTHER("Diğer", Icons.Default.MoreVert)
}

// Sipariş veri sınıfı
data class Order(
    val id: Int,
    val title: String,
    val received: Boolean,
    val priority: Priority = Priority.MEDIUM,
    val mainCategoryId: Int? = null,
    val subCategory: SubCategory = SubCategory.OTHER,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
            
            ShoppingAppTheme(themeMode = themeMode) {
                MainApp(
                    themeMode = themeMode,
                    onThemeChange = { themeMode = it }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainApp(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val mainCategories = remember {
        mutableStateListOf(
            MainCategory(1, "Ev"),
            MainCategory(2, "İş"),
            MainCategory(3, "Okul")
        )
    }
    var nextMainCategoryId by rememberSaveable { mutableIntStateOf(4) }
    var selectedMainCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HorizontalPager(
            state = pagerState,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                pagerSnapDistance = PagerSnapDistance.atMost(1),
                snapPositionalThreshold = 0.35f,
                snapAnimationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> CategoryMenuScreen(
                    mainCategories = mainCategories,
                    selectedMainCategoryId = selectedMainCategoryId,
                    onCategorySelected = { categoryId ->
                        selectedMainCategoryId = categoryId
                        scope.launch { pagerState.animateScrollToPage(1) }
                    },
                    onAddCategory = { name ->
                        if (name.isNotBlank()) {
                            mainCategories.add(MainCategory(nextMainCategoryId++, name.trim()))
                        }
                    },
                    onRenameCategory = { id, name ->
                        val index = mainCategories.indexOfFirst { it.id == id }
                        if (index != -1 && name.isNotBlank()) {
                            mainCategories[index] = mainCategories[index].copy(name = name.trim())
                        }
                    },
                    onDeleteCategory = { id ->
                        mainCategories.removeAll { it.id == id }
                        if (selectedMainCategoryId == id) {
                            selectedMainCategoryId = null
                        }
                    }
                )
                1 -> OrderScreen(
                    mainCategories = mainCategories,
                    selectedMainCategoryId = selectedMainCategoryId,
                    onMainCategoryChange = { selectedMainCategoryId = it },
                    onNavigateToSettings = {
                        scope.launch { pagerState.animateScrollToPage(2) }
                    }
                )
                2 -> SettingsScreen(
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                    onBack = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryMenuScreen(
    mainCategories: List<MainCategory>,
    selectedMainCategoryId: Int?,
    onCategorySelected: (Int?) -> Unit,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (Int, String) -> Unit,
    onDeleteCategory: (Int) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<MainCategory?>(null) }
    var inputText by rememberSaveable { mutableStateOf("") }
    
    fun openAdd() {
        inputText = ""
        showAddDialog = true
    }
    
    fun openEdit(category: MainCategory) {
        inputText = category.name
        showEditDialog = category
    }
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Kategoriler", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { openAdd() },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Kategori Ekle") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Ana kategorileri düzenleyin. Seçtiğiniz kategoriye göre orta ekrandaki siparişler süzülür.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onCategorySelected(null) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selectedMainCategoryId == null)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Tümü",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.weight(1f))
                        if (selectedMainCategoryId == null) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            
            items(mainCategories, key = { it.id }) { category ->
                val isSelected = selectedMainCategoryId == category.id
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                                    .clickable { onCategorySelected(category.id) }
                            ) {
                                Text(
                                    text = category.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onCategorySelected(category.id) }
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Bu kategoriye ait siparişleri göster",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        IconButton(onClick = { openEdit(category) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Düzenle")
                        }
                        IconButton(onClick = { onDeleteCategory(category.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Ekle / Düzenle Dialog
    if (showAddDialog || showEditDialog != null) {
        val isEdit = showEditDialog != null
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                showEditDialog = null
            },
            title = { Text(if (isEdit) "Kategori Düzenle" else "Yeni Kategori") },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Kategori adı") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (inputText.isNotBlank()) {
                        if (isEdit) {
                            showEditDialog?.let { onRenameCategory(it.id, inputText) }
                        } else {
                            onAddCategory(inputText)
                        }
                    }
                    showAddDialog = false
                    showEditDialog = null
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    showEditDialog = null
                }) {
                    Text("İptal")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    mainCategories: List<MainCategory>,
    selectedMainCategoryId: Int?,
    onMainCategoryChange: (Int?) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val orders = remember {
        mutableStateListOf(
            Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategory = SubCategory.DRINK, note = "Taze kavrulmuş tercih edilsin"),
            Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.DRINK),
            Order(3, "Granola 500g - Fıstık", false, Priority.LOW, mainCategoryId = 1, subCategory = SubCategory.FOOD, note = "Şekersiz olsun"),
            Order(4, "Deterjan 3L", false, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.TOOL),
            Order(5, "Şampuan", true, Priority.LOW, mainCategoryId = 2, subCategory = SubCategory.PERSONAL)
        )
    }
    
    var nextId by rememberSaveable { mutableIntStateOf(6) }
    var newOrderTitle by rememberSaveable { mutableStateOf("") }
    var newOrderPriority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var newOrderMainCategoryId by rememberSaveable { mutableStateOf(selectedMainCategoryId) }
    var newOrderSubCategory by rememberSaveable { mutableStateOf(SubCategory.OTHER) }
    var newOrderNote by rememberSaveable { mutableStateOf("") }
    
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(FilterOption.ALL) }
    var selectedSubCategory by rememberSaveable { mutableStateOf<SubCategory?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    
    val focusManager = LocalFocusManager.current
    
    // Ayarlar ikonu animasyonu
    var settingsClicked by remember { mutableStateOf(false) }
    val settingsRotation by animateFloatAsState(
        targetValue = if (settingsClicked) 180f else 0f,
        animationSpec = TweenSettings,
        finishedListener = { settingsClicked = false },
        label = "settingsRotation"
    )
    
    // Filtrelenmiş siparişler - derivedStateOf ile optimize edildi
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
        orders.add(0, Order(
            id = nextId++,
            title = title,
            received = false,
            priority = newOrderPriority,
            mainCategoryId = newOrderMainCategoryId,
            subCategory = newOrderSubCategory,
            note = newOrderNote.trim()
        ))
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
                                "Sipariş Takip",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${orders.count { !it.received }} bekleyen sipariş",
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
                            .clip(CircleShape)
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
                            contentDescription = "Ayarlar",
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
                text = { Text("Yeni Sipariş") },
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
            // Özet Kartı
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
            
            // Arama Çubuğu
            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = ""; focusManager.clearFocus() }
                )
            }
            
            // Kategori Filtreleri
            item {
                CategoryFilterChips(
                    selectedCategory = selectedSubCategory,
                    onCategoryChange = { selectedSubCategory = it },
                    categories = SubCategory.entries.toList()
                )
            }
            
            // Sipariş Başlığı
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Siparişler (${filteredOrders.size})",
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
                            Text("Filtreleri Temizle")
                        }
                    }
                }
            }
            
            // Siparişler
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
                            }
                        },
                        onRemove = { orders.remove(order) }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
    
    // Yeni Sipariş Dialog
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

@Composable
fun OrderSummaryCard(
    total: Int,
    pending: Int,
    received: Int,
    highPriority: Int,
    selectedFilter: FilterOption,
    onFilterChange: (FilterOption) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📊 Genel Durum",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (highPriority > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$highPriority öncelikli",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStatItem(
                        label = "Toplam",
                        value = total,
                        icon = Icons.AutoMirrored.Filled.List,
                        selected = selectedFilter == FilterOption.ALL,
                        onClick = { onFilterChange(FilterOption.ALL) },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatItem(
                        label = "Bekleyen",
                        value = pending,
                        icon = Icons.Default.Refresh,
                        selected = selectedFilter == FilterOption.PENDING,
                        onClick = { onFilterChange(FilterOption.PENDING) },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatItem(
                        label = "Alındı",
                        value = received,
                        icon = Icons.Default.CheckCircle,
                        selected = selectedFilter == FilterOption.RECEIVED,
                        onClick = { onFilterChange(FilterOption.RECEIVED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryStatItem(
    label: String,
    value: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f)
    val contentAlpha = if (selected) 1f else 0.85f
    
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        tonalElevation = if (selected) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = contentAlpha),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = contentAlpha)
            )
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Sipariş ara...") },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = "Temizle"
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onClear() })
    )
}

@Composable
fun FilterChips(
    selectedFilter: FilterOption,
    onFilterChange: (FilterOption) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FilterOption.entries) { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(filter.label) },
                leadingIcon = if (selectedFilter == filter) {
                    { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun CategoryFilterChips(
    selectedCategory: SubCategory?,
    onCategoryChange: (SubCategory?) -> Unit,
    categories: List<SubCategory>
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategoryChange(null) },
                label = { Text("Tüm Kategoriler") },
                leadingIcon = if (selectedCategory == null) {
                    { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
                } else null
            )
        }
        items(SubCategory.entries.filter { it in categories }) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategoryChange(if (selectedCategory == category) null else category) },
                label = { Text(category.label) },
                leadingIcon = {
                    Icon(
                        category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        }
    }
}

@Composable
fun AnimatedOrderCard(
    order: Order,
    onMarkReceived: () -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    // Scale animasyonu sadece durum değiştiğinde çalışır
    val scale by animateFloatAsState(
        targetValue = if (order.received) 0.98f else 1f,
        animationSpec = TweenMedium,
        label = "cardScale"
    )
    
    val priorityColor = when (order.priority) {
        Priority.HIGH -> if (order.received) 
            MaterialTheme.colorScheme.error.copy(alpha = 0.5f) 
        else MaterialTheme.colorScheme.error
        Priority.MEDIUM -> if (order.received)
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.tertiary
        Priority.LOW -> if (order.received)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (order.received)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (order.received) 0.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Öncelik göstergesi
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(priorityColor)
                    )
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = if (expanded) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Ellipsis,
                            textDecoration = if (order.received) TextDecoration.LineThrough else null,
                            color = if (order.received)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Kategori
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    order.subCategory.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.subCategory.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Text(
                                text = "•",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            // Öncelik
                            Text(
                                text = order.priority.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityColor
                            )
                        }
                    }
                }
                
                // Durum Badge
                StatusBadge(
                    received = order.received
                )
            }
            
            // Not (eğer varsa ve genişletilmişse)
            AnimatedVisibility(
                visible = expanded && order.note.isNotEmpty(),
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = order.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Aksiyon butonları
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!order.received) {
                        FilledTonalButton(
                            onClick = onMarkReceived,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Alındı")
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    
                    OutlinedButton(
                        onClick = onRemove,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Sil")
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(received: Boolean) {
    val backgroundColor = if (received)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.secondaryContainer
    
    val contentColor = if (received)
        MaterialTheme.colorScheme.onPrimaryContainer
    else
        MaterialTheme.colorScheme.onSecondaryContainer
    
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (received) Icons.Default.CheckCircle else Icons.Default.Refresh,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (received) "Alındı" else "Bekliyor",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyOrdersCard(hasFilters: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (hasFilters) Icons.Default.Clear else Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = if (hasFilters) "Sonuç bulunamadı" else "Henüz sipariş yok",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (hasFilters) 
                    "Farklı bir arama terimi veya filtre deneyin." 
                else 
                    "Yeni sipariş eklemek için + butonuna tıklayın.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderDialog(
    title: String,
    onTitleChange: (String) -> Unit,
    priority: Priority,
    onPriorityChange: (Priority) -> Unit,
    mainCategoryId: Int?,
    onMainCategoryChange: (Int?) -> Unit,
    mainCategories: List<MainCategory>,
    subCategory: SubCategory,
    onSubCategoryChange: (SubCategory) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Yeni Sipariş",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Sipariş Adı") },
                    placeholder = { Text("Örn. Filtre kahve 250g") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                
                // Ana Kategori Seçimi
                Text(
                    text = "Ana Kategori",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mainCategories) { cat ->
                        FilterChip(
                            selected = mainCategoryId == cat.id,
                            onClick = { onMainCategoryChange(cat.id) },
                            label = { Text(cat.name) }
                        )
                    }
                }
                
                // Alt Kategori Seçimi
                Text(
                    text = "Alt Kategori",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SubCategory.entries) { sub ->
                        FilterChip(
                            selected = subCategory == sub,
                            onClick = { onSubCategoryChange(sub) },
                            label = { Text(sub.label) },
                            leadingIcon = {
                                Icon(
                                    sub.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                
                // Öncelik Seçimi
                Text(
                    text = "Öncelik",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Priority.entries.size) { index ->
                        val p = Priority.entries[index]
                        val color = when (p) {
                            Priority.HIGH -> MaterialTheme.colorScheme.error
                            Priority.MEDIUM -> MaterialTheme.colorScheme.tertiary
                            Priority.LOW -> MaterialTheme.colorScheme.primary
                        }
                        FilterChip(
                            selected = priority == p,
                            onClick = { onPriorityChange(p) },
                            label = { Text(p.label, maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    p.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (priority == p) color else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.2f),
                                selectedLabelColor = color
                            )
                        )
                    }
                }
                
                // Not
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = { Text("Not (opsiyonel)") },
                    placeholder = { Text("Ek bilgi...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = title.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Görünüm",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            item {
                Card(
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column {
                        ThemeModeItem(
                            title = "Sistem Varsayılanı",
                            subtitle = "Cihaz ayarlarını takip et",
                            icon = Icons.Default.Phone,
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onThemeChange(ThemeMode.SYSTEM) }
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        
                        ThemeModeItem(
                            title = "Açık Tema",
                            subtitle = "Her zaman açık mod kullan",
                            icon = Icons.Default.Star,
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onThemeChange(ThemeMode.LIGHT) }
                        )
                        
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        
                        ThemeModeItem(
                            title = "Karanlık Tema",
                            subtitle = "Her zaman karanlık mod kullan",
                            icon = Icons.Default.Lock,
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onThemeChange(ThemeMode.DARK) }
                        )
                    }
                }
            }
            
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Hakkında",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            item {
                Card(
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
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
                                    Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = "Sipariş Takip",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Versiyon 2.0.0",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Text(
                            text = "Siparişlerinizi kolayca takip edin, kategorilere ayırın ve önceliklendirin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Özellikler",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            item {
                Card(
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureItem(
                            icon = Icons.Default.Search,
                            title = "Arama & Filtreleme",
                            description = "Siparişlerinizi hızlıca bulun"
                        )
                        FeatureItem(
                            icon = Icons.AutoMirrored.Filled.List,
                            title = "Kategoriler",
                            description = "Siparişleri kategorilere ayırın"
                        )
                        FeatureItem(
                            icon = Icons.Default.Warning,
                            title = "Öncelik Seviyeleri",
                            description = "Önemli siparişleri öne çıkarın"
                        )
                        FeatureItem(
                            icon = Icons.Default.Edit,
                            title = "Notlar",
                            description = "Siparişlere not ekleyin"
                        )
                        FeatureItem(
                            icon = Icons.Default.Lock,
                            title = "Tema Desteği",
                            description = "Açık, karanlık veya sistem teması"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeModeItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary 
                   else MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        RadioButton(
            selected = selected,
            onClick = onClick
        )
    }
}

@Composable
fun FeatureItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(8.dp)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderPreview() {
    ShoppingAppTheme {
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            selectedMainCategoryId = null,
            onMainCategoryChange = {},
            onNavigateToSettings = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    ShoppingAppTheme {
        SettingsScreen(
            themeMode = ThemeMode.SYSTEM,
            onThemeChange = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun OrderPreviewDark() {
    ShoppingAppTheme(themeMode = ThemeMode.DARK) {
        OrderScreen(
            mainCategories = listOf(MainCategory(1, "Ev")),
            selectedMainCategoryId = null,
            onMainCategoryChange = {},
            onNavigateToSettings = {}
        )
    }
}
