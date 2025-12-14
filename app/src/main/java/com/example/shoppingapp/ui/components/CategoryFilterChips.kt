package com.example.shoppingapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.FilterOption
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.subCategoryIconFor
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.localization.filterLabel

@Composable
fun FilterChips(
    selectedFilter: FilterOption,
    onFilterChange: (FilterOption) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FilterOption.entries) { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(strings.filterLabel(filter)) },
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
    selectedCategoryId: String?,
    onCategoryChange: (String?) -> Unit,
    categories: List<SubCategoryOption>
) {
    val strings = LocalAppStrings.current
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onCategoryChange(null) },
                label = { Text(strings.categoryFilterAll) },
                leadingIcon = if (selectedCategoryId == null) {
                    { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
                } else null
            )
        }
        items(categories, key = { it.id }) { category ->
            FilterChip(
                selected = selectedCategoryId == category.id,
                onClick = {
                    onCategoryChange(if (selectedCategoryId == category.id) null else category.id)
                },
                label = { Text(category.name) },
                leadingIcon = {
                    Icon(
                        subCategoryIconFor(category.iconId),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = category.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant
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
