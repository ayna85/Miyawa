package com.example.ui.table

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowLeft
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.RecordItem
import com.example.model.TableItem
import com.example.ui.ColumnFilter
import com.example.ui.MiyawaViewModel
import com.example.ui.components.SyncStatusChip
import com.example.utils.EthiopianCalendarHelper
import com.example.utils.FormulaEvaluator
import com.example.utils.NumberFormatter
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpreadsheetScreen(
    viewModel: MiyawaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val table by viewModel.currentTable.collectAsState()
    val records by viewModel.currentRecords.collectAsState()
    val deletedRecords by viewModel.currentDeletedRecords.collectAsState()
    val trashedTables by viewModel.trashedTables.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val tableSearchQuery by viewModel.tableSearchQuery.collectAsState()
    val sortColumnId by viewModel.tableSortColumnId.collectAsState()
    val sortAscending by viewModel.tableSortAscending.collectAsState()
    val activeFilter by viewModel.activeFilter.collectAsState()

    var isSearchVisible by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    val quickAddSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showColumnPropsDialog by remember { mutableStateOf<ColumnDef?>(null) }
    var isAddingNewColumn by remember { mutableStateOf(false) }
    var columnForSummaryDialog by remember { mutableStateOf<ColumnDef?>(null) }
    var activeEditingCell by remember { mutableStateOf<Pair<RecordItem, ColumnDef>?>(null) }
    var columnToDelete by remember { mutableStateOf<ColumnDef?>(null) }
    var recordToDelete by remember { mutableStateOf<RecordItem?>(null) }
    var showTableActionMenu by remember { mutableStateOf(false) }

    val currentTableItem = table ?: return
    val isDarkTheme = isSystemInDarkTheme()
    val themeColors = TableThemeHelper.getThemeColors(currentTableItem.rowTheme, isDarkTheme)

    val hasRecoverableItems = deletedRecords.isNotEmpty() || currentTableItem.deletedColumns.isNotEmpty() || trashedTables.isNotEmpty()

    BackHandler {
        when {
            isSearchVisible -> {
                viewModel.setTableSearchQuery("")
                isSearchVisible = false
            }
            showQuickAddSheet -> showQuickAddSheet = false
            showAppearanceDialog -> showAppearanceDialog = false
            showRecoveryDialog -> showRecoveryDialog = false
            showFilterDialog -> showFilterDialog = false
            showExportDialog -> showExportDialog = false
            showColumnPropsDialog != null -> showColumnPropsDialog = null
            columnForSummaryDialog != null -> columnForSummaryDialog = null
            isAddingNewColumn -> isAddingNewColumn = false
            activeEditingCell != null -> activeEditingCell = null
            columnToDelete != null -> columnToDelete = null
            recordToDelete != null -> recordToDelete = null
            showTableActionMenu -> showTableActionMenu = false
            else -> viewModel.closeTable()
        }
    }

    val tableColor = try {
        Color(android.graphics.Color.parseColor(currentTableItem.colorHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    val horizontalScrollState = rememberScrollState()

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = { viewModel.closeTable() },
                            modifier = Modifier.testTag("table_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to Tables")
                        }
                    },
                    title = {
                        if (isSearchVisible) {
                            OutlinedTextField(
                                value = tableSearchQuery,
                                onValueChange = { viewModel.setTableSearchQuery(it) },
                                placeholder = { Text("Search records in table...") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        viewModel.setTableSearchQuery("")
                                        isSearchVisible = false
                                    }) {
                                        Icon(Icons.Default.Close, "Close search")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("table_search_input"),
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(tableColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TableChart,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = currentTableItem.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${records.size} rows · ${currentTableItem.columns.size} cols · ${currentTableItem.rowTheme}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (!isSearchVisible) {
                            IconButton(onClick = { isSearchVisible = true }) {
                                Icon(Icons.Default.Search, "Search table")
                            }

                            // Theme & Appearance Button
                            IconButton(
                                onClick = { showAppearanceDialog = true },
                                modifier = Modifier.testTag("table_appearance_button")
                            ) {
                                Icon(Icons.Default.Palette, "Theme & Appearance")
                            }

                            // Data Recovery & Restore Button (with badge if trash has data)
                            IconButton(
                                onClick = { showRecoveryDialog = true },
                                modifier = Modifier.testTag("table_recovery_button")
                            ) {
                                if (hasRecoverableItems) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text("${deletedRecords.size + currentTableItem.deletedColumns.size}")
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Restore, "Data Recovery")
                                    }
                                } else {
                                    Icon(Icons.Default.Restore, "Data Recovery")
                                }
                            }

                            // Filter Button
                            IconButton(
                                onClick = { showFilterDialog = true },
                                modifier = Modifier.testTag("table_filter_button")
                            ) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = "Filter",
                                        tint = if (activeFilter != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (activeFilter != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                                .align(Alignment.TopEnd)
                                        )
                                    }
                                }
                            }

                            // Table Actions Menu
                            Box {
                                IconButton(onClick = { showTableActionMenu = true }) {
                                    Icon(Icons.Default.MoreVert, "More actions")
                                }
                                DropdownMenu(
                                    expanded = showTableActionMenu,
                                    onDismissRequest = { showTableActionMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Add & Presets Menu") },
                                        leadingIcon = { Icon(Icons.Default.Add, null) },
                                        onClick = {
                                            showTableActionMenu = false
                                            showQuickAddSheet = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Theme & Layout Settings") },
                                        leadingIcon = { Icon(Icons.Default.Palette, null) },
                                        onClick = {
                                            showTableActionMenu = false
                                            showAppearanceDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Restore Deleted Data & Trash") },
                                        leadingIcon = { Icon(Icons.Default.Restore, null) },
                                        onClick = {
                                            showTableActionMenu = false
                                            showRecoveryDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Export as CSV") },
                                        leadingIcon = { Icon(Icons.Default.Download, null) },
                                        onClick = {
                                            showTableActionMenu = false
                                            showExportDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Duplicate Table") },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                        onClick = {
                                            showTableActionMenu = false
                                            viewModel.duplicateTable(currentTableItem.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                        onClick = {
                                            showTableActionMenu = false
                                            viewModel.moveToTrash(currentTableItem.id)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Quick Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SyncStatusChip(
                            syncStatus = syncStatus,
                            onSyncClick = { viewModel.triggerManualSync() }
                        )

                        if (activeFilter != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.clickable { showFilterDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val colName = currentTableItem.columns.find { it.id == activeFilter!!.columnId }?.name ?: "Col"
                                    Text(
                                        text = "Filtered: $colName ${activeFilter!!.operator} \"${activeFilter!!.value}\"",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { viewModel.setFilter(null) }
                                    )
                                }
                            }
                        }
                    }

                    // Top Quick Action Buttons: '+ Quick Add', '+ Row', '+ Col'
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { showQuickAddSheet = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("quick_add_menu_button")
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Menu", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.addRecord() },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_row_button")
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Row", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!currentTableItem.hideAddRowButton) {
                FloatingActionButton(
                    onClick = { viewModel.addRecord() },
                    containerColor = themeColors.accentColor,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("fab_add_record")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, "Add Row")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Row", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // SPREADSHEET TABLE GRID CONTAINER
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScrollState)
                ) {
                    Column {
                        // HEADER ROW
                        Row(
                            modifier = Modifier
                                .background(themeColors.headerBackground)
                                .border(width = 1.dp, color = themeColors.borderColor)
                        ) {
                            // Frozen Index Column Header
                            Box(
                                modifier = Modifier
                                    .width(54.dp)
                                    .height(44.dp)
                                    .border(0.5.dp, themeColors.borderColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.headerTextColor
                                )
                            }

                            // Dynamic Column Headers
                            currentTableItem.columns.forEachIndexed { colIndex, col ->
                                ColumnHeaderCell(
                                    column = col,
                                    isSorted = (sortColumnId == col.id),
                                    sortAscending = sortAscending,
                                    canMoveLeft = colIndex > 0,
                                    canMoveRight = colIndex < currentTableItem.columns.size - 1,
                                    headerTextColor = themeColors.headerTextColor,
                                    headerBorderColor = themeColors.borderColor,
                                    onSort = { viewModel.sortByColumn(col.id) },
                                    onEditProperties = {
                                        isAddingNewColumn = false
                                        showColumnPropsDialog = col
                                    },
                                    onMoveLeft = { viewModel.reorderColumns(colIndex, colIndex - 1) },
                                    onMoveRight = { viewModel.reorderColumns(colIndex, colIndex + 1) },
                                    onDelete = { columnToDelete = col }
                                )
                            }

                            // Add Column End Header Button
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(44.dp)
                                    .border(0.5.dp, themeColors.borderColor)
                                    .clickable {
                                        isAddingNewColumn = true
                                        showColumnPropsDialog = ColumnDef(
                                            id = "col_${UUID.randomUUID().toString().take(6)}",
                                            name = "New Column",
                                            type = ColumnType.TEXT
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Column",
                                    tint = themeColors.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // RECORDS ROWS (LazyColumn)
                        if (records.isEmpty()) {
                            // Empty Records State in Table
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "No records in this table",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap '+ Add Row' or open 'Add Menu' to start entering records.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(onClick = { viewModel.addRecord() }) {
                                        Icon(Icons.Default.Add, null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add First Row")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                itemsIndexed(records, key = { _, rec -> rec.id }) { index, record ->
                                    val rowBg = if (index % 2 == 0) themeColors.rowBackgroundPrimary else themeColors.rowBackgroundAlternate
                                    DataRowItem(
                                        rowIndex = index + 1,
                                        record = record,
                                        columns = currentTableItem.columns,
                                        rowHeightDp = currentTableItem.rowHeightDp,
                                        rowBackgroundColor = rowBg,
                                        rowBorderColor = themeColors.borderColor,
                                        onCellClick = { col ->
                                            activeEditingCell = record to col
                                        },
                                        onCheckboxToggle = { col, currentVal ->
                                            val newVal = if (currentVal.equals("true", ignoreCase = true)) "false" else "true"
                                            viewModel.updateCell(record.id, col.id, newVal)
                                        },
                                        onDuplicateRow = { viewModel.duplicateRecord(record.id) },
                                        onDeleteRow = { recordToDelete = record }
                                    )
                                }
                            }
                        }

                        // BOTTOM STICKY SUMMARY / CALCULATION ROW ("Last Row Down")
                        if (currentTableItem.showFooterSummary) {
                            TableSummaryFooterRow(
                                table = currentTableItem,
                                records = records,
                                themeColors = themeColors,
                                onSummaryClick = { col ->
                                    columnForSummaryDialog = col
                                },
                                onCalculateSummary = { col ->
                                    viewModel.calculateColumnSummary(col, records, currentTableItem.columns)
                                }
                            )
                        }
                    }
                }

                // Global Stats Indicator Bar
                SpreadsheetStatsBar(
                    columns = currentTableItem.columns,
                    records = records,
                    themeColors = themeColors
                )
            }
        }
    }

    // Quick Add Bottom Sheet
    if (showQuickAddSheet) {
        QuickAddBottomSheet(
            sheetState = quickAddSheetState,
            onDismiss = { showQuickAddSheet = false },
            onAddRow = { viewModel.addRecord() },
            onAddCustomColumn = {
                isAddingNewColumn = true
                showColumnPropsDialog = ColumnDef(
                    id = "col_${UUID.randomUUID().toString().take(6)}",
                    name = "New Column",
                    type = ColumnType.TEXT
                )
            },
            onAddPresetColumn = { presetCol ->
                viewModel.addColumn(presetCol)
                Toast.makeText(context, "Added column '${presetCol.name}'", Toast.LENGTH_SHORT).show()
            },
            onOpenAppearance = { showAppearanceDialog = true },
            onOpenRecovery = { showRecoveryDialog = true },
            onOpenImport = { showExportDialog = true }
        )
    }

    // Table Appearance Dialog (Row Size, Themes, Hide Row Button, Summary Row)
    if (showAppearanceDialog) {
        TableAppearanceDialog(
            table = currentTableItem,
            onDismiss = { showAppearanceDialog = false },
            onSave = { rowHeight, theme, hideButton, showSummary, summaryMethod ->
                viewModel.updateTableAppearance(
                    tableId = currentTableItem.id,
                    rowHeightDp = rowHeight,
                    rowTheme = theme,
                    hideAddRowButton = hideButton,
                    showFooterSummary = showSummary,
                    summaryMethod = summaryMethod
                )
                showAppearanceDialog = false
                Toast.makeText(context, "Appearance updated successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Data Recovery & Restore Dialog
    if (showRecoveryDialog) {
        DataRecoveryDialog(
            table = currentTableItem,
            deletedRecords = deletedRecords,
            trashedTables = trashedTables,
            onDismiss = { showRecoveryDialog = false },
            onRestoreColumn = { colId ->
                viewModel.restoreDeletedColumn(currentTableItem.id, colId)
                Toast.makeText(context, "Column and all cell data restored!", Toast.LENGTH_SHORT).show()
            },
            onClearColumnHistory = {
                viewModel.clearDeletedColumnsHistory(currentTableItem.id)
            },
            onRestoreRecord = { recId ->
                viewModel.restoreRecord(recId)
                Toast.makeText(context, "Row restored!", Toast.LENGTH_SHORT).show()
            },
            onRestoreAllRecords = {
                viewModel.restoreAllRecords()
                Toast.makeText(context, "All rows restored!", Toast.LENGTH_SHORT).show()
            },
            onEmptyRecordTrash = {
                viewModel.emptyRecordTrash()
                Toast.makeText(context, "Trash emptied", Toast.LENGTH_SHORT).show()
            },
            onRestoreTable = { tblId ->
                viewModel.restoreFromTrash(tblId)
                Toast.makeText(context, "Table restored!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Column Summary Method Chooser Dialog
    if (columnForSummaryDialog != null) {
        val col = columnForSummaryDialog!!
        ColumnSummaryMethodDialog(
            column = col,
            currentGlobalMethod = currentTableItem.summaryMethod,
            onDismiss = { columnForSummaryDialog = null },
            onSelectMethod = { newMethod ->
                viewModel.updateColumn(col.copy(aggregationType = newMethod))
            }
        )
    }

    // Column Properties Dialog (for Add or Edit)
    if (showColumnPropsDialog != null) {
        val col = showColumnPropsDialog!!
        ColumnPropertiesDialog(
            initialColumn = col,
            existingColumns = currentTableItem.columns,
            isNew = isAddingNewColumn,
            onDismiss = { showColumnPropsDialog = null },
            onSave = { updatedCol ->
                if (isAddingNewColumn) {
                    viewModel.addColumn(updatedCol)
                } else {
                    viewModel.updateColumn(updatedCol)
                }
                showColumnPropsDialog = null
            }
        )
    }

    // Cell Editor Dialog
    if (activeEditingCell != null) {
        val (rec, col) = activeEditingCell!!
        val currentVal = rec.values[col.id] ?: ""
        CellEditorDialog(
            column = col,
            currentValue = currentVal,
            onDismiss = { activeEditingCell = null },
            onSave = { newVal ->
                viewModel.updateCell(rec.id, col.id, newVal)
                activeEditingCell = null
            }
        )
    }

    // Filter Dialog
    if (showFilterDialog) {
        FilterDialog(
            columns = currentTableItem.columns,
            currentFilter = activeFilter,
            onDismiss = { showFilterDialog = false },
            onApplyFilter = { filter ->
                viewModel.setFilter(filter)
                showFilterDialog = false
            }
        )
    }

    // Confirm Delete Column Dialog (With Safe Recovery option)
    if (columnToDelete != null) {
        val col = columnToDelete!!
        AlertDialog(
            onDismissRequest = { columnToDelete = null },
            title = { Text("Delete Column '${col.name}'?") },
            text = {
                Text("Deleting will remove the column from the active table, but all cell data will be preserved in Recovery and can be restored at any time.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteColumnWithRecovery(currentTableItem.id, col.id)
                        columnToDelete = null
                        Toast.makeText(context, "Column deleted (Recoverable from Recovery Center)", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Column")
                }
            },
            dismissButton = {
                TextButton(onClick = { columnToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirm Delete Row Dialog (Soft-delete to Trash)
    if (recordToDelete != null) {
        val rec = recordToDelete!!
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Delete Row?") },
            text = { Text("This row will be moved to the Table Trash and can be restored at any time.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.softDeleteRecord(rec.id)
                        recordToDelete = null
                        Toast.makeText(context, "Row moved to Trash (Recoverable)", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Move to Trash")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Export CSV Dialog
    if (showExportDialog) {
        val csvData = viewModel.exportCurrentTableAsCsv()
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Table as CSV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "You can copy the CSV content or share it directly:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        Text(
                            text = csvData,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Miyawa Table CSV", csvData)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy CSV")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun ColumnHeaderCell(
    column: ColumnDef,
    isSorted: Boolean,
    sortAscending: Boolean,
    canMoveLeft: Boolean,
    canMoveRight: Boolean,
    headerTextColor: Color,
    headerBorderColor: Color,
    onSort: () -> Unit,
    onEditProperties: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    val colBg = column.bgColorHex?.let {
        try { Color(android.graphics.Color.parseColor(it)).copy(alpha = 0.2f) } catch (e: Exception) { null }
    }

    Box(
        modifier = modifier
            .width(column.widthDp.dp)
            .height(44.dp)
            .then(if (colBg != null) Modifier.background(colBg) else Modifier)
            .border(0.5.dp, headerBorderColor)
            .clickable { isMenuOpen = true }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when (column.type) {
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
                    tint = headerTextColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = column.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = headerTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isSorted) {
                Icon(
                    imageVector = if (sortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = "Sorted",
                    tint = headerTextColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Column Dropdown Menu
        DropdownMenu(
            expanded = isMenuOpen,
            onDismissRequest = { isMenuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text("Column Properties & Size") },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                onClick = {
                    isMenuOpen = false
                    onEditProperties()
                }
            )
            DropdownMenuItem(
                text = { Text(if (isSorted && sortAscending) "Sort Descending" else "Sort Ascending") },
                leadingIcon = { Icon(Icons.Default.Sort, null) },
                onClick = {
                    isMenuOpen = false
                    onSort()
                }
            )
            if (canMoveLeft) {
                DropdownMenuItem(
                    text = { Text("Move Left") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowLeft, null) },
                    onClick = {
                        isMenuOpen = false
                        onMoveLeft()
                    }
                )
            }
            if (canMoveRight) {
                DropdownMenuItem(
                    text = { Text("Move Right") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowRight, null) },
                    onClick = {
                        isMenuOpen = false
                        onMoveRight()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("Delete Column (Recoverable)", color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                onClick = {
                    isMenuOpen = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
fun DataRowItem(
    rowIndex: Int,
    record: RecordItem,
    columns: List<ColumnDef>,
    rowHeightDp: Int,
    rowBackgroundColor: Color,
    rowBorderColor: Color,
    onCellClick: (ColumnDef) -> Unit,
    onCheckboxToggle: (ColumnDef, String) -> Unit,
    onDuplicateRow: () -> Unit,
    onDeleteRow: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRowMenuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBackgroundColor)
            .border(0.5.dp, rowBorderColor)
    ) {
        // Frozen Row Index # with Action Menu
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(rowHeightDp.dp)
                .border(0.5.dp, rowBorderColor)
                .clickable { isRowMenuOpen = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rowIndex.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            DropdownMenu(
                expanded = isRowMenuOpen,
                onDismissRequest = { isRowMenuOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Duplicate Row") },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                    onClick = {
                        isRowMenuOpen = false
                        onDuplicateRow()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Row (Move to Trash)", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                    onClick = {
                        isRowMenuOpen = false
                        onDeleteRow()
                    }
                )
            }
        }

        // Data Cells
        columns.forEach { col ->
            val rawVal = record.values[col.id] ?: ""
            DataCell(
                column = col,
                rawValue = rawVal,
                rowHeightDp = rowHeightDp,
                cellBorderColor = rowBorderColor,
                allRowValues = record.values,
                allColumns = columns,
                onClick = { onCellClick(col) },
                onCheckboxToggle = { onCheckboxToggle(col, rawVal) }
            )
        }

        // End Spacing Cell
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(rowHeightDp.dp)
                .border(0.5.dp, rowBorderColor)
        )
    }
}

@Composable
fun DataCell(
    column: ColumnDef,
    rawValue: String,
    rowHeightDp: Int,
    cellBorderColor: Color,
    allRowValues: Map<String, String>,
    allColumns: List<ColumnDef>,
    onClick: () -> Unit,
    onCheckboxToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cellBgColor = column.bgColorHex?.let {
        try { Color(android.graphics.Color.parseColor(it)).copy(alpha = 0.12f) } catch (e: Exception) { null }
    } ?: Color.Transparent

    val cellTextColor = column.textColorHex?.let {
        try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { null }
    } ?: MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .width(column.widthDp.dp)
            .height(rowHeightDp.dp)
            .background(cellBgColor)
            .border(0.5.dp, cellBorderColor.copy(alpha = 0.5f))
            .clickable {
                if (column.type == ColumnType.CHECKBOX) {
                    onCheckboxToggle()
                } else {
                    onClick()
                }
            }
            .padding(horizontal = 8.dp),
        contentAlignment = when (column.textAlign) {
            com.example.model.TextAlign.LEFT -> Alignment.CenterStart
            com.example.model.TextAlign.CENTER -> Alignment.Center
            com.example.model.TextAlign.RIGHT -> Alignment.CenterEnd
        }
    ) {
        when (column.type) {
            ColumnType.TEXT -> {
                Text(
                    text = rawValue,
                    color = cellTextColor,
                    fontWeight = if (column.isBold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (column.isItalic) FontStyle.Italic else FontStyle.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ColumnType.NUMBER, ColumnType.AMOUNT -> {
                val formatted = NumberFormatter.formatNumber(rawValue, column)
                Text(
                    text = formatted,
                    color = cellTextColor,
                    fontWeight = if (column.isBold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (column.isItalic) FontStyle.Italic else FontStyle.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                )
            }
            ColumnType.DATE -> {
                Text(
                    text = rawValue,
                    color = cellTextColor,
                    fontWeight = if (column.isBold) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                )
            }
            ColumnType.IMAGE -> {
                if (rawValue.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(rawValue)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "No Image",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            ColumnType.FORMULA -> {
                val evaluated = FormulaEvaluator.evaluate(column.formula, allRowValues, allColumns)
                val formatted = NumberFormatter.formatNumber(evaluated, column)
                Text(
                    text = formatted,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1
                )
            }
            ColumnType.SELECTABLE -> {
                if (rawValue.isNotBlank()) {
                    val opt = column.options.find { it.label == rawValue }
                    val tagColor = opt?.let {
                        try { Color(android.graphics.Color.parseColor(it.colorHex)) } catch (e: Exception) { null }
                    } ?: MaterialTheme.colorScheme.primary

                    Surface(
                        color = tagColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, tagColor)
                    ) {
                        Text(
                            text = rawValue,
                            color = tagColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            ColumnType.CHECKBOX -> {
                val isChecked = rawValue.equals("true", ignoreCase = true) || rawValue == "1"
                Icon(
                    imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = if (isChecked) "Checked" else "Unchecked",
                    tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Sticky Bottom Summary / Calculation Row (Last Row Down)
 * Directly displays calculation result per column with active aggregation method badge
 */
@Composable
fun TableSummaryFooterRow(
    table: TableItem,
    records: List<RecordItem>,
    themeColors: TableThemeColors,
    onSummaryClick: (ColumnDef) -> Unit,
    onCalculateSummary: (ColumnDef) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(themeColors.summaryBackground)
            .border(1.5.dp, themeColors.borderColor)
    ) {
        // Frozen Summary Title Cell
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(44.dp)
                .border(0.5.dp, themeColors.borderColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "∑",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = themeColors.summaryTextColor
            )
        }

        // Summary result for each column
        table.columns.forEach { col ->
            val summaryResult = onCalculateSummary(col)
            val effectiveMethod = col.aggregationType ?: table.summaryMethod

            Box(
                modifier = Modifier
                    .width(col.widthDp.dp)
                    .height(44.dp)
                    .border(0.5.dp, themeColors.borderColor)
                    .clickable { onSummaryClick(col) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (summaryResult.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = summaryResult,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.summaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = themeColors.accentColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = effectiveMethod.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.summaryTextColor,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.bodySmall,
                        color = themeColors.summaryTextColor.copy(alpha = 0.4f)
                    )
                }
            }
        }

        // End Spacing Box
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(44.dp)
                .border(0.5.dp, themeColors.borderColor)
        )
    }
}

@Composable
fun SpreadsheetStatsBar(
    columns: List<ColumnDef>,
    records: List<RecordItem>,
    themeColors: TableThemeColors,
    modifier: Modifier = Modifier
) {
    val numericCols = columns.filter {
        it.type == ColumnType.NUMBER || it.type == ColumnType.AMOUNT || it.type == ColumnType.FORMULA
    }

    Surface(
        color = themeColors.headerBackground,
        tonalElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, themeColors.borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total: ${records.size} rows · ${columns.size} cols",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = themeColors.headerTextColor
            )

            if (numericCols.isNotEmpty() && records.isNotEmpty()) {
                val firstNumCol = numericCols.first()
                val sum = records.sumOf { rec ->
                    val rawVal = if (firstNumCol.type == ColumnType.FORMULA) {
                        FormulaEvaluator.evaluate(firstNumCol.formula, rec.values, columns)
                    } else {
                        rec.values[firstNumCol.id] ?: ""
                    }
                    rawVal.replace(Regex("[^0-9.-]"), "").toDoubleOrNull() ?: 0.0
                }
                val avg = sum / records.size

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Sum (${firstNumCol.name}): ${NumberFormatter.formatNumber(sum.toString(), firstNumCol)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = themeColors.accentColor
                    )
                    Text(
                        text = "Avg: ${NumberFormatter.formatNumber(avg.toString(), firstNumCol)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = themeColors.headerTextColor.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
