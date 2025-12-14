package com.example.shoppingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.SubCategoryIconIds
import com.example.shoppingapp.model.subCategoryIconFor
import com.example.shoppingapp.model.UserSubCategory
import com.example.shoppingapp.ui.components.FeatureItem
import com.example.shoppingapp.ui.components.ThemeModeItem
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.SummaryCardDensity
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.localization.AppLanguage
import com.example.shoppingapp.localization.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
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
    onTextScaleFactorChange: (Float) -> Unit,
    userSubCategories: List<UserSubCategory>,
    disabledBuiltInSubCategoryIds: Set<String>,
    builtInSubCategoryColors: Map<String, Int>,
    recentColors: List<Int>,
    onAddSubCategory: (String, String, Int) -> Unit,
    onUpdateSubCategoryName: (String, String) -> Unit,
    onUpdateSubCategoryIcon: (String, String) -> Unit,
    onUpdateSubCategoryColor: (String, Int) -> Unit,
    onDeleteSubCategory: (String) -> Unit,
    onDisableBuiltInSubCategory: (String) -> Unit,
    onRestoreBuiltInSubCategory: (String) -> Unit,
    onUpdateBuiltInSubCategoryColor: (String, Int) -> Unit,
    onRecentColorsChange: (List<Int>) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    var showAddSubCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var subCategoryInput by rememberSaveable { mutableStateOf("") }
    var addIconId by rememberSaveable { mutableStateOf(SubCategoryIconIds.TAG) }
    var addColorArgb by rememberSaveable { mutableStateOf(0xFF4CAF50.toInt()) }

    var editingSubCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editSubCategoryName by rememberSaveable { mutableStateOf("") }
    var editIconId by rememberSaveable { mutableStateOf(SubCategoryIconIds.TAG) }
    var editColorArgb by rememberSaveable { mutableStateOf(0xFF4CAF50.toInt()) }

    var showAddIconPicker by rememberSaveable { mutableStateOf(false) }
    var showEditIconPicker by rememberSaveable { mutableStateOf(false) }
    var editingBuiltInId by rememberSaveable { mutableStateOf<String?>(null) }
    var editBuiltInColorArgb by rememberSaveable { mutableStateOf(0xFF4CAF50.toInt()) }

    var showAddColorPicker by rememberSaveable { mutableStateOf(false) }
    var showEditColorPicker by rememberSaveable { mutableStateOf(false) }
    var showBuiltInColorPicker by rememberSaveable { mutableStateOf(false) }

    val colorPalette: List<Int> = remember {
        listOf(
            0xFFE53935.toInt(), // Red
            0xFF1E88E5.toInt(), // Blue
            0xFF43A047.toInt(), // Green
            0xFFFFB300.toInt(), // Amber
            0xFFF4511E.toInt(), // Deep Orange
            0xFF546E7A.toInt()  // Blue Grey
        )
    }

    val addRecentColor: (Int) -> Unit = remember(recentColors, onRecentColorsChange) {
        { color ->
            val updated = listOf(color) + recentColors.filter { it != color }
            onRecentColorsChange(updated.take(6))
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.settingsTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.settingsBackContentDescription
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .navigationBarsPadding(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingsSectionHeader(
                    icon = Icons.Default.Palette,
                    title = strings.appearanceTitle
                )
            }

            item {
                SettingsCard {
                    Column {
                        ThemeModeItem(
                            title = strings.themeSystemTitle,
                            subtitle = strings.themeSystemSubtitle,
                            icon = Icons.Default.SettingsBrightness,
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onThemeChange(ThemeMode.SYSTEM) }
                        )

                        SettingsItemDivider()

                        ThemeModeItem(
                            title = strings.themeLightTitle,
                            subtitle = strings.themeLightSubtitle,
                            icon = Icons.Default.LightMode,
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onThemeChange(ThemeMode.LIGHT) }
                        )

                        SettingsItemDivider()

                        ThemeModeItem(
                            title = strings.themeDarkTitle,
                            subtitle = strings.themeDarkSubtitle,
                            icon = Icons.Default.DarkMode,
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onThemeChange(ThemeMode.DARK) }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.Default.Edit,
                    title = strings.subCategoryManageTitle
                )
            }

            item {
                SettingsCard {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.subCategoryManageDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val builtInOptions = strings.builtInSubCategoryOptions

                        Text(
                            text = strings.categoryTitle, // "Kategoriler" / "Categories" as a small header label
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        builtInOptions.forEach { opt ->
                            val isDisabled = opt.id in disabledBuiltInSubCategoryIds
                            val currentColor = builtInSubCategoryColors[opt.id]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Icon(
                                            imageVector = subCategoryIconFor(opt.iconId),
                                            contentDescription = null,
                                            tint = currentColor?.let { Color(it) }
                                                ?: MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = currentColor?.let { Color(it) }
                                        ?: MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                ) { }

                                Text(
                                    text = opt.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isDisabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )

                                IconButton(onClick = {
                                    editingBuiltInId = opt.id
                                    editBuiltInColorArgb = currentColor ?: 0xFF4CAF50.toInt()
                                }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = strings.actionEdit
                                    )
                                }

                                if (opt.id != BuiltInSubCategoryIds.OTHER) {
                                    if (isDisabled) {
                                        IconButton(onClick = { onRestoreBuiltInSubCategory(opt.id) }) {
                                            Icon(Icons.Default.Restore, contentDescription = strings.actionSave)
                                        }
                                    } else {
                                        IconButton(onClick = { onDisableBuiltInSubCategory(opt.id) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = strings.subCategoryDelete,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.subCategoryLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            IconButton(onClick = {
                                subCategoryInput = ""
                                addIconId = SubCategoryIconIds.TAG
                                addColorArgb = 0xFF4CAF50.toInt()
                                showAddSubCategoryDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = strings.actionAdd)
                            }
                        }

                        if (userSubCategories.isEmpty()) {
                            Text(
                                text = strings.subCategoryEmptyHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            userSubCategories.forEach { sub ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        ) {
                                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                                Icon(
                                                    imageVector = subCategoryIconFor(sub.iconId),
                                                    contentDescription = null,
                                                    tint = Color(sub.colorArgb)
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(sub.colorArgb),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                        ) { }

                                        Text(
                                            text = sub.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(onClick = {
                                            editSubCategoryName = sub.name
                                            editIconId = sub.iconId
                                            editColorArgb = sub.colorArgb
                                            editingSubCategoryId = sub.id
                                        }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = strings.actionEdit
                                            )
                                        }
                                        IconButton(onClick = { onDeleteSubCategory(sub.id) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = strings.subCategoryDelete,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }

                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = strings.summaryCardDensityTitle
                )
            }

            item {
                SettingsCard {
                    Column {
                        ThemeModeItem(
                            title = strings.summaryCardDensityComfortableTitle,
                            subtitle = strings.summaryCardDensityComfortableSubtitle,
                            icon = Icons.AutoMirrored.Filled.List,
                            selected = summaryCardDensity == SummaryCardDensity.COMFORTABLE,
                            onClick = { onSummaryCardDensityChange(SummaryCardDensity.COMFORTABLE) }
                        )
                        SettingsItemDivider()
                        ThemeModeItem(
                            title = strings.summaryCardDensityCompactTitle,
                            subtitle = strings.summaryCardDensityCompactSubtitle,
                            icon = Icons.AutoMirrored.Filled.List,
                            selected = summaryCardDensity == SummaryCardDensity.COMPACT,
                            onClick = { onSummaryCardDensityChange(SummaryCardDensity.COMPACT) }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.Default.Settings,
                    title = strings.scaleTitle
                )
            }

            item {
                SettingsCard {
                    val uiRange = 0.85f..1.25f
                    val textRange = 0.85f..1.35f
                    // NOTE: Updating app-wide density on every slider tick can make the slider feel
                    // "sticky" because it forces expensive layout recalculations (and may also
                    // trigger DataStore writes upstream). To keep the interaction smooth, we keep
                    // local "draft" values while dragging and only commit on release.
                    val persistedUiValue = uiScaleFactor.coerceIn(uiRange.start, uiRange.endInclusive)
                    val persistedTextValue = textScaleFactor.coerceIn(textRange.start, textRange.endInclusive)

                    var uiDraft by rememberSaveable { mutableStateOf(persistedUiValue) }
                    var textDraft by rememberSaveable { mutableStateOf(persistedTextValue) }
                    var isUiDragging by remember { mutableStateOf(false) }
                    var isTextDragging by remember { mutableStateOf(false) }

                    LaunchedEffect(persistedUiValue, scaleFollowSystem) {
                        if (!isUiDragging) uiDraft = persistedUiValue
                    }
                    LaunchedEffect(persistedTextValue, scaleFollowSystem) {
                        if (!isTextDragging) textDraft = persistedTextValue
                    }

                    val uiValue = uiDraft.coerceIn(uiRange.start, uiRange.endInclusive)
                    val textValue = textDraft.coerceIn(textRange.start, textRange.endInclusive)
                    val uiPercent = (uiValue * 100).toInt()
                    val textPercent = (textValue * 100).toInt()

                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.scaleFollowSystemTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.scaleFollowSystemSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = scaleFollowSystem,
                                onCheckedChange = onScaleFollowSystemChange
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = strings.scaleUiLabel(uiPercent),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = uiValue,
                            onValueChange = {
                                isUiDragging = true
                                uiDraft = it
                            },
                            onValueChangeFinished = {
                                isUiDragging = false
                                onUiScaleFactorChange(uiValue)
                            },
                            valueRange = uiRange,
                            enabled = !scaleFollowSystem,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        Text(
                            text = strings.scaleTextLabel(textPercent),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = textValue,
                            onValueChange = {
                                isTextDragging = true
                                textDraft = it
                            },
                            onValueChangeFinished = {
                                isTextDragging = false
                                onTextScaleFactorChange(textValue)
                            },
                            valueRange = textRange,
                            enabled = !scaleFollowSystem,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        if (scaleFollowSystem) {
                            Text(
                                text = strings.scaleSlidersDisabledHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.Default.Translate,
                    title = strings.languageTitle
                )
            }

            item {
                SettingsCard {
                    Column {
                        ThemeModeItem(
                            title = strings.languageTurkish,
                            subtitle = strings.languageTurkishSubtitle,
                            icon = Icons.Default.Language,
                            selected = appLanguage == AppLanguage.TURKISH,
                            onClick = { onLanguageChange(AppLanguage.TURKISH) }
                        )
                        SettingsItemDivider()
                        ThemeModeItem(
                            title = strings.languageEnglish,
                            subtitle = strings.languageEnglishSubtitle,
                            icon = Icons.Default.Language,
                            selected = appLanguage == AppLanguage.ENGLISH,
                            onClick = { onLanguageChange(AppLanguage.ENGLISH) }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.Default.Info,
                    title = strings.aboutTitle
                )
            }

            item {
                SettingsAboutCard(
                    appName = strings.appName,
                    versionLabel = strings.aboutVersionLabel,
                    description = strings.aboutDescription
                )
            }

            item {
                Spacer(Modifier.height(4.dp))
                SettingsSectionHeader(
                    icon = Icons.Default.AutoAwesome,
                    title = strings.featuresTitle
                )
            }

            item {
                SettingsCard {
                    Column {
                        FeatureItem(
                            icon = Icons.Default.Search,
                            title = strings.featureSearchTitle,
                            description = strings.featureSearchDescription
                        )
                        SettingsItemDivider()
                        FeatureItem(
                            icon = Icons.AutoMirrored.Filled.List,
                            title = strings.featureCategoriesTitle,
                            description = strings.featureCategoriesDescription
                        )
                        SettingsItemDivider()
                        FeatureItem(
                            icon = Icons.Default.Warning,
                            title = strings.featurePriorityTitle,
                            description = strings.featurePriorityDescription
                        )
                        SettingsItemDivider()
                        FeatureItem(
                            icon = Icons.Default.Edit,
                            title = strings.featureNotesTitle,
                            description = strings.featureNotesDescription
                        )
                        SettingsItemDivider()
                        FeatureItem(
                            icon = Icons.Default.Lock,
                            title = strings.featureThemeSupportTitle,
                            description = strings.featureThemeSupportDescription
                        )
                    }
                }
            }
        }
    }

    if (showAddSubCategoryDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddSubCategoryDialog = false },
            title = { Text(strings.subCategoryDialogNewTitle, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = subCategoryInput,
                        onValueChange = { subCategoryInput = it },
                        label = { Text(strings.subCategoryNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showAddIconPicker = true }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = subCategoryIconFor(addIconId),
                                    contentDescription = null,
                                    tint = Color(addColorArgb)
                                )
                            }
                        }

                        Text(
                            text = strings.optionalDetailsLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = strings.subCategoryColorLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(addColorArgb),
                            modifier = Modifier.size(22.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showAddColorPicker = true }
                        ) { }
                    }
                    if (recentColors.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentColors) { argb ->
                                val isSelected = addColorArgb == argb
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(argb),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = RoundedCornerShape(999.dp)
                                        )
                                        .clickable { addColorArgb = argb }
                                ) { }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(colorPalette) { argb ->
                            val isSelected = addColorArgb == argb
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(argb),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = RoundedCornerShape(999.dp)
                                    )
                                    .clickable { addColorArgb = argb }
                            ) { }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showAddColorPicker = true }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val trimmed = subCategoryInput.trim()
                    if (trimmed.isNotEmpty()) {
                        onAddSubCategory(trimmed, addIconId, addColorArgb)
                    }
                    showAddSubCategoryDialog = false
                }) {
                    Text(strings.actionSave)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showAddSubCategoryDialog = false }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Edit existing custom subcategory (name, icon, color)
    editingSubCategoryId?.let { editingId ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editingSubCategoryId = null },
            title = { Text(strings.subCategoryDialogEditTitle, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = editSubCategoryName,
                        onValueChange = { editSubCategoryName = it },
                        label = { Text(strings.subCategoryNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showEditIconPicker = true }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = subCategoryIconFor(editIconId),
                                    contentDescription = null,
                                    tint = Color(editColorArgb)
                                )
                            }
                        }

                        Text(
                            text = strings.optionalDetailsLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = strings.subCategoryColorLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(editColorArgb),
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { /* palette is inline below */ }
                        ) { }
                    }

                    if (recentColors.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentColors) { argb ->
                                val isSelected = editColorArgb == argb
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(argb),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = RoundedCornerShape(999.dp)
                                        )
                                        .clickable { editColorArgb = argb }
                                ) { }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(colorPalette) { argb ->
                            val isSelected = editColorArgb == argb
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(argb),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = RoundedCornerShape(999.dp)
                                    )
                                    .clickable { editColorArgb = argb }
                            ) { }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showEditColorPicker = true }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val trimmed = editSubCategoryName.trim()
                    if (trimmed.isNotEmpty()) {
                        onUpdateSubCategoryName(editingId, trimmed)
                        onUpdateSubCategoryIcon(editingId, editIconId)
                        onUpdateSubCategoryColor(editingId, editColorArgb)
                    }
                    editingSubCategoryId = null
                }) {
                    Text(strings.actionSave)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { editingSubCategoryId = null }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Edit built-in subcategory color
    editingBuiltInId?.let { editingId ->
        val builtIn = remember(strings) { strings.builtInSubCategoryOptions.firstOrNull { it.id == editingId } }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { editingBuiltInId = null },
            title = {
                Text(
                    text = builtIn?.name ?: strings.subCategoryDialogEditTitle,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.subCategoryColorLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(editBuiltInColorArgb),
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(999.dp))
                    ) { }

                    if (recentColors.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentColors) { argb ->
                                val isSelected = editBuiltInColorArgb == argb
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(argb),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = RoundedCornerShape(999.dp)
                                        )
                                        .clickable { editBuiltInColorArgb = argb }
                                ) { }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(colorPalette) { argb ->
                            val isSelected = editBuiltInColorArgb == argb
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(argb),
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = RoundedCornerShape(999.dp)
                                    )
                                    .clickable { editBuiltInColorArgb = argb }
                            ) { }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { showBuiltInColorPicker = true }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    onUpdateBuiltInSubCategoryColor(editingId, editBuiltInColorArgb)
                    editingBuiltInId = null
                }) {
                    Text(strings.actionSave)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { editingBuiltInId = null }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Icon picker for edit dialog
    if (showEditIconPicker) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showEditIconPicker = false },
            title = { Text(strings.subCategoryLabel, fontWeight = FontWeight.SemiBold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .height(260.dp)
                        .fillMaxWidth()
                ) {
                    items(SubCategoryIconIds.all) { iconId ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    editIconId = iconId
                                    showEditIconPicker = false
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = subCategoryIconFor(iconId),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showEditIconPicker = false }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }


    // Icon picker for "add" dialog
    if (showAddIconPicker) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddIconPicker = false },
            title = { Text(strings.subCategoryLabel, fontWeight = FontWeight.SemiBold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(260.dp).fillMaxWidth()
                ) {
                    items(SubCategoryIconIds.all) { iconId ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    addIconId = iconId
                                    showAddIconPicker = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = subCategoryIconFor(iconId),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showAddIconPicker = false }) {
                    Text(strings.actionCancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Color picker dialogs (custom color)
    if (showAddColorPicker) {
        AdvancedColorPickerDialog(
            title = strings.subCategoryPickColorTitle,
            initialColor = addColorArgb,
            onColorSelected = { selected ->
                addColorArgb = selected
                addRecentColor(selected)
                showAddColorPicker = false
            },
            onDismiss = { showAddColorPicker = false }
        )
    }

    if (showEditColorPicker) {
        AdvancedColorPickerDialog(
            title = strings.subCategoryPickColorTitle,
            initialColor = editColorArgb,
            onColorSelected = { selected ->
                editColorArgb = selected
                addRecentColor(selected)
                showEditColorPicker = false
            },
            onDismiss = { showEditColorPicker = false }
        )
    }

    if (showBuiltInColorPicker) {
        AdvancedColorPickerDialog(
            title = strings.subCategoryPickColorTitle,
            initialColor = editBuiltInColorArgb,
            onColorSelected = { selected ->
                editBuiltInColorArgb = selected
                addRecentColor(selected)
                showBuiltInColorPicker = false
            },
            onDismiss = { showBuiltInColorPicker = false }
        )
    }

}

@Composable
private fun AdvancedColorPickerDialog(
    title: String,
    initialColor: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    // State as HSV + value (brightness) to support full color range.
    var hue by rememberSaveable { mutableStateOf(0f) }          // 0..360
    var saturation by rememberSaveable { mutableStateOf(0f) }  // 0..1
    var value by rememberSaveable { mutableStateOf(1f) }       // 0..1

    // Convert initial RGB -> HSV
    // (Using Android conversion for correctness)
    val initialHsv = remember(initialColor) {
        val hsv = FloatArray(3)
        android.graphics.Color.RGBToHSV(
            (initialColor shr 16) and 0xFF,
            (initialColor shr 8) and 0xFF,
            (initialColor) and 0xFF,
            hsv
        )
        hsv
    }
    // Apply initial values only the first time this dialog is shown.
    var initialized by rememberSaveable { mutableStateOf(false) }
    if (!initialized) {
        hue = initialHsv[0]
        saturation = initialHsv[1]
        value = initialHsv[2]
        initialized = true
    }

    val argb by remember {
        derivedStateOf {
            val c = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
            // Force alpha to FF
            (0xFF shl 24) or (c and 0x00FFFFFF)
        }
    }

    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = (argb) and 0xFF

    val hexString = remember(r, g, b) {
        ("#" + r.toString(16).padStart(2, '0') + g.toString(16).padStart(2, '0') + b.toString(16).padStart(2, '0')).uppercase()
    }

    // Controlled inputs
    var rText by rememberSaveable { mutableStateOf(r.toString()) }
    var gText by rememberSaveable { mutableStateOf(g.toString()) }
    var bText by rememberSaveable { mutableStateOf(b.toString()) }
    var hexText by rememberSaveable { mutableStateOf(hexString) }

    LaunchedEffect(argb) {
        rText = r.toString()
        gText = g.toString()
        bText = b.toString()
        hexText = hexString
    }

    val previewColor = Color(argb)

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = previewColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) { }

                // Color wheel: hue from angle, saturation from radius. Value controlled below.
                ColorWheel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    hue = hue,
                    saturation = saturation,
                    outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    onHueSaturationChange = { newHue, newSat ->
                        hue = newHue
                        saturation = newSat
                    }
                )

                Text(
                    text = "Parlaklık",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val maxColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, 1f)))
                Slider(
                    value = value,
                    onValueChange = { value = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = maxColor,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(3)
                            rText = digits
                            val rr = digits.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
                            val hsv = FloatArray(3)
                            android.graphics.Color.RGBToHSV(rr, g, b, hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                        },
                        label = { Text("R") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = gText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(3)
                            gText = digits
                            val gg = digits.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
                            val hsv = FloatArray(3)
                            android.graphics.Color.RGBToHSV(r, gg, b, hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                        },
                        label = { Text("G") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = bText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(3)
                            bText = digits
                            val bb = digits.toIntOrNull()?.coerceIn(0, 255) ?: return@OutlinedTextField
                            val hsv = FloatArray(3)
                            android.graphics.Color.RGBToHSV(r, g, bb, hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                        },
                        label = { Text("B") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                OutlinedTextField(
                    value = hexText,
                    onValueChange = { input ->
                        val cleaned = input.trim().removePrefix("#")
                            .filter { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
                            .take(6)
                        hexText = "#" + cleaned.uppercase()
                        if (cleaned.length == 6) {
                            runCatching {
                                val rr = cleaned.substring(0, 2).toInt(16)
                                val gg = cleaned.substring(2, 4).toInt(16)
                                val bb = cleaned.substring(4, 6).toInt(16)
                                val hsv = FloatArray(3)
                                android.graphics.Color.RGBToHSV(rr, gg, bb, hsv)
                                hue = hsv[0]
                                saturation = hsv[1]
                                value = hsv[2]
                            }
                        }
                    },
                    label = { Text("Hex") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
                onColorSelected(argb)
            }) {
                Text("Tamam")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ColorWheel(
    hue: Float,
    saturation: Float,
    outlineColor: Color,
    onHueSaturationChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // Draw a HSV wheel with V=1.0. We keep value (brightness) separate in the dialog.
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(220.dp)
                .pointerInput(Unit) {
                    fun handle(pos: Offset, size: IntSize) {
                        val cx = size.width.toFloat() / 2f
                        val cy = size.height.toFloat() / 2f
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dist = sqrt(dx * dx + dy * dy)
                        val radius = min(cx, cy)
                        val sat = (dist / radius).coerceIn(0f, 1f)
                        val angle = atan2(dy, dx)
                        val deg = ((angle * 180f / Math.PI.toFloat()) + 360f) % 360f
                        onHueSaturationChange(deg, sat)
                    }

                    detectTapGestures { offset ->
                        handle(offset, size)
                    }
                }
                .pointerInput(Unit) {
                    fun handle(pos: Offset, size: IntSize) {
                        val cx = size.width.toFloat() / 2f
                        val cy = size.height.toFloat() / 2f
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dist = sqrt(dx * dx + dy * dy)
                        val radius = min(cx, cy)
                        val sat = (dist / radius).coerceIn(0f, 1f)
                        val angle = atan2(dy, dx)
                        val deg = ((angle * 180f / Math.PI.toFloat()) + 360f) % 360f
                        onHueSaturationChange(deg, sat)
                    }

                    detectDragGestures { change, _ ->
                        handle(change.position, size)
                    }
                }
        ) {
            val radius = min(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Hue sweep.
            val hueColors = listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red
            )
            drawCircle(
                brush = Brush.sweepGradient(hueColors, center = center),
                radius = radius
            )

            // Saturation falloff (white in center).
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                blendMode = BlendMode.SrcOver
            )

            // Border
            drawCircle(
                color = outlineColor,
                radius = radius,
                style = Stroke(width = 2.dp.toPx())
            )

            // Selection indicator
            val rad = (hue / 180f) * Math.PI.toFloat()
            val selRadius = saturation * radius
            val x = center.x + cos(rad) * selRadius
            val y = center.y + sin(rad) * selRadius
            drawCircle(
                color = Color.White,
                radius = 10.dp.toPx(),
                center = Offset(x, y),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 10.dp.toPx(),
                center = Offset(x, y),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
private fun SettingsAboutCard(
    appName: String,
    versionLabel: String,
    description: String
) {
    SettingsCard {
        Column(modifier = Modifier.padding(4.dp)) {
            // Keep the same content as header, but presented as an "About" block for consistency.
            // This allows users to quickly find app info under the About section.
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurfaceIconBadge(icon = Icons.Default.ShoppingCart)

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = versionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SettingsCard(
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsItemDivider() {
    // Align divider with text (after the leading icon badge).
    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 72.dp)
    )
}

@Composable
private fun SurfaceIconBadge(
    icon: ImageVector
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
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
            imageVector = icon,
            contentDescription = null,
            tint = Color.White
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
            appLanguage = AppLanguage.TURKISH,
            onLanguageChange = {},
            summaryCardDensity = SummaryCardDensity.COMFORTABLE,
            onSummaryCardDensityChange = {},
            scaleFollowSystem = true,
            onScaleFollowSystemChange = {},
            uiScaleFactor = 1f,
            onUiScaleFactorChange = {},
            textScaleFactor = 1f,
            onTextScaleFactorChange = {},
            userSubCategories = emptyList(),
            disabledBuiltInSubCategoryIds = emptySet(),
            builtInSubCategoryColors = emptyMap(),
            recentColors = emptyList(),
            onAddSubCategory = { _, _, _ -> },
            onUpdateSubCategoryName = { _, _ -> },
            onUpdateSubCategoryIcon = { _, _ -> },
            onUpdateSubCategoryColor = { _, _ -> },
            onDeleteSubCategory = {},
            onDisableBuiltInSubCategory = {},
            onRestoreBuiltInSubCategory = {},
            onUpdateBuiltInSubCategoryColor = { _, _ -> },
            onRecentColorsChange = {},
            onBack = {}
        )
    }
}
