package com.example.shoppingapp

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import com.example.shoppingapp.data.AppStateRepository
import com.example.shoppingapp.data.SettingsRepository
import com.example.shoppingapp.data.appStateDataStore
import com.example.shoppingapp.data.settingsDataStore
import com.example.shoppingapp.ui.screens.CategoryMenuScreen
import com.example.shoppingapp.ui.screens.OrderScreen
import com.example.shoppingapp.ui.screens.SettingsScreen
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.OrderListViewMode
import com.example.shoppingapp.ui.theme.SummaryCardDensity
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.localization.AppLanguage
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.localization.stringsFor
import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryIconIds
import com.example.shoppingapp.model.UserSubCategory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

private val defaultMainCategories = listOf(
    MainCategory(1, "Ev"),
    MainCategory(2, "İş"),
    MainCategory(3, "Okul")
)

private val defaultOrders = listOf(
    Order(1, "Kahve çekirdeği 1kg", false, Priority.HIGH, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK, note = "Taze kavrulmuş tercih edilsin"),
    Order(2, "Yulaf sütü (3'lü paket)", true, Priority.MEDIUM, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.DRINK),
    Order(3, "Granola 500g - Fıstık", false, Priority.LOW, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.FOOD, note = "Şekersiz olsun"),
    Order(4, "Deterjan 3L", false, Priority.MEDIUM, mainCategoryId = 1, subCategoryId = BuiltInSubCategoryIds.TOOL),
    Order(5, "Şampuan", true, Priority.LOW, mainCategoryId = 2, subCategoryId = BuiltInSubCategoryIds.PERSONAL)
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
            var summaryCardDensity by rememberSaveable { mutableStateOf(SummaryCardDensity.COMFORTABLE) }
            var scaleFollowSystem by rememberSaveable { mutableStateOf(true) }
            var uiScaleFactor by rememberSaveable { mutableStateOf(1f) }
            var textScaleFactor by rememberSaveable { mutableStateOf(1f) }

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

            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.summaryCardDensityFlow.collectLatest { saved ->
                    summaryCardDensity = saved
                }
            }

            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.scaleFollowSystemFlow.collectLatest { saved ->
                    scaleFollowSystem = saved
                }
            }

            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.uiScaleFactorFlow.collectLatest { saved ->
                    uiScaleFactor = saved
                }
            }

            androidx.compose.runtime.LaunchedEffect(Unit) {
                settingsRepo.textScaleFactorFlow.collectLatest { saved ->
                    textScaleFactor = saved
                }
            }

            val baseDensity = LocalDensity.current
            val overriddenDensity = remember(baseDensity, scaleFollowSystem, uiScaleFactor, textScaleFactor) {
                if (scaleFollowSystem) {
                    baseDensity
                } else {
                    // Clamp to keep things within a reasonable range.
                    val ui = uiScaleFactor.coerceIn(0.85f, 1.25f)
                    val text = textScaleFactor.coerceIn(0.85f, 1.35f)
                    Density(
                        density = baseDensity.density * ui,
                        fontScale = baseDensity.fontScale * text
                    )
                }
            }

            ShoppingAppTheme(themeMode = themeMode) {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(appLanguage),
                    LocalDensity provides overriddenDensity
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
                        },
                        summaryCardDensity = summaryCardDensity,
                        onSummaryCardDensityChange = {
                            summaryCardDensity = it
                            scope.launch { settingsRepo.saveSummaryCardDensity(it) }
                        },
                        scaleFollowSystem = scaleFollowSystem,
                        onScaleFollowSystemChange = {
                            scaleFollowSystem = it
                            scope.launch { settingsRepo.saveScaleFollowSystem(it) }
                        },
                        uiScaleFactor = uiScaleFactor,
                        onUiScaleFactorChange = {
                            uiScaleFactor = it
                            scope.launch { settingsRepo.saveUiScaleFactor(it) }
                        },
                        textScaleFactor = textScaleFactor,
                        onTextScaleFactorChange = {
                            textScaleFactor = it
                            scope.launch { settingsRepo.saveTextScaleFactor(it) }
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
    onLanguageChange: (AppLanguage) -> Unit,
    summaryCardDensity: SummaryCardDensity,
    onSummaryCardDensityChange: (SummaryCardDensity) -> Unit,
    scaleFollowSystem: Boolean,
    onScaleFollowSystemChange: (Boolean) -> Unit,
    uiScaleFactor: Float,
    onUiScaleFactorChange: (Float) -> Unit,
    textScaleFactor: Float,
    onTextScaleFactorChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val appStateRepository = remember { AppStateRepository(context.appStateDataStore) }
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val density = LocalDensity.current

    var lastBackPressedAtMs by rememberSaveable { mutableStateOf(0L) }
    var exitToast by remember { mutableStateOf<Toast?>(null) }

    val mainCategories = remember { mutableStateListOf<MainCategory>() }
    val orders = remember { mutableStateListOf<Order>() }
    val userSubCategories = remember { mutableStateListOf<UserSubCategory>() }
    val disabledBuiltInSubCategoryIds = remember { mutableStateOf(emptySet<String>()) }
    val builtInSubCategoryColors = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val recentColors = remember { mutableStateOf<List<Int>>(emptyList()) }
    var nextMainCategoryId by rememberSaveable { mutableIntStateOf(1) }
    var nextOrderId by rememberSaveable { mutableIntStateOf(1) }
    var selectedMainCategoryId by rememberSaveable { mutableStateOf<Int?>(null) }
    var orderListViewMode by rememberSaveable { mutableStateOf(OrderListViewMode.CARD) }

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
        appStateRepository.userSubCategoriesFlow.collectLatest { saved ->
            userSubCategories.clear()
            userSubCategories.addAll(saved)
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.disabledBuiltInSubCategoryIdsFlow.collectLatest { saved ->
            // Keep as a State<Set<String>> so recomposition works.
            disabledBuiltInSubCategoryIds.value = saved
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.builtInSubCategoryColorsFlow.collectLatest { saved ->
            builtInSubCategoryColors.value = saved
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        appStateRepository.recentColorsFlow.collectLatest { saved ->
            recentColors.value = saved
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

    val persistUserSubCategories: () -> Unit = {
        scope.launch { appStateRepository.saveUserSubCategories(userSubCategories) }
    }

    val persistDisabledBuiltIns: () -> Unit = {
        scope.launch { appStateRepository.saveDisabledBuiltInSubCategoryIds(disabledBuiltInSubCategoryIds.value) }
    }

    val persistBuiltInColors: () -> Unit = {
        scope.launch { appStateRepository.saveBuiltInSubCategoryColors(builtInSubCategoryColors.value) }
    }

    val persistRecentColors: () -> Unit = {
        scope.launch { appStateRepository.saveRecentColors(recentColors.value) }
    }

    val persistSelectedCategory: (Int?) -> Unit = { id ->
        selectedMainCategoryId = id
        scope.launch { appStateRepository.saveSelectedMainCategory(id) }
    }

    val pagerAnimationSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessVeryLow
    )

    BackHandler {
        val currentPage = pagerState.currentPage
        if (currentPage != 1) {
            scope.launch { pagerState.animateScrollToPage(1, animationSpec = pagerAnimationSpec) }
            return@BackHandler
        }

        val now = System.currentTimeMillis()
        if (now - lastBackPressedAtMs <= 2000L) {
            (context as? Activity)?.finish()
        } else {
            lastBackPressedAtMs = now

            // Toast is naturally wrap-content ("as wide as the text") and matches the desired style.
            exitToast?.cancel()
            val yOffsetPx = with(density) { 72.dp.roundToPx() }
            exitToast = Toast.makeText(context, strings.backAgainToExit, Toast.LENGTH_SHORT).apply {
                setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, yOffsetPx)
                show()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Let each screen handle its own safe area (status bar / cutout) so we don't double-pad.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            HorizontalPager(
                state = pagerState,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    pagerSnapDistance = PagerSnapDistance.atMost(1),
                    // Higher threshold => user must drag further to switch pages.
                    snapPositionalThreshold = 0.55f,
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
                    onAddCategory = { name, detail ->
                        if (name.isNotBlank()) {
                            mainCategories.add(
                                MainCategory(
                                    id = nextMainCategoryId++,
                                    name = name.trim(),
                                    detail = detail.trim()
                                )
                            )
                            persistCategories()
                        }
                    },
                    onRenameCategory = { id, name, detail ->
                        val index = mainCategories.indexOfFirst { it.id == id }
                        if (index != -1 && name.isNotBlank()) {
                            mainCategories[index] = mainCategories[index].copy(
                                name = name.trim(),
                                detail = detail.trim()
                            )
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
                    userSubCategories = userSubCategories,
                    disabledBuiltInSubCategoryIds = disabledBuiltInSubCategoryIds.value,
                    builtInSubCategoryColors = builtInSubCategoryColors.value,
                    summaryCardDensity = summaryCardDensity,
                    viewMode = orderListViewMode,
                    onViewModeChange = { orderListViewMode = it },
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
                    summaryCardDensity = summaryCardDensity,
                    onSummaryCardDensityChange = onSummaryCardDensityChange,
                    scaleFollowSystem = scaleFollowSystem,
                    onScaleFollowSystemChange = onScaleFollowSystemChange,
                    uiScaleFactor = uiScaleFactor,
                    onUiScaleFactorChange = onUiScaleFactorChange,
                    textScaleFactor = textScaleFactor,
                    onTextScaleFactorChange = onTextScaleFactorChange,
                    userSubCategories = userSubCategories,
                    disabledBuiltInSubCategoryIds = disabledBuiltInSubCategoryIds.value,
                    builtInSubCategoryColors = builtInSubCategoryColors.value,
                    recentColors = recentColors.value,
                    onAddSubCategory = { name, iconId, colorArgb ->
                        val trimmed = name.trim()
                        val resolvedIconId = iconId.ifBlank { SubCategoryIconIds.TAG }
                        if (trimmed.isNotEmpty()) {
                            userSubCategories.add(
                                UserSubCategory(
                                    id = "custom_" + UUID.randomUUID().toString(),
                                    name = trimmed,
                                    iconId = resolvedIconId,
                                    colorArgb = colorArgb
                                )
                            )
                            persistUserSubCategories()
                        }
                    },
                    onUpdateSubCategoryName = { id, newName ->
                        val index = userSubCategories.indexOfFirst { it.id == id }
                        if (index != -1) {
                            val trimmed = newName.trim()
                            if (trimmed.isNotEmpty()) {
                                userSubCategories[index] = userSubCategories[index].copy(name = trimmed)
                                persistUserSubCategories()
                            }
                        }
                    },
                    onUpdateSubCategoryIcon = { id, iconId ->
                        val index = userSubCategories.indexOfFirst { it.id == id }
                        if (index != -1) {
                            userSubCategories[index] = userSubCategories[index].copy(
                                iconId = iconId.ifBlank { SubCategoryIconIds.TAG }
                            )
                            persistUserSubCategories()
                        }
                    },
                    onUpdateSubCategoryColor = { id, colorArgb ->
                        val index = userSubCategories.indexOfFirst { it.id == id }
                        if (index != -1) {
                            userSubCategories[index] = userSubCategories[index].copy(colorArgb = colorArgb)
                            persistUserSubCategories()
                        }
                    },
                    onDeleteSubCategory = { id ->
                        userSubCategories.removeAll { it.id == id }
                        // Normalize any orders referencing the deleted subcategory.
                        val changed = orders.indexOfFirst { it.subCategoryId == id } != -1
                        if (changed) {
                            for (i in orders.indices) {
                                if (orders[i].subCategoryId == id) {
                                    orders[i] = orders[i].copy(subCategoryId = BuiltInSubCategoryIds.OTHER)
                                }
                            }
                            persistOrders()
                        }
                        persistUserSubCategories()
                    },
                    onDisableBuiltInSubCategory = { id ->
                        if (id == BuiltInSubCategoryIds.OTHER) return@SettingsScreen
                        disabledBuiltInSubCategoryIds.value = disabledBuiltInSubCategoryIds.value + id
                        // Normalize any orders referencing the disabled built-in.
                        val changed = orders.indexOfFirst { it.subCategoryId == id } != -1
                        if (changed) {
                            for (i in orders.indices) {
                                if (orders[i].subCategoryId == id) {
                                    orders[i] = orders[i].copy(subCategoryId = BuiltInSubCategoryIds.OTHER)
                                }
                            }
                            persistOrders()
                        }
                        persistDisabledBuiltIns()
                    },
                    onRestoreBuiltInSubCategory = { id ->
                        disabledBuiltInSubCategoryIds.value = disabledBuiltInSubCategoryIds.value - id
                        persistDisabledBuiltIns()
                    },
                    onUpdateBuiltInSubCategoryColor = { id, colorArgb ->
                        builtInSubCategoryColors.value = builtInSubCategoryColors.value.toMutableMap().apply {
                            this[id] = colorArgb
                        }
                        persistBuiltInColors()
                    },
                    onRecentColorsChange = { colors ->
                        recentColors.value = colors
                        persistRecentColors()
                    },
                    onBack = {
                        scope.launch { pagerState.animateScrollToPage(1, animationSpec = pagerAnimationSpec) }
                    }
                )
            }
            }
        }
    }
}
