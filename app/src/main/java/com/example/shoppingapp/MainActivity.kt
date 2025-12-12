package com.example.shoppingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.shoppingapp.data.AppStateRepository
import com.example.shoppingapp.data.SettingsRepository
import com.example.shoppingapp.data.appStateDataStore
import com.example.shoppingapp.data.settingsDataStore
import com.example.shoppingapp.ui.screens.CategoryMenuScreen
import com.example.shoppingapp.ui.screens.OrderScreen
import com.example.shoppingapp.ui.screens.SettingsScreen
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.ui.strings.AppLanguage
import com.example.shoppingapp.ui.strings.LocalAppStrings
import com.example.shoppingapp.ui.strings.stringsFor
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private val defaultMainCategories = listOf(
    MainCategory(1, "Ev"),
    MainCategory(2, "İş"),
    MainCategory(3, "Okul")
)

private val defaultOrders = listOf(
    Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategory = SubCategory.DRINK, note = "Taze kavrulmuş tercih edilsin"),
    Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.DRINK),
    Order(3, "Granola 500g - Fıstık", false, Priority.LOW, mainCategoryId = 1, subCategory = SubCategory.FOOD, note = "Şekersiz olsun"),
    Order(4, "Deterjan 3L", false, Priority.MEDIUM, mainCategoryId = 1, subCategory = SubCategory.TOOL),
    Order(5, "Şampuan", true, Priority.LOW, mainCategoryId = 2, subCategory = SubCategory.PERSONAL)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsRepo = remember { SettingsRepository(applicationContext.settingsDataStore) }
            val scope = rememberCoroutineScope()

            var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
            var appLanguage by rememberSaveable { mutableStateOf(AppLanguage.TURKISH) }

            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.themeFlow.collectLatest { saved ->
                    themeMode = saved
                }
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.languageFlow.collectLatest { saved ->
                    appLanguage = saved
                }
            }

            ShoppingAppTheme(themeMode = themeMode) {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(appLanguage)
                ) {
                    MainApp(
                        themeMode = themeMode,
                        onThemeChange = {
                            themeMode = it
                            scope.launch { settingsRepo.saveThemeMode(it) }
                        },
                        appLanguage = appLanguage,
                        onLanguageChange = {
                            appLanguage = it
                            scope.launch { settingsRepo.saveLanguage(it) }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainApp(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val appStateRepository = remember { AppStateRepository(context.appStateDataStore) }
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val mainCategories = remember { mutableStateListOf<MainCategory>() }
    val orders = remember { mutableStateListOf<Order>() }
    var nextMainCategoryId by rememberSaveable { mutableIntStateOf(1) }
    var nextOrderId by rememberSaveable { mutableIntStateOf(1) }
    var selectedMainCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.ensureDefaults(defaultMainCategories, defaultOrders)
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.categoriesFlow.collectLatest { saved ->
            mainCategories.clear()
            mainCategories.addAll(saved)
            nextMainCategoryId = (mainCategories.maxOfOrNull { it.id } ?: 0) + 1
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.ordersFlow.collectLatest { saved ->
            orders.clear()
            orders.addAll(saved)
            nextOrderId = (orders.maxOfOrNull { it.id } ?: 0) + 1
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.selectedMainCategoryFlow.collectLatest { saved ->
            selectedMainCategoryId = saved
        }
    }

    val persistCategories: () -> Unit = {
        scope.launch { appStateRepository.saveCategories(mainCategories) }
    }

    val persistOrders: () -> Unit = {
        scope.launch { appStateRepository.saveOrders(orders) }
    }

    val persistSelectedCategory: (Int?) -> Unit = { id ->
        selectedMainCategoryId = id
        scope.launch { appStateRepository.saveSelectedMainCategory(id) }
    }

    val pagerAnimationSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessVeryLow
    )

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
                snapAnimationSpec = pagerAnimationSpec
            ),
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> CategoryMenuScreen(
                    mainCategories = mainCategories,
                    selectedMainCategoryId = selectedMainCategoryId,
                    onCategorySelected = { categoryId ->
                        persistSelectedCategory(categoryId)
                        scope.launch { pagerState.animateScrollToPage(1, animationSpec = pagerAnimationSpec) }
                    },
                    onAddCategory = { name ->
                        if (name.isNotBlank()) {
                            mainCategories.add(MainCategory(nextMainCategoryId++, name.trim()))
                            persistCategories()
                        }
                    },
                    onRenameCategory = { id, name ->
                        val index = mainCategories.indexOfFirst { it.id == id }
                        if (index != -1 && name.isNotBlank()) {
                            mainCategories[index] = mainCategories[index].copy(name = name.trim())
                            persistCategories()
                        }
                    },
                    onDeleteCategory = { id ->
                        mainCategories.removeAll { it.id == id }
                        if (selectedMainCategoryId == id) {
                            persistSelectedCategory(null)
                        }
                        persistCategories()
                    }
                )
                1 -> OrderScreen(
                    mainCategories = mainCategories,
                    selectedMainCategoryId = selectedMainCategoryId,
                    orders = orders,
                    nextOrderId = nextOrderId,
                    onNextOrderIdChange = { nextOrderId = it },
                    onOrdersChange = { persistOrders() },
                    onMainCategoryChange = { persistSelectedCategory(it) },
                    onNavigateToCategories = {
                        scope.launch { pagerState.animateScrollToPage(0, animationSpec = pagerAnimationSpec) }
                    },
                    onNavigateToSettings = {
                        scope.launch { pagerState.animateScrollToPage(2, animationSpec = pagerAnimationSpec) }
                    }
                )
                2 -> SettingsScreen(
                    themeMode = themeMode,
                    onThemeChange = onThemeChange,
                    appLanguage = appLanguage,
                    onLanguageChange = onLanguageChange,
                    onBack = {
                        scope.launch { pagerState.animateScrollToPage(1, animationSpec = pagerAnimationSpec) }
                    }
                )
            }
        }
    }
}
