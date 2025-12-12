package com.example.shoppingapp.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.ui.components.FeatureItem
import com.example.shoppingapp.ui.components.ThemeModeItem
import com.example.shoppingapp.ui.theme.ShoppingAppTheme
import com.example.shoppingapp.ui.theme.ThemeMode
import com.example.shoppingapp.ui.strings.AppLanguage
import com.example.shoppingapp.ui.strings.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    appLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
            onBack = {}
        )
    }
}
