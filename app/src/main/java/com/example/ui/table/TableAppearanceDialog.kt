package com.example.ui.table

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TableItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TableAppearanceDialog(
    table: TableItem,
    onDismiss: () -> Unit,
    onSave: (rowHeightDp: Int, rowTheme: String, hideAddRowButton: Boolean, showFooterSummary: Boolean, summaryMethod: String) -> Unit
) {
    var rowHeight by remember { mutableFloatStateOf(table.rowHeightDp.toFloat()) }
    var rowTheme by remember { mutableStateOf(table.rowTheme) }
    var hideAddRowButton by remember { mutableStateOf(table.hideAddRowButton) }
    var showFooterSummary by remember { mutableStateOf(table.showFooterSummary) }
    var summaryMethod by remember { mutableStateOf(table.summaryMethod) }

    val themes = listOf(
        "DEFAULT" to "Classic Slate" to Color(0xFF64748B),
        "ZEBRA" to "Zebra Stripes" to Color(0xFF0284C7),
        "MINT" to "Mint Fresh" to Color(0xFF059669),
        "AZURE" to "Azure Blue" to Color(0xFF2563EB),
        "CREAM" to "Warm Latte" to Color(0xFFD97706),
        "LAVENDER" to "Lavender" to Color(0xFF9333EA),
        "SUNSET" to "Sunset Coral" to Color(0xFFEA580C),
        "SLATE" to "Graphite" to Color(0xFF334155),
        "HIGH_CONTRAST" to "High Contrast" to Color(0xFF171717)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Table Appearance & Layout", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Row Size / Height Setting
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Row Size (Height)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${rowHeight.toInt()} dp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    // Row size quick presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Compact (36)" to 36f,
                            "Standard (48)" to 48f,
                            "Comfort (60)" to 60f,
                            "Spacious (76)" to 76f
                        ).forEach { (label, h) ->
                            FilterChip(
                                selected = (rowHeight.toInt() in (h.toInt() - 5)..(h.toInt() + 5)),
                                onClick = { rowHeight = h },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Slider(
                        value = rowHeight,
                        onValueChange = { rowHeight = it },
                        valueRange = 32f..90f
                    )
                }

                // 2. Table & Row Theme Color Choice
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Column & Row Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        themes.forEach { (pair, col) ->
                            val (key, label) = pair
                            val isSelected = rowTheme.equals(key, ignoreCase = true)
                            Surface(
                                color = if (isSelected) col.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) col else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clickable { rowTheme = key }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(col)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) col else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = col,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Add Row Button Visibility
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hide '+ Add Row' Button", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Useful for presentation or read-only spreadsheet view",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = hideAddRowButton,
                            onCheckedChange = { hideAddRowButton = it },
                            modifier = Modifier.testTag("toggle_hide_add_row_button")
                        )
                    }
                }

                // 4. Summary / Results Row (Bottom Down)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bottom Summary Row (Totals)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "Display calculation results on the last bottom row",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = showFooterSummary,
                                onCheckedChange = { showFooterSummary = it },
                                modifier = Modifier.testTag("toggle_footer_summary")
                            )
                        }

                        if (showFooterSummary) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Default Calculation Method:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("SUM" to "Sum (∑)", "AVG" to "Avg (x̄)", "COUNT" to "Count (N)", "MIN" to "Min", "MAX" to "Max").forEach { (method, label) ->
                                        FilterChip(
                                            selected = summaryMethod.equals(method, ignoreCase = true),
                                            onClick = { summaryMethod = method },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        rowHeight.toInt(),
                        rowTheme,
                        hideAddRowButton,
                        showFooterSummary,
                        summaryMethod
                    )
                },
                modifier = Modifier.testTag("save_table_appearance_button")
            ) {
                Text("Apply Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
