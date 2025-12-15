package com.example.shoppingapp.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.FilterOption
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryOption

/** Supported app languages (in-app selection). */
enum class AppLanguage { TURKISH, ENGLISH }

/**
 * Contract for all UI strings.
 *
 * Implementations can delegate to a base language (English) so missing overrides
 * automatically fall back to English.
 */
interface AppStrings {
    val aboutDescription: String
    val aboutTitle: String
    val aboutVersionLabel: String
    val actionAdd: String
    val actionCancel: String
    val actionDelete: String
    val actionEdit: String
    val actionMarkReceived: String
    val actionRebuy: String
    val actionSave: String
    val addOrderDialogTitle: String
    val appearanceTitle: String
    val appName: String
    val backAgainToExit: String
    val budgetInvalid: String
    val budgetLabel: String
    val budgetPlaceholder: String

    /** Cached built-in subcategory options for the current language (no per-call allocations). */
    val builtInSubCategoryOptions: List<SubCategoryOption>

    val categoryAdd: String
    val categoryAll: String
    val categoryDelete: String
    val categoryDetailLabel: String
    val categoryDetailPlaceholder: String
    val categoryDialogEditTitle: String
    val categoryDialogNewTitle: String
    val categoryEdit: String
    val categoryFilterAll: String
    val categoryInfo: String
    val categoryNameLabel: String
    val categoryShowOrders: String
    val categoryTitle: String
    val clearFilters: String
    val editOrderDialogTitle: String
    val emptyMessage: (Boolean) -> String
    val emptyTitle: (Boolean) -> String
    val featureCategoriesDescription: String
    val featureCategoriesTitle: String
    val featureNotesDescription: String
    val featureNotesTitle: String
    val featurePriorityDescription: String
    val featurePriorityTitle: String
    val featureSearchDescription: String
    val featureSearchTitle: String
    val featuresTitle: String
    val featureThemeSupportDescription: String
    val featureThemeSupportTitle: String
    val filterAll: String
    val filterPending: String
    val filterReceived: String
    val highPriorityLabel: (Int) -> String
    val languageEnglish: String
    val languageEnglishSubtitle: String
    val languageTitle: String
    val languageTurkish: String
    val languageTurkishSubtitle: String
    val linkInvalid: String
    val linkLabel: String
    val linkPlaceholder: String
    val mainCategoryLabel: String
    val multiSelectCloseContentDescription: String
    val multiSelectDeleteContentDescription: String
    val newOrder: String
    val noteLabel: String
    val notePlaceholder: String
    val optionalDetailsLabel: String
    val orderListLabel: (Int) -> String
    val orderNameLabel: String
    val orderNamePlaceholder: String
    val orderScreenTitle: String
    val orderSettingsContentDescription: String
    val pendingOrdersLabel: (Int) -> String
    val priorityHigh: String
    val priorityLabel: String
    val priorityLow: String
    val priorityMedium: String
    val scaleFollowSystemSubtitle: String
    val scaleFollowSystemTitle: String
    val scaleSlidersDisabledHint: String
    val scaleTextLabel: (Int) -> String
    val scaleTitle: String
    val scaleUiLabel: (Int) -> String
    val searchClearContentDescription: String
    val searchPlaceholder: String
    val selectedCountLabel: (Int) -> String
    val settingsBackContentDescription: String
    val settingsTitle: String
    val statusPending: String
    val statusReceived: String
    val subCategoryColorLabel: String
    val subCategoryDelete: String
    val subCategoryDialogEditTitle: String
    val subCategoryDialogNewTitle: String
    val subCategoryEmptyHint: String
    val subCategoryLabel: String
    val subCategoryManageDescription: String
    val subCategoryManageTitle: String
    val subCategoryNameLabel: String
    val subCategoryPickColorTitle: String
    val subDrink: String
    val subFood: String
    val subOther: String
    val subPersonal: String
    val subTool: String
    val summaryCardDensityCompactSubtitle: String
    val summaryCardDensityCompactTitle: String
    val summaryCardDensityComfortableSubtitle: String
    val summaryCardDensityComfortableTitle: String
    val summaryCardDensityTitle: String
    val summaryPending: String
    val summaryReceived: String
    val summaryTitle: String
    val summaryTotal: String
    val themeDarkSubtitle: String
    val themeDarkTitle: String
    val themeLightSubtitle: String
    val themeLightTitle: String
    val themeSystemSubtitle: String
    val themeSystemTitle: String
    val viewModeCardTitle: String
    val viewModeCardSubtitle: String
    val viewModeCompactTitle: String
    val viewModeCompactSubtitle: String
    val viewModeGridTitle: String
    val viewModeGridSubtitle: String
    val viewModeTitle: String
}

/**
 * Static CompositionLocal is appropriate here: language changes are rare and are driven
 * by the top-level provider recomposition anyway.
 *
 * Default is English to avoid silently falling back to Turkish if the provider is forgotten.
 */
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

fun stringsFor(language: AppLanguage): AppStrings =
    when (language) {
        AppLanguage.TURKISH -> TurkishStrings
        AppLanguage.ENGLISH -> EnglishStrings
    }

fun AppStrings.priorityLabel(priority: Priority): String = when (priority) {
    Priority.HIGH -> priorityHigh
    Priority.MEDIUM -> priorityMedium
    Priority.LOW -> priorityLow
}

fun AppStrings.filterLabel(filter: FilterOption): String = when (filter) {
    FilterOption.ALL -> filterAll
    FilterOption.PENDING -> filterPending
    FilterOption.RECEIVED -> filterReceived
}

/** A safe localized label for the built-in "Other" id, used as a last-resort fallback in UI. */
fun AppStrings.otherSubCategoryLabel(): String =
    builtInSubCategoryOptions.firstOrNull { it.id == BuiltInSubCategoryIds.OTHER }?.name ?: "Other"
