package com.example.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Addchart
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.SelectableOption
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onAddRow: () -> Unit,
    onAddCustomColumn: () -> Unit,
    onAddPresetColumn: (ColumnDef) -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenRecovery: () -> Unit,
    onOpenImport: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Add & Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Primary Quick Actions Row (Add Row / Add Column / Recovery / Theme)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionBigCard(
                    title = "Add Row",
                    subtitle = "Insert record",
                    icon = Icons.Default.ViewStream,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onAddRow()
                    }
                )

                QuickActionBigCard(
                    title = "Add Column",
                    subtitle = "Custom column",
                    icon = Icons.Default.ViewColumn,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onAddCustomColumn()
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionBigCard(
                    title = "Recovery",
                    subtitle = "Restore data",
                    icon = Icons.Default.Restore,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onOpenRecovery()
                    }
                )

                QuickActionBigCard(
                    title = "Theme & Size",
                    subtitle = "Rows & styles",
                    icon = Icons.Default.Palette,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onOpenAppearance()
                    }
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Quick Preset Columns
            Text(
                text = "Quick Add Column Presets",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val presetColumns = listOf(
                PresetColItem("Amount ($)", Icons.Default.AttachMoney, Color(0xFF10B981)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Amount",
                        type = ColumnType.AMOUNT,
                        currencySymbol = "$",
                        widthDp = 130
                    )
                },
                PresetColItem("Date & Time", Icons.Default.CalendarMonth, Color(0xFF3B82F6)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Date",
                        type = ColumnType.DATE,
                        widthDp = 130
                    )
                },
                PresetColItem("Status Tag", Icons.Default.ListAlt, Color(0xFF8B5CF6)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Status",
                        type = ColumnType.SELECTABLE,
                        widthDp = 140,
                        options = listOf(
                            SelectableOption("opt_1", "Pending", "#F59E0B"),
                            SelectableOption("opt_2", "In Progress", "#3B82F6"),
                            SelectableOption("opt_3", "Completed", "#10B981")
                        )
                    )
                },
                PresetColItem("Done Check", Icons.Default.CheckCircle, Color(0xFF059669)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Done",
                        type = ColumnType.CHECKBOX,
                        widthDp = 90
                    )
                },
                PresetColItem("Formula (Sum)", Icons.Default.Calculate, Color(0xFFEA580C)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Total",
                        type = ColumnType.FORMULA,
                        widthDp = 130
                    )
                },
                PresetColItem("Number / Qty", Icons.Default.Numbers, Color(0xFF0284C7)) {
                    ColumnDef(
                        id = "col_${UUID.randomUUID().toString().take(6)}",
                        name = "Quantity",
                        type = ColumnType.NUMBER,
                        widthDp = 110
                    )
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetColumns.take(3).forEach { item ->
                    PresetColChip(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onAddPresetColumn(item.createCol())
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetColumns.drop(3).forEach { item ->
                    PresetColChip(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onAddPresetColumn(item.createCol())
                        }
                    )
                }
            }

            // CSV Import
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onOpenImport()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Import CSV / Data File", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Load external data directly into this table", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private data class PresetColItem(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val createCol: () -> ColumnDef
)

@Composable
private fun QuickActionBigCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PresetColChip(
    item: PresetColItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = item.color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, item.color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(item.icon, null, tint = item.color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = item.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = item.color,
                maxLines = 1
            )
        }
    }
}
