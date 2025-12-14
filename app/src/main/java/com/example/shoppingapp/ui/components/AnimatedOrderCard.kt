package com.example.shoppingapp.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.shoppingapp.model.Order
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.subCategoryIconFor
import com.example.shoppingapp.ui.theme.ExpandEnterSpec
import com.example.shoppingapp.ui.theme.ExpandExitSpec
import com.example.shoppingapp.ui.theme.FadeEnterSpec
import com.example.shoppingapp.ui.theme.FadeExitSpec
import com.example.shoppingapp.ui.theme.TweenMedium
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.localization.priorityLabel
import java.text.NumberFormat

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimatedOrderCard(
    order: Order,
    subCategory: SubCategoryOption,
    onMarkReceived: () -> Unit,
    onEdit: () -> Unit,
    onRebuy: () -> Unit,
    onRemove: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongPress: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var showPreviewDialog by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(selectionMode) {
        if (selectionMode) expanded = false
    }
    val cardScale by animateFloatAsState(
        targetValue = if (order.received) 0.98f else 1f,
        animationSpec = TweenMedium,
        label = "cardScale"
    )

    val priorityColor = when (order.priority) {
        Priority.HIGH -> if (order.received)
            MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.error
        Priority.MEDIUM -> if (order.received)
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.tertiary
        Priority.LOW -> if (order.received)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.primary
    }

    val previewUrl = order.previewImageUrl
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

    // Slightly larger thumbnail when collapsed; a touch smaller when expanded to keep header airy.
    val headerThumbnailSize = if (expanded) 34.dp else 38.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            // Ensure press indication (ripple/overlay) respects the rounded corners.
            .clip(cardShape)
            .combinedClickable(
                interactionSource = interactionSource,
                // In selection mode, disable ripple/state-layer indication. The default indication can
                // look like a lighter rectangle in the middle of a dimmed card, which feels odd.
                indication = if (selectionMode) null else LocalIndication.current,
                onLongClick = onLongPress,
                onClick = {
                    if (selectionMode) onClick() else expanded = !expanded
                }
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = when {
                selected -> MaterialTheme.colorScheme.primaryContainer
                order.received -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (order.received) 0.dp else 2.dp
        )
    ) {
        Box {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(priorityColor)
                    )

                    if (previewUrl != null) {
                        Box(
                            modifier = Modifier
                                .size(headerThumbnailSize)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .clickable { showPreviewDialog = true }
                        ) {
                            AsyncImage(
                                model = previewUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = if (expanded) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Ellipsis,
                            textDecoration = if (order.received) TextDecoration.LineThrough else null,
                            color = if (order.received)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    subCategoryIconFor(subCategory.iconId),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = subCategory.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = subCategory.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "•",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = strings.priorityLabel(order.priority),
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityColor
                            )
                        }
                    }
                }

                StatusBadge(received = order.received)
            }

            AnimatedVisibility(
                visible = expanded && order.note.isNotEmpty(),
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = order.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val hasDetails = order.budget != null || order.link.isNotBlank()
            AnimatedVisibility(
                visible = expanded && hasDetails,
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (order.budget != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachMoney,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${strings.budgetLabel}: ${NumberFormat.getCurrencyInstance().format(order.budget)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (order.link.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${strings.linkLabel}: ${order.link}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val uri = Uri.parse(order.link)
                                            val intent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(intent)
                                        }
                                    },
                                    contentPadding = ButtonDefaults.ContentPadding
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded && previewUrl != null,
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.20f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .aspectRatio(16f / 9f)
                            .clickable { showPreviewDialog = true }
                    ) {
                        AsyncImage(
                            model = previewUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center
                        )
                    }
                }
            }

            if (showPreviewDialog && previewUrl != null) {
                Dialog(onDismissRequest = { showPreviewDialog = false }) {
                    val cfg = LocalConfiguration.current
                    val density = LocalDensity.current
                    val maxDialogWidth = (cfg.screenWidthDp * 0.92f).dp
                    val maxDialogHeight = (cfg.screenHeightDp * 0.85f).dp

                    // Standard dialog appear animation (center scale + fade), independent of tap position.
                    val appear = remember(previewUrl) { Animatable(0f) }
                    LaunchedEffect(previewUrl) {
                        appear.snapTo(0f)
                        appear.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                        )
                    }
                    val eased = appear.value
                    val dialogScale = 0.92f + 0.08f * eased
                    val dialogAlpha = 0.15f + 0.85f * eased

                    var dialogSurfaceBounds by remember(previewUrl) { mutableStateOf<Rect?>(null) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            // Dialog content fills the whole window; we implement our own
                            // "tap outside to dismiss" by checking whether the tap is outside
                            // the centered Surface bounds.
                            .pointerInput(dialogSurfaceBounds) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val down = event.changes
                                            .firstOrNull { it.changedToDownIgnoreConsumed() }
                                            ?: continue

                                        val bounds = dialogSurfaceBounds
                                        if (bounds != null && !bounds.contains(down.position)) {
                                            showPreviewDialog = false
                                        }
                                    }
                                }
                            }
                    ) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                                .sizeIn(maxWidth = maxDialogWidth, maxHeight = maxDialogHeight)
                                .onGloballyPositioned { coords ->
                                    dialogSurfaceBounds = coords.boundsInParent()
                                }
                                .graphicsLayer {
                                    scaleX = dialogScale
                                    scaleY = dialogScale
                                    alpha = dialogAlpha
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(12.dp)
                            ) {
                                // Size the content to the image's intrinsic size (scaled down to fit the screen).
                                var targetSize by remember(previewUrl) { mutableStateOf<DpSize?>(null) }

                                SubcomposeAsyncImage(
                                    model = previewUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.align(Alignment.Center),
                                    loading = {
                                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                    },
                                    success = {
                                        val intrinsic = painter.intrinsicSize
                                        val w = intrinsic.width
                                        val h = intrinsic.height

                                        // If Coil can't determine intrinsic size, fall back to a sensible fit.
                                        val computed = if (w.isFinite() && h.isFinite() && w > 0f && h > 0f) {
                                            val maxWpx = with(density) { (maxDialogWidth - 24.dp).toPx() }
                                            val maxHpx = with(density) { (maxDialogHeight - 24.dp).toPx() }
                                            val s = minOf(maxWpx / w, maxHpx / h, 1f)
                                            with(density) {
                                                DpSize((w * s).toDp(), (h * s).toDp())
                                            }
                                        } else {
                                            null
                                        }

                                        if (computed != null && computed != targetSize) targetSize = computed

                                        val contentModifier = if (targetSize != null) {
                                            Modifier.size(targetSize!!)
                                        } else {
                                            Modifier.sizeIn(
                                                maxWidth = maxDialogWidth - 24.dp,
                                                maxHeight = maxDialogHeight - 24.dp
                                            )
                                        }

                                        SubcomposeAsyncImageContent(modifier = contentModifier)
                                    }
                                )

                                // Smaller visual close button (keep it unobtrusive over the image).
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.30f)
                                        )
                                        .clickable { showPreviewDialog = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = FadeEnterSpec) + expandVertically(animationSpec = ExpandEnterSpec),
                exit = fadeOut(animationSpec = FadeExitSpec) + shrinkVertically(animationSpec = ExpandExitSpec)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (order.received) {
                        FilledTonalButton(
                            onClick = onRebuy,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionRebuy)
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    if (!order.received) {
                        // Show Delete first, then Edit, then MarkReceived when expanded
                        OutlinedButton(
                            onClick = onRemove,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionDelete)
                        }
                        Spacer(Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = onEdit,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionEdit)
                        }
                        Spacer(Modifier.width(8.dp))

                        FilledTonalButton(
                            onClick = onMarkReceived,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionMarkReceived)
                        }
                        Spacer(Modifier.width(8.dp))
                    } else {
                        // For received orders, keep Edit and Delete after Rebuy
                        OutlinedButton(
                            onClick = onEdit,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionEdit)
                        }
                        Spacer(Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = onRemove,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.actionDelete)
                        }
                    }
                }
            }

            }

            // Uniform, corner-respecting scrim when multi-select is active.
            // This avoids a “lighter center rectangle” look from default press indications.
            if (selectionMode && !selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.06f))
                )
            }
        }
    }
}

@Composable
fun StatusBadge(received: Boolean) {
    val strings = LocalAppStrings.current
    val backgroundColor = if (received)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.secondaryContainer

    val contentColor = if (received)
        MaterialTheme.colorScheme.onPrimaryContainer
    else
        MaterialTheme.colorScheme.onSecondaryContainer

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (received) Icons.Default.CheckCircle else Icons.Default.Refresh,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (received) strings.statusReceived else strings.statusPending,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
