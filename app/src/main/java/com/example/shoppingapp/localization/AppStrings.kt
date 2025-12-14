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
    val settingsTitle: String
    val settingsBackContentDescription: String
    val appearanceTitle: String
    val summaryCardDensityTitle: String
    val summaryCardDensityCompactTitle: String
    val summaryCardDensityCompactSubtitle: String
    val summaryCardDensityComfortableTitle: String
    val summaryCardDensityComfortableSubtitle: String
    val scaleTitle: String
    val scaleFollowSystemTitle: String
    val scaleFollowSystemSubtitle: String
    val scaleUiLabel: (Int) -> String
    val scaleTextLabel: (Int) -> String
    val scaleSlidersDisabledHint: String
    val themeSystemTitle: String
    val themeSystemSubtitle: String
    val themeLightTitle: String
    val themeLightSubtitle: String
    val themeDarkTitle: String
    val themeDarkSubtitle: String
    val languageTitle: String
    val languageTurkish: String
    val languageTurkishSubtitle: String
    val languageEnglish: String
    val languageEnglishSubtitle: String
    val aboutTitle: String
    val appName: String
    val aboutVersionLabel: String
    val aboutDescription: String
    val featuresTitle: String
    val featureSearchTitle: String
    val featureSearchDescription: String
    val featureCategoriesTitle: String
    val featureCategoriesDescription: String
    val featurePriorityTitle: String
    val featurePriorityDescription: String
    val featureNotesTitle: String
    val featureNotesDescription: String
    val featureThemeSupportTitle: String
    val featureThemeSupportDescription: String
    val categoryTitle: String
    val categoryAdd: String
    val categoryInfo: String
    val categoryAll: String
    val categoryShowOrders: String
    val categoryEdit: String
    val categoryDelete: String
    val categoryDialogEditTitle: String
    val categoryDialogNewTitle: String
    val categoryNameLabel: String
    val categoryDetailLabel: String
    val categoryDetailPlaceholder: String
    val subCategoryManageTitle: String
    val subCategoryManageDescription: String
    val subCategoryDialogNewTitle: String
    val subCategoryDialogEditTitle: String
    val subCategoryNameLabel: String
    val subCategoryDelete: String
    val subCategoryEmptyHint: String
    val subCategoryColorLabel: String
    val subCategoryPickColorTitle: String
    val actionSave: String
    val actionCancel: String
    val backAgainToExit: String
    val orderScreenTitle: String
    val orderSettingsContentDescription: String
    val selectedCountLabel: (Int) -> String
    val multiSelectCloseContentDescription: String
    val multiSelectDeleteContentDescription: String
    val pendingOrdersLabel: (Int) -> String
    val orderListLabel: (Int) -> String
    val clearFilters: String
    val newOrder: String
    val summaryTitle: String
    val highPriorityLabel: (Int) -> String
    val summaryTotal: String
    val summaryPending: String
    val summaryReceived: String
    val emptyTitle: (Boolean) -> String
    val emptyMessage: (Boolean) -> String
    val searchPlaceholder: String
    val searchClearContentDescription: String
    val statusReceived: String
    val statusPending: String
    val actionMarkReceived: String
    val actionDelete: String
    val filterAll: String
    val filterPending: String
    val filterReceived: String
    val categoryFilterAll: String
    val addOrderDialogTitle: String
    val editOrderDialogTitle: String
    val orderNameLabel: String
    val orderNamePlaceholder: String
    val mainCategoryLabel: String
    val subCategoryLabel: String
    val priorityLabel: String
    val noteLabel: String
    val notePlaceholder: String
    val optionalDetailsLabel: String
    val budgetLabel: String
    val budgetPlaceholder: String
    val linkLabel: String
    val linkPlaceholder: String
    val linkInvalid: String
    val budgetInvalid: String
    val actionAdd: String
    val actionEdit: String
    val actionRebuy: String
    val priorityHigh: String
    val priorityMedium: String
    val priorityLow: String
    val subFood: String
    val subDrink: String
    val subTool: String
    val subPersonal: String
    val subOther: String

    /** Cached built-in subcategory options for the current language (no per-call allocations). */
    val builtInSubCategoryOptions: List<SubCategoryOption>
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
