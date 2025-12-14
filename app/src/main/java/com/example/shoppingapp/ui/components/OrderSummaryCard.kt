package com.example.shoppingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.FilterOption
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.ui.theme.SummaryCardDensity

@Composable
fun OrderSummaryCard(
    total: Int,
    pending: Int,
    received: Int,
    highPriority: Int,
    selectedFilter: FilterOption,
    onFilterChange: (FilterOption) -> Unit,
    density: SummaryCardDensity = SummaryCardDensity.COMPACT
) {
    val strings = LocalAppStrings.current
    val compact = density == SummaryCardDensity.COMPACT

    val cardCorner = if (compact) 20.dp else 24.dp
    val cardShadow = if (compact) 6.dp else 8.dp
    val containerPadding = if (compact) 14.dp else 20.dp
    val contentSpacing = if (compact) 12.dp else 16.dp
    val statRowSpacing = if (compact) 10.dp else 12.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(cardShadow, RoundedCornerShape(cardCorner)),
        shape = RoundedCornerShape(cardCorner),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(containerPadding)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(contentSpacing)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.summaryTitle,
                        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (highPriority > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (compact) 10.dp else 12.dp,
                                    vertical = if (compact) 4.dp else 6.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                                )
                                Text(
                                    text = strings.highPriorityLabel(highPriority),
                                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(statRowSpacing)
                ) {
                    SummaryStatItem(
                        label = strings.summaryTotal,
                        value = total,
                        icon = Icons.AutoMirrored.Filled.List,
                        selected = selectedFilter == FilterOption.ALL,
                        onClick = { onFilterChange(FilterOption.ALL) },
                        modifier = Modifier.weight(1f),
                        density = density
                    )
                    SummaryStatItem(
                        label = strings.summaryPending,
                        value = pending,
                        icon = Icons.Default.Refresh,
                        selected = selectedFilter == FilterOption.PENDING,
                        onClick = { onFilterChange(FilterOption.PENDING) },
                        modifier = Modifier.weight(1f),
                        density = density
                    )
                    SummaryStatItem(
                        label = strings.summaryReceived,
                        value = received,
                        icon = Icons.Default.CheckCircle,
                        selected = selectedFilter == FilterOption.RECEIVED,
                        onClick = { onFilterChange(FilterOption.RECEIVED) },
                        modifier = Modifier.weight(1f),
                        density = density
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryStatItem(
    label: String,
    value: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    density: SummaryCardDensity = SummaryCardDensity.COMPACT
) {
    val compact = density == SummaryCardDensity.COMPACT
    val backgroundColor = if (selected) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f)
    val contentAlpha = if (selected) 1f else 0.85f

    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(if (compact) 14.dp else 16.dp),
        color = backgroundColor,
        tonalElevation = if (selected) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = if (compact) 8.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            if (compact) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = contentAlpha),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = contentAlpha),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = label,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = contentAlpha)
            )
        }
    }
}
