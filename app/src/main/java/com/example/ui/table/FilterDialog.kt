package com.example.ui.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ColumnDef
import com.example.ui.ColumnFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(
    columns: List<ColumnDef>,
    currentFilter: ColumnFilter?,
    onDismiss: () -> Unit,
    onApplyFilter: (ColumnFilter?) -> Unit
) {
    var selectedColumnId by remember {
        mutableStateOf(currentFilter?.columnId ?: columns.firstOrNull()?.id ?: "")
    }
    var selectedOperator by remember {
        mutableStateOf(currentFilter?.operator ?: "CONTAINS")
    }
    var filterValue by remember {
        mutableStateOf(currentFilter?.value ?: "")
    }

    var expandedColMenu by remember { mutableStateOf(false) }
    var expandedOpMenu by remember { mutableStateOf(false) }

    val operators = listOf(
        "CONTAINS" to "Contains",
        "EQUALS" to "Equals",
        "GREATER_THAN" to "Greater than (>)",
        "LESS_THAN" to "Less than (<)",
        "IS_EMPTY" to "Is empty"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterList, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Filter Records", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Column Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedColMenu,
                    onExpandedChange = { expandedColMenu = it }
                ) {
                    val colName = columns.find { it.id == selectedColumnId }?.name ?: "Select Column"
                    OutlinedTextField(
                        value = colName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Filter Column") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedColMenu) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedColMenu,
                        onDismissRequest = { expandedColMenu = false }
                    ) {
                        columns.forEach { col ->
                            DropdownMenuItem(
                                text = { Text(col.name) },
                                onClick = {
                                    selectedColumnId = col.id
                                    expandedColMenu = false
                                }
                            )
                        }
                    }
                }

                // Operator Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedOpMenu,
                    onExpandedChange = { expandedOpMenu = it }
                ) {
                    val opLabel = operators.find { it.first == selectedOperator }?.second ?: "Contains"
                    OutlinedTextField(
                        value = opLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Condition") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOpMenu) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedOpMenu,
                        onDismissRequest = { expandedOpMenu = false }
                    ) {
                        operators.forEach { (opCode, opText) ->
                            DropdownMenuItem(
                                text = { Text(opText) },
                                onClick = {
                                    selectedOperator = opCode
                                    expandedOpMenu = false
                                }
                            )
                        }
                    }
                }

                // Value Text Field
                if (selectedOperator != "IS_EMPTY") {
                    OutlinedTextField(
                        value = filterValue,
                        onValueChange = { filterValue = it },
                        label = { Text("Filter Value") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedColumnId.isNotBlank()) {
                        onApplyFilter(
                            ColumnFilter(
                                columnId = selectedColumnId,
                                operator = selectedOperator,
                                value = filterValue.trim()
                            )
                        )
                    }
                }
            ) {
                Text("Apply Filter")
            }
        },
        dismissButton = {
            Row {
                if (currentFilter != null) {
                    TextButton(onClick = { onApplyFilter(null) }) {
                        Text("Clear Filter", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
