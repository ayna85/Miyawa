package com.example.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.CalendarType
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.ui.components.EthiopianDatePickerDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CellEditorDialog(
    column: ColumnDef,
    currentValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember { mutableStateOf(currentValue) }
    var showEthiopianPicker by remember { mutableStateOf(false) }
    var showGregorianPicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Edit ${column.name}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = column.type.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (column.type) {
                    ColumnType.TEXT -> {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it },
                            label = { Text(column.name) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cell_text_input"),
                            minLines = 1,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    ColumnType.NUMBER -> {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it },
                            label = { Text("Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cell_number_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    ColumnType.AMOUNT -> {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it },
                            label = { Text("Amount (${column.currencySymbol})") },
                            leadingIcon = { Text(column.currencySymbol, fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cell_amount_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    ColumnType.DATE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = value,
                                onValueChange = { value = it },
                                label = { Text("Date (${column.dateFormat})") },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            if (column.calendarType == CalendarType.ETHIOPIAN) {
                                                showEthiopianPicker = true
                                            } else {
                                                showGregorianPicker = true
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, "Pick date")
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (column.calendarType == CalendarType.ETHIOPIAN) {
                                            showEthiopianPicker = true
                                        } else {
                                            showGregorianPicker = true
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (column.calendarType == CalendarType.ETHIOPIAN) "Ethiopian Calendar" else "Pick Date"
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                        value = sdf.format(Date())
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Today")
                                }
                            }
                        }
                    }
                    ColumnType.IMAGE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = value,
                                onValueChange = { value = it },
                                label = { Text("Image URL") },
                                placeholder = { Text("https://example.com/image.jpg") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cell_image_url_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            if (value.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(value)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Image preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    ColumnType.SELECTABLE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Select an option:", style = MaterialTheme.typography.labelMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                column.options.forEach { opt ->
                                    val isSelected = (value == opt.label)
                                    val optColor = try {
                                        Color(android.graphics.Color.parseColor(opt.colorHex))
                                    } catch (e: Exception) {
                                        MaterialTheme.colorScheme.primary
                                    }
                                    Surface(
                                        color = if (isSelected) optColor else optColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(20.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, optColor),
                                        modifier = Modifier.clickable {
                                            value = opt.label
                                        }
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else optColor,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            if (value.isNotBlank()) {
                                TextButton(onClick = { value = "" }) {
                                    Icon(Icons.Default.Clear, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear Selection", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    ColumnType.CHECKBOX -> {
                        val isChecked = value.equals("true", ignoreCase = true) || value == "1"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isChecked) "Checked / True" else "Unchecked / False",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    value = if (checked) "true" else "false"
                                },
                                modifier = Modifier.testTag("cell_checkbox_switch")
                            )
                        }
                    }
                    ColumnType.FORMULA -> {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Formula Column: ${column.formula}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Formula values are automatically calculated from input columns and cannot be manually overridden.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (column.type != ColumnType.FORMULA) {
                Button(
                    onClick = { onSave(value) },
                    modifier = Modifier.testTag("save_cell_button")
                ) {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (column.type == ColumnType.FORMULA) "Close" else "Cancel")
            }
        }
    )

    // Ethiopian Date Picker Modal
    if (showEthiopianPicker) {
        EthiopianDatePickerDialog(
            onDateSelected = { y, m, d, formatted ->
                value = formatted
                showEthiopianPicker = false
            },
            onDismiss = { showEthiopianPicker = false }
        )
    }

    // Gregorian Date Picker Dialog
    if (showGregorianPicker) {
        DatePickerDialog(
            onDismissRequest = { showGregorianPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            value = sdf.format(Date(selectedMillis))
                        }
                        showGregorianPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGregorianPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
