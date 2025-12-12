package com.example.shoppingapp.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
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
    val link: String = "",
    val budget: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)
