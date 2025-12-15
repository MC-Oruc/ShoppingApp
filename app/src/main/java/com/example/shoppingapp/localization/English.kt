package com.example.shoppingapp.localization

import com.example.shoppingapp.model.BuiltInSubCategoryIds
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.defaultBuiltInSubCategoryIconId

/** Base language. Other languages can delegate to this to get English fallback for missing keys. */
object EnglishStrings : AppStrings {
    override val aboutDescription: String = "Track your orders easily, group them, and prioritize what matters."
    override val aboutTitle: String = "About"
    override val aboutVersionLabel: String = "Version 2.0.0"
    override val actionAdd: String = "Add"
    override val actionCancel: String = "Cancel"
    override val actionDelete: String = "Delete"
    override val actionEdit: String = "Edit"
    override val actionMarkReceived: String = "Mark received"
    override val actionRebuy: String = "Buy again"
    override val actionSave: String = "Save"
    override val addOrderDialogTitle: String = "New Order"
    override val appearanceTitle: String = "Appearance"
    override val appName: String = "Order Tracker"
    override val backAgainToExit: String = "Press back again to exit"
    override val budgetInvalid: String = "Enter a valid budget (e.g. 199.90)"
    override val budgetLabel: String = "Budget"
    override val budgetPlaceholder: String = "e.g. 199.90"

