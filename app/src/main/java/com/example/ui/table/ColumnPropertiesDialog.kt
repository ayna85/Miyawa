package com.example.ui.table

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CalendarType
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.SelectableOption
import com.example.model.TextAlign
import com.example.ui.components.ColorPickerRow
import com.example.ui.components.PRESET_COLORS
import com.example.utils.NumberFormatter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColumnPropertiesDialog(
    initialColumn: ColumnDef,
    existingColumns: List<ColumnDef>,
    isNew: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (ColumnDef) -> Unit
) {
    var name by remember { mutableStateOf(initialColumn.name) }
    var type by remember { mutableStateOf(initialColumn.type) }
    var widthDp by remember { mutableFloatStateOf(initialColumn.widthDp.toFloat()) }
    var textAlign by remember { mutableStateOf(initialColumn.textAlign) }
    var isBold by remember { mutableStateOf(initialColumn.isBold) }
    var isItalic by remember { mutableStateOf(initialColumn.isItalic) }
    var textColorHex by remember { mutableStateOf(initialColumn.textColorHex) }
    var bgColorHex by remember { mutableStateOf(initialColumn.bgColorHex) }

    // Number / Amount settings
    var numberDecimals by remember { mutableIntStateOf(initialColumn.numberDecimals) }
    var thousandSeparator by remember { mutableStateOf(initialColumn.thousandSeparator) }
    var currencySymbol by remember { mutableStateOf(initialColumn.currencySymbol) }

    // Date settings
    var calendarType by remember { mutableStateOf(initialColumn.calendarType) }
    var dateFormat by remember { mutableStateOf(initialColumn.dateFormat) }

    // Formula settings
    var formula by remember { mutableStateOf(initialColumn.formula) }
    var aggregationType by remember { mutableStateOf(initialColumn.aggregationType) }

    // Selectable options
    var options by remember { mutableStateOf(initialColumn.options) }
    var newOptionLabel by remember { mutableStateOf("") }
    var newOptionColor by remember { mutableStateOf("#3B82F6") }

    var expandedTypeMenu by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    // Temporary column instance for live preview
    val previewColumn = ColumnDef(
        id = initialColumn.id,
        name = name.ifBlank { "Column" },
        type = type,
        widthDp = widthDp.toInt(),
        textAlign = textAlign,
        isBold = isBold,
        isItalic = isItalic,
        textColorHex = textColorHex,
        bgColorHex = bgColorHex,
        numberDecimals = numberDecimals,
        thousandSeparator = thousandSeparator,
        currencySymbol = currencySymbol,
        calendarType = calendarType,
        dateFormat = dateFormat,
        formula = formula,
        aggregationType = aggregationType,
        options = options
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) "Add Column" else "Column Properties",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Sample / Preview Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Live Column Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Render sample cell
                        val sampleBgColor = previewColumn.bgColorHex?.let {
                            try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { null }
                        } ?: MaterialTheme.colorScheme.surface

                        val sampleTextColor = previewColumn.textColorHex?.let {
                            try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { null }
                        } ?: MaterialTheme.colorScheme.onSurface

                        Surface(
                            color = sampleBgColor,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = when (textAlign) {
                                    TextAlign.LEFT -> Arrangement.Start
                                    TextAlign.CENTER -> Arrangement.Center
                                    TextAlign.RIGHT -> Arrangement.End
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val sampleText = NumberFormatter.getSamplePreview(previewColumn)
                                Text(
                                    text = sampleText,
                                    color = sampleTextColor,
                                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                                    fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // Column Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Column Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("column_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                // Column Type Selector
                ExposedDropdownMenuBox(
                    expanded = expandedTypeMenu,
                    onExpandedChange = { expandedTypeMenu = it }
                ) {
                    OutlinedTextField(
                        value = type.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Column Type") },
                        leadingIcon = {
                            Icon(
                                imageVector = when (type) {
                                    ColumnType.TEXT -> Icons.Default.TextFields
                                    ColumnType.NUMBER -> Icons.Default.Numbers
                                    ColumnType.AMOUNT -> Icons.Default.AttachMoney
                                    ColumnType.DATE -> Icons.Default.CalendarMonth
                                    ColumnType.IMAGE -> Icons.Default.Image
                                    ColumnType.FORMULA -> Icons.Default.Calculate
                                    ColumnType.SELECTABLE -> Icons.Default.List
                                    ColumnType.CHECKBOX -> Icons.Default.CheckBox
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeMenu) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedTypeMenu,
                        onDismissRequest = { expandedTypeMenu = false }
                    ) {
                        ColumnType.values().forEach { colType ->
                            DropdownMenuItem(
                                text = { Text(colType.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (colType) {
                                            ColumnType.TEXT -> Icons.Default.TextFields
                                            ColumnType.NUMBER -> Icons.Default.Numbers
                                            ColumnType.AMOUNT -> Icons.Default.AttachMoney
                                            ColumnType.DATE -> Icons.Default.CalendarMonth
                                            ColumnType.IMAGE -> Icons.Default.Image
                                            ColumnType.FORMULA -> Icons.Default.Calculate
                                            ColumnType.SELECTABLE -> Icons.Default.List
                                            ColumnType.CHECKBOX -> Icons.Default.CheckBox
                                        },
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    type = colType
                                    expandedTypeMenu = false
                                }
                            )
                        }
                    }
                }

                // Column Width Size & Presets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Column Width (Size)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("${widthDp.toInt()} dp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Compact (90)" to 90f, "Standard (140)" to 140f, "Wide (200)" to 200f, "Extra (280)" to 280f).forEach { (label, size) ->
                            FilterChip(
                                selected = (widthDp.toInt() in (size.toInt() - 10)..(size.toInt() + 10)),
                                onClick = { widthDp = size },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                    Slider(
                        value = widthDp,
                        onValueChange = { widthDp = it },
                        valueRange = 70f..360f
                    )
                }

                // Summary / Aggregation Method for this column
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Column Summary Method (Footer)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            null to "Default",
                            "SUM" to "Sum (∑)",
                            "AVG" to "Average (x̄)",
                            "COUNT" to "Count (N)",
                            "MIN" to "Min",
                            "MAX" to "Max",
                            "MEDIAN" to "Median"
                        ).forEach { (meth, label) ->
                            FilterChip(
                                selected = aggregationType == meth,
                                onClick = { aggregationType = meth },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                // Text Alignment & Typography Styling
                Text("Text Alignment & Style", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = textAlign == TextAlign.LEFT,
                        onClick = { textAlign = TextAlign.LEFT },
                        label = { Text("Left") },
                        leadingIcon = { Icon(Icons.Default.FormatAlignLeft, null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = textAlign == TextAlign.CENTER,
                        onClick = { textAlign = TextAlign.CENTER },
                        label = { Text("Center") },
                        leadingIcon = { Icon(Icons.Default.FormatAlignCenter, null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = textAlign == TextAlign.RIGHT,
                        onClick = { textAlign = TextAlign.RIGHT },
                        label = { Text("Right") },
                        leadingIcon = { Icon(Icons.Default.FormatAlignRight, null, modifier = Modifier.size(16.dp)) }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isBold,
                        onClick = { isBold = !isBold },
                        label = { Text("Bold") },
                        leadingIcon = { Icon(Icons.Default.FormatBold, null, modifier = Modifier.size(16.dp)) }
                    )
                    FilterChip(
                        selected = isItalic,
                        onClick = { isItalic = !isItalic },
                        label = { Text("Italic") },
                        leadingIcon = { Icon(Icons.Default.FormatItalic, null, modifier = Modifier.size(16.dp)) }
                    )
                }

                // Background Color styling
                Text("Background Accent", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                ColorPickerRow(
                    selectedColorHex = bgColorHex ?: "",
                    onColorSelected = { bgColorHex = if (bgColorHex == it) null else it }
                )

                // --- TYPE SPECIFIC SETTINGS ---

                // Number / Amount Settings
                if (type == ColumnType.NUMBER || type == ColumnType.AMOUNT) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Number Formatting", fontWeight = FontWeight.Bold)

                            if (type == ColumnType.AMOUNT) {
                                OutlinedTextField(
                                    value = currencySymbol,
                                    onValueChange = { currencySymbol = it },
                                    label = { Text("Currency Symbol") },
                                    placeholder = { Text("$ / € / £ / ETB") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Decimal Places (${numberDecimals})")
                                Row {
                                    listOf(0, 1, 2, 3, 4).forEach { dec ->
                                        FilterChip(
                                            selected = numberDecimals == dec,
                                            onClick = { numberDecimals = dec },
                                            label = { Text(dec.toString()) },
                                            modifier = Modifier.padding(horizontal = 2.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Thousands Separator (1,000)")
                                Switch(
                                    checked = thousandSeparator,
                                    onCheckedChange = { thousandSeparator = it }
                                )
                            }
                        }
                    }
                }

                // Date Settings (Gregorian & Ethiopian Calendar Support)
                if (type == ColumnType.DATE) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Calendar System", fontWeight = FontWeight.Bold)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = calendarType == CalendarType.GREGORIAN,
                                    onClick = { calendarType = CalendarType.GREGORIAN },
                                    label = { Text("Gregorian") }
                                )
                                FilterChip(
                                    selected = calendarType == CalendarType.ETHIOPIAN,
                                    onClick = { calendarType = CalendarType.ETHIOPIAN },
                                    label = { Text("Ethiopian (የኢትዮጵያ)") }
                                )
                            }

                            Text("Date Format", style = MaterialTheme.typography.labelSmall)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("YYYY-MM-DD", "DD/MM/YYYY", "Month DD, YYYY").forEach { fmt ->
                                    FilterChip(
                                        selected = dateFormat == fmt,
                                        onClick = { dateFormat = fmt },
                                        label = { Text(fmt, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Formula Settings
                if (type == ColumnType.FORMULA) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Formula Expression", fontWeight = FontWeight.Bold)
                            Text(
                                text = "Reference other columns in brackets e.g. [Price] * [Qty]",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = formula,
                                onValueChange = { formula = it },
                                placeholder = { Text("e.g. [Price] * [Qty] * 1.15") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("formula_input"),
                                shape = RoundedCornerShape(10.dp)
                            )

                            // Quick Reference Insert Chips
                            Text("Quick Insert Column Reference:", style = MaterialTheme.typography.labelSmall)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                existingColumns.filter { it.id != initialColumn.id }.forEach { col ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.clickable {
                                            formula += "[${col.name}]"
                                        }
                                    ) {
                                        Text(
                                            text = "[${col.name}]",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                listOf("+", "-", "*", "/", "(", ")").forEach { op ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.clickable { formula += " $op " }
                                    ) {
                                        Text(
                                            text = op,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Selectable / Dropdown Options Settings
                if (type == ColumnType.SELECTABLE) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Dropdown Options", fontWeight = FontWeight.Bold)

                            // Options List
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { opt ->
                                    val optColor = try {
                                        Color(android.graphics.Color.parseColor(opt.colorHex))
                                    } catch (e: Exception) {
                                        MaterialTheme.colorScheme.primary
                                    }
                                    Surface(
                                        color = optColor.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(20.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, optColor)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = opt.label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = optColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove",
                                                tint = optColor,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable {
                                                        options = options.filter { it.id != opt.id }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }

                            // Add New Option
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newOptionLabel,
                                    onValueChange = { newOptionLabel = it },
                                    placeholder = { Text("New Option Label") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (newOptionLabel.isNotBlank()) {
                                            val newOpt = SelectableOption(
                                                id = "opt_${UUID.randomUUID().toString().take(6)}",
                                                label = newOptionLabel.trim(),
                                                colorHex = newOptionColor
                                            )
                                            options = options + newOpt
                                            newOptionLabel = ""
                                        }
                                    },
                                    enabled = newOptionLabel.isNotBlank()
                                ) {
                                    Icon(Icons.Default.Add, "Add option", tint = MaterialTheme.colorScheme.primary)
                                }
                            }

                            ColorPickerRow(
                                selectedColorHex = newOptionColor,
                                onColorSelected = { newOptionColor = it }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(previewColumn)
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_column_properties_button")
            ) {
                Text(if (isNew) "Add Column" else "Save Properties")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
