package com.example.shoppingapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.ui.theme.OrderListViewMode

/**
 * A compact toggle group to switch between order list view modes.
 * Shows icons for Card, Compact, and Grid views.
 */
@Composable
fun ViewModeSelector(
    currentMode: OrderListViewMode,
    onModeChange: (OrderListViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ViewModeOption(
                icon = Icons.Default.ViewAgenda,
                selected = currentMode == OrderListViewMode.CARD,
                onClick = { onModeChange(OrderListViewMode.CARD) },
                contentDescription = "Cards"
            )
            ViewModeOption(
                icon = Icons.AutoMirrored.Filled.ViewList,
                selected = currentMode == OrderListViewMode.COMPACT,
                onClick = { onModeChange(OrderListViewMode.COMPACT) },
                contentDescription = "Compact"
            )
            ViewModeOption(
                icon = Icons.Default.GridView,
                selected = currentMode == OrderListViewMode.GRID,
                onClick = { onModeChange(OrderListViewMode.GRID) },
                contentDescription = "Grid"
            )
        }
    }
}

@Composable
private fun ViewModeOption(
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    contentDescription: String
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f),
        animationSpec = tween(200),
        label = "viewModeBg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (selected)
            MaterialTheme.colorScheme.onPrimary
        else
            MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "viewModeIcon"
    )

    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.9f,
        animationSpec = tween(150),
        label = "viewModeScale"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(8.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = iconTint
        )
    }
}