    override val builtInSubCategoryOptions: List<SubCategoryOption> by lazy(LazyThreadSafetyMode.NONE) {
        listOf(
            SubCategoryOption(id = BuiltInSubCategoryIds.FOOD, name = subFood, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.FOOD), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.DRINK, name = subDrink, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.DRINK), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.TOOL, name = subTool, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.TOOL), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.PERSONAL, name = subPersonal, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.PERSONAL), colorArgb = null, isCustom = false),
            SubCategoryOption(id = BuiltInSubCategoryIds.OTHER, name = subOther, iconId = defaultBuiltInSubCategoryIconId(BuiltInSubCategoryIds.OTHER), colorArgb = null, isCustom = false)
        )
    }

    override val categoryAdd: String = "Add Category"
    override val categoryAll: String = "All"
    override val categoryDelete: String = "Delete"
    override val categoryDetailLabel: String = "Details (optional)"
    override val categoryDetailPlaceholder: String = "e.g. Groceries, monthly bills..."
    override val categoryDialogEditTitle: String = "Edit Category"
    override val categoryDialogNewTitle: String = "New Category"
    override val categoryEdit: String = "Edit"
    override val categoryFilterAll: String = "All Categories"
    override val categoryInfo: String = "Manage main categories. The middle screen filters orders by your selection."
    override val categoryNameLabel: String = "Category name"
    override val categoryShowOrders: String = "Show orders in this category"
    override val categoryTitle: String = "Categories"
    override val clearFilters: String = "Clear filters"
    override val editOrderDialogTitle: String = "Edit Order"
    override val emptyMessage: (Boolean) -> String = { hasFilters -> if (hasFilters) "Try another search term or filter." else "Tap + to add a new order." }
    override val emptyTitle: (Boolean) -> String = { hasFilters -> if (hasFilters) "No results" else "No orders yet" }
    override val featureCategoriesDescription: String = "Organize orders by category"
    override val featureCategoriesTitle: String = "Categories"
    override val featureNotesDescription: String = "Add notes to orders"
    override val featureNotesTitle: String = "Notes"
    override val featurePriorityDescription: String = "Highlight important orders"
    override val featurePriorityTitle: String = "Priority Levels"
    override val featureSearchDescription: String = "Find your orders quickly"
    override val featureSearchTitle: String = "Search & Filter"
    override val featuresTitle: String = "Features"
    override val featureThemeSupportDescription: String = "Light, dark, or system theme"
    override val featureThemeSupportTitle: String = "Theme Support"
    override val filterAll: String = "All"
    override val filterPending: String = "Pending"
    override val filterReceived: String = "Received"
    override val highPriorityLabel: (Int) -> String = { count -> "$count high priority" }
    override val languageEnglish: String = "English"
    override val languageEnglishSubtitle: String = "Use the app in English"
    override val languageTitle: String = "Language"
    override val languageTurkish: String = "Turkish"
    override val languageTurkishSubtitle: String = "Uygulamayı Türkçe kullan"
    override val linkInvalid: String = "Enter a valid link (e.g. https://...)"
    override val linkLabel: String = "Web link"
    override val linkPlaceholder: String = "https://..."
    override val mainCategoryLabel: String = "Main Category"
    override val multiSelectCloseContentDescription: String = "Exit multi-select"
    override val multiSelectDeleteContentDescription: String = "Delete selected"
    override val newOrder: String = "New Order"
    override val noteLabel: String = "Note (optional)"
    override val notePlaceholder: String = "Additional info..."
    override val optionalDetailsLabel: String = "Details (optional)"
    override val orderListLabel: (Int) -> String = { count -> "Orders ($count)" }
    override val orderNameLabel: String = "Order Name"
    override val orderNamePlaceholder: String = "e.g. Filter coffee 250g"
    override val orderScreenTitle: String = "Order Tracker"
    override val orderSettingsContentDescription: String = "Settings"
    override val pendingOrdersLabel: (Int) -> String = { pending -> "$pending pending order${if (pending == 1) "" else "s"}" }
    override val priorityHigh: String = "High"
    override val priorityLabel: String = "Priority"
    override val priorityLow: String = "Low"
    override val priorityMedium: String = "Normal"
    override val scaleFollowSystemSubtitle: String = "Uses accessibility settings (recommended)"
    override val scaleFollowSystemTitle: String = "Follow system"
    override val scaleSlidersDisabledHint: String = "Turn off 'Follow system' to customize."
    override val scaleTextLabel: (Int) -> String = { percent -> "Text scale: $percent%" }
    override val scaleTitle: String = "Scaling"
    override val scaleUiLabel: (Int) -> String = { percent -> "UI scale: $percent%" }
    override val searchClearContentDescription: String = "Clear"
    override val searchPlaceholder: String = "Search orders..."
    override val selectedCountLabel: (Int) -> String = { count -> "$count selected" }
    override val settingsBackContentDescription: String = "Back"
    override val settingsTitle: String = "Settings"
    override val statusPending: String = "Pending"
    override val statusReceived: String = "Received"
    override val subCategoryColorLabel: String = "Color"
    override val subCategoryDelete: String = "Delete subcategory"
    override val subCategoryDialogEditTitle: String = "Edit Subcategory"
    override val subCategoryDialogNewTitle: String = "New Subcategory"
    override val subCategoryEmptyHint: String = "No subcategories yet. Tap + to add one."
    override val subCategoryLabel: String = "Subcategory"
    override val subCategoryManageDescription: String = "Manage subcategories. This list is used while adding orders and filtering."
    override val subCategoryManageTitle: String = "Subcategories"
    override val subCategoryNameLabel: String = "Subcategory name"
    override val subCategoryPickColorTitle: String = "Pick a color"
    override val subDrink: String = "Drink"
    override val subFood: String = "Food"
    override val subOther: String = "Other"
    override val subPersonal: String = "Personal"
    override val subTool: String = "Tool"
    override val summaryCardDensityCompactSubtitle: String = "Takes less space"
    override val summaryCardDensityCompactTitle: String = "Compact"
    override val summaryCardDensityComfortableSubtitle: String = "More roomy layout"
    override val summaryCardDensityComfortableTitle: String = "Classic"
    override val summaryCardDensityTitle: String = "Overview Card"
    override val summaryPending: String = "Pending"
    override val summaryReceived: String = "Received"
    override val summaryTitle: String = "📊 Overview"
    override val summaryTotal: String = "Total"
    override val themeDarkSubtitle: String = "Always use dark mode"
    override val themeDarkTitle: String = "Dark Theme"
    override val themeLightSubtitle: String = "Always use light mode"
    override val themeLightTitle: String = "Light Theme"
    override val themeSystemSubtitle: String = "Match your device setting"
    override val themeSystemTitle: String = "Follow System"
    override val viewModeCardTitle: String = "Cards"
    override val viewModeCardSubtitle: String = "Expandable cards with full details"
    override val viewModeCompactTitle: String = "Compact"
    override val viewModeCompactSubtitle: String = "Condensed list, more items visible"
    override val viewModeGridTitle: String = "Grid"
    override val viewModeGridSubtitle: String = "Two-column overview"
    override val viewModeTitle: String = "List View"
}
