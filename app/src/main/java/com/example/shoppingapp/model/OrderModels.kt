package com.example.shoppingapp.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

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
    val name: String,
    /** Optional user-defined detail/description shown under the title in the category list. */
    val detail: String = ""
)

/**
 * Built-in subcategory ids.
 *
 * NOTE: Orders persist subcategories by id (String) to support user-defined subcategories.
 */
object BuiltInSubCategoryIds {
    const val FOOD = "FOOD"
    const val DRINK = "DRINK"
    const val TOOL = "TOOL"
    const val PERSONAL = "PERSONAL"
    const val OTHER = "OTHER"

    val all: List<String> = listOf(FOOD, DRINK, TOOL, PERSONAL, OTHER)
}

/** Supported icon ids for subcategories. Persist the id, resolve to an ImageVector at runtime. */
object SubCategoryIconIds {
    const val STAR = "STAR"
    const val FAVORITE = "FAVORITE"
    const val BUILD = "BUILD"
    const val PERSON = "PERSON"
    const val MORE = "MORE"
    const val TAG = "TAG"
    const val BAG = "BAG"
    const val CAFE = "CAFE"
    const val RESTAURANT = "RESTAURANT"
    const val HOME = "HOME"
    const val CLOTHES = "CLOTHES"
    const val CATEGORY = "CATEGORY"

    val all: List<String> = listOf(
        STAR,
        FAVORITE,
        BUILD,
        PERSON,
        MORE,
        TAG,
        BAG,
        CAFE,
        RESTAURANT,
        HOME,
        CLOTHES,
        CATEGORY
    )
}

fun subCategoryIconFor(iconId: String): ImageVector = when (iconId) {
    SubCategoryIconIds.STAR -> Icons.Default.Star
    SubCategoryIconIds.FAVORITE -> Icons.Default.Favorite
    SubCategoryIconIds.BUILD -> Icons.Default.Build
    SubCategoryIconIds.PERSON -> Icons.Default.Person
    SubCategoryIconIds.MORE -> Icons.Default.MoreVert
    SubCategoryIconIds.TAG -> Icons.Default.LocalOffer
    SubCategoryIconIds.BAG -> Icons.Default.LocalGroceryStore
    SubCategoryIconIds.CAFE -> Icons.Default.LocalCafe
    SubCategoryIconIds.RESTAURANT -> Icons.Default.Restaurant
    SubCategoryIconIds.HOME -> Icons.Default.Home
    SubCategoryIconIds.CLOTHES -> Icons.Default.Checkroom
    SubCategoryIconIds.CATEGORY -> Icons.Default.Category
    else -> Icons.Default.Category
}

fun defaultBuiltInSubCategoryIconId(subCategoryId: String): String = when (subCategoryId) {
    BuiltInSubCategoryIds.FOOD -> SubCategoryIconIds.STAR
    BuiltInSubCategoryIds.DRINK -> SubCategoryIconIds.FAVORITE
    BuiltInSubCategoryIds.TOOL -> SubCategoryIconIds.BUILD
    BuiltInSubCategoryIds.PERSONAL -> SubCategoryIconIds.PERSON
    BuiltInSubCategoryIds.OTHER -> SubCategoryIconIds.MORE
    else -> SubCategoryIconIds.CATEGORY
}

/** A user-created subcategory persisted in DataStore. */
data class UserSubCategory(
    val id: String,
    val name: String,
    val iconId: String = SubCategoryIconIds.TAG,
    /** ARGB Int (e.g., 0xFF2196F3). */
    val colorArgb: Int = 0xFF4CAF50.toInt()
)

/** A UI-ready option (built-in or user-created). */
data class SubCategoryOption(
    val id: String,
    val name: String,
    val iconId: String,
    /** ARGB Int, nullable for default/themed coloring (mostly for built-ins). */
    val colorArgb: Int?,
    val isCustom: Boolean
)

// Sipariş veri sınıfı
data class Order(
    val id: Int,
    val title: String,
    val received: Boolean,
    val priority: Priority = Priority.MEDIUM,
    val mainCategoryId: Int? = null,
    /**
     * Subcategory id. For built-ins, use [BuiltInSubCategoryIds]. For user-created values,
     * it should match an id from [UserSubCategory].
     */
    val subCategoryId: String = BuiltInSubCategoryIds.OTHER,
    val note: String = "",
    val link: String = "",
    /** Preview image URL extracted from [link] (OG/Twitter/JSON-LD), best-effort. */
    val previewImageUrl: String? = null,
    val budget: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)
