package com.example.shoppingapp.ui.components

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.shoppingapp.model.MainCategory
import com.example.shoppingapp.model.Priority
import com.example.shoppingapp.model.SubCategoryOption
import com.example.shoppingapp.model.subCategoryIconFor
import com.example.shoppingapp.localization.LocalAppStrings
import com.example.shoppingapp.localization.priorityLabel

@Composable
fun AddOrderDialog(
    title: String,
    onTitleChange: (String) -> Unit,
    priority: Priority,
    onPriorityChange: (Priority) -> Unit,
    mainCategoryId: Int?,
    onMainCategoryChange: (Int?) -> Unit,
    mainCategories: List<MainCategory>,
    subCategoryId: String,
    onSubCategoryChange: (String) -> Unit,
    subCategoryOptions: List<SubCategoryOption>,
    note: String,
    onNoteChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    link: String,
    onLinkChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val strings = LocalAppStrings.current

    OrderUpsertDialog(
        dialogTitle = strings.addOrderDialogTitle,
        confirmText = strings.actionAdd,
        confirmIcon = Icons.Default.Add,
        title = title,
        onTitleChange = onTitleChange,
        priority = priority,
        onPriorityChange = onPriorityChange,
        mainCategoryId = mainCategoryId,
        onMainCategoryChange = onMainCategoryChange,
        mainCategories = mainCategories,
        subCategoryId = subCategoryId,
        onSubCategoryChange = onSubCategoryChange,
        subCategoryOptions = subCategoryOptions,
        note = note,
        onNoteChange = onNoteChange,
        budget = budget,
        onBudgetChange = onBudgetChange,
        link = link,
        onLinkChange = onLinkChange,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditOrderDialog(
    title: String,
    onTitleChange: (String) -> Unit,
    priority: Priority,
    onPriorityChange: (Priority) -> Unit,
    mainCategoryId: Int?,
    onMainCategoryChange: (Int?) -> Unit,
    mainCategories: List<MainCategory>,
    subCategoryId: String,
    onSubCategoryChange: (String) -> Unit,
    subCategoryOptions: List<SubCategoryOption>,
    note: String,
    onNoteChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    link: String,
    onLinkChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val strings = LocalAppStrings.current

    OrderUpsertDialog(
        dialogTitle = strings.editOrderDialogTitle,
        confirmText = strings.actionSave,
        confirmIcon = Icons.Default.Save,
        title = title,
        onTitleChange = onTitleChange,
        priority = priority,
        onPriorityChange = onPriorityChange,
        mainCategoryId = mainCategoryId,
        onMainCategoryChange = onMainCategoryChange,
        mainCategories = mainCategories,
        subCategoryId = subCategoryId,
        onSubCategoryChange = onSubCategoryChange,
        subCategoryOptions = subCategoryOptions,
        note = note,
        onNoteChange = onNoteChange,
        budget = budget,
        onBudgetChange = onBudgetChange,
        link = link,
        onLinkChange = onLinkChange,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
private fun OrderUpsertDialog(
    dialogTitle: String,
    confirmText: String,
    confirmIcon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onTitleChange: (String) -> Unit,
    priority: Priority,
    onPriorityChange: (Priority) -> Unit,
    mainCategoryId: Int?,
    onMainCategoryChange: (Int?) -> Unit,
    mainCategories: List<MainCategory>,
    subCategoryId: String,
    onSubCategoryChange: (String) -> Unit,
    subCategoryOptions: List<SubCategoryOption>,
    note: String,
    onNoteChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    link: String,
    onLinkChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val strings = LocalAppStrings.current

    val normalizedBudget = budget.trim().replace(',', '.')
    val parsedBudget = normalizedBudget.toDoubleOrNull()
    val isBudgetError = budget.isNotBlank() && parsedBudget == null

    val trimmedLink = link.trim()
    val isLinkError = trimmedLink.isNotEmpty() && !Patterns.WEB_URL.matcher(trimmedLink).matches()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                dialogTitle,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text(strings.orderNameLabel) },
                    placeholder = { Text(strings.orderNamePlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )

                Text(
                    text = strings.mainCategoryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mainCategories) { cat ->
                        FilterChip(
                            selected = mainCategoryId == cat.id,
                            onClick = { onMainCategoryChange(cat.id) },
                            label = { Text(cat.name) }
                        )
                    }
                }

                Text(
                    text = strings.subCategoryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(subCategoryOptions, key = { it.id }) { sub ->
                        FilterChip(
                            selected = subCategoryId == sub.id,
                            onClick = { onSubCategoryChange(sub.id) },
                            label = { Text(sub.name) },
                            leadingIcon = {
                                Icon(
                                    subCategoryIconFor(sub.iconId),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = sub.colorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }

                Text(
                    text = strings.priorityLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Priority.entries.size) { index ->
                        val p = Priority.entries[index]
                        val color = when (p) {
                            Priority.HIGH -> MaterialTheme.colorScheme.error
                            Priority.MEDIUM -> MaterialTheme.colorScheme.tertiary
                            Priority.LOW -> MaterialTheme.colorScheme.primary
                        }
                        FilterChip(
                            selected = priority == p,
                            onClick = { onPriorityChange(p) },
                            label = { Text(strings.priorityLabel(p), maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    p.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (priority == p) color else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color.copy(alpha = 0.2f),
                                selectedLabelColor = color
                            )
                        )
                    }
                }

                Text(
                    text = strings.optionalDetailsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = budget,
                        onValueChange = onBudgetChange,
                        label = { Text(strings.budgetLabel) },
                        placeholder = { Text(strings.budgetPlaceholder) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        isError = isBudgetError,
                        supportingText = {
                            if (isBudgetError) Text(strings.budgetInvalid)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.AttachMoney, contentDescription = null)
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        )
                    )

                    OutlinedTextField(
                        value = link,
                        onValueChange = onLinkChange,
                        label = { Text(strings.linkLabel) },
                        placeholder = { Text(strings.linkPlaceholder) },
                        modifier = Modifier.weight(1.3f),
                        singleLine = true,
                        isError = isLinkError,
                        supportingText = {
                            if (isLinkError) Text(strings.linkInvalid)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Link, contentDescription = null)
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = { Text(strings.noteLabel) },
                    placeholder = { Text(strings.notePlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = title.isNotBlank() && !isBudgetError && !isLinkError
            ) {
                Icon(confirmIcon, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.actionCancel)
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
