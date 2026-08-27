package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.SelectableOption
import com.example.model.TableItem
import com.example.ui.DashboardTab
import com.example.ui.MiyawaViewModel
import com.example.ui.SortBy
import com.example.ui.ViewMode
import com.example.ui.components.ColorPickerRow
import com.example.ui.components.PRESET_COLORS
import com.example.ui.components.SyncStatusChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MiyawaViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val tables by viewModel.displayedTables.collectAsState()
    val activeTab by viewModel.dashboardTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()
    val viewMode by viewModel.viewMode.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    var showCreateTableDialog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var tableToRename by remember { mutableStateOf<TableItem?>(null) }
    var tableToDeletePermanently by remember { mutableStateOf<TableItem?>(null) }

    var isSearchExpanded by remember { mutableStateOf(false) }
    var isSortMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                TopAppBar(
                    title = {
                        if (isSearchExpanded) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text("Search tables or records...") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        viewModel.setSearchQuery("")
                                        isSearchExpanded = false
                                    }) {
                                        Icon(Icons.Default.Close, "Clear")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dashboard_search_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.testTag("dashboard_brand_header")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .shadow(3.dp, RoundedCornerShape(11.dp))
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(Color(0xFF16A34A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.maed_salt_logo_1787730483905),
                                        contentDescription = "MA'ED Salt Logo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "ማዕድ · ",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF16A34A)
                                        )
                                        Text(
                                            text = "MA'ED SALT",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "3A Salt Operator · Hiriya Abdii",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (!isSearchExpanded) {
                            IconButton(onClick = { isSearchExpanded = true }) {
                                Icon(Icons.Default.Search, "Search tables")
                            }

                            // Sort dropdown
                            Box {
                                IconButton(onClick = { isSortMenuExpanded = true }) {
                                    Icon(Icons.Default.Sort, "Sort")
                                }
                                DropdownMenu(
                                    expanded = isSortMenuExpanded,
                                    onDismissRequest = { isSortMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Recently Modified") },
                                        onClick = {
                                            viewModel.setSortBy(SortBy.RECENTLY_MODIFIED)
                                            isSortMenuExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Recently Created") },
                                        onClick = {
                                            viewModel.setSortBy(SortBy.RECENTLY_CREATED)
                                            isSortMenuExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Table Name (A-Z)") },
                                        onClick = {
                                            viewModel.setSortBy(SortBy.NAME)
                                            isSortMenuExpanded = false
                                        }
                                    )
                                }
                            }

                            // Grid / List toggle
                            IconButton(
                                onClick = {
                                    viewModel.setViewMode(
                                        if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = if (viewMode == ViewMode.GRID) Icons.Default.List else Icons.Default.GridView,
                                    contentDescription = "Toggle view"
                                )
                            }

                            // Profile avatar button
                            IconButton(
                                onClick = { showProfileSheet = true },
                                modifier = Modifier.testTag("profile_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val initial = currentUser?.displayName?.firstOrNull()?.toString()
                                        ?: currentUser?.email?.firstOrNull()?.toString()
                                        ?: "M"
                                    Text(
                                        text = initial.uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Sync status bar & quick action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SyncStatusChip(
                        syncStatus = syncStatus,
                        onSyncClick = { viewModel.triggerManualSync() }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { showImportDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.FileUpload,
                                contentDescription = "Import CSV",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import CSV", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Tabs: My Tables / Archived / Trash
                TabRow(
                    selectedTabIndex = activeTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = activeTab == DashboardTab.MY_TABLES,
                        onClick = { viewModel.setDashboardTab(DashboardTab.MY_TABLES) },
                        text = { Text("My Tables", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = activeTab == DashboardTab.ARCHIVED,
                        onClick = { viewModel.setDashboardTab(DashboardTab.ARCHIVED) },
                        text = { Text("Archived", fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = activeTab == DashboardTab.TRASH,
                        onClick = { viewModel.setDashboardTab(DashboardTab.TRASH) },
                        text = { Text("Trash", fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (activeTab == DashboardTab.MY_TABLES) {
                FloatingActionButton(
                    onClick = { showCreateTableDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("create_table_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, "Create Table")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("New Table", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (activeTab == DashboardTab.TRASH && tables.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.emptyTrash() },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DeleteForever, "Empty Trash")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Empty Trash", fontWeight = FontWeight.Bold)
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
            if (tables.isEmpty()) {
                // Empty state
                EmptyDashboardView(
                    tab = activeTab,
                    searchQuery = searchQuery,
                    onCreateTableClick = { showCreateTableDialog = true },
                    onOpenWalkthrough = { viewModel.openWalkthrough() },
                    onCreateSaltTableClick = { createMaedSaltTable(viewModel) }
                )
            } else {
                if (viewMode == ViewMode.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 280.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (activeTab == DashboardTab.MY_TABLES && searchQuery.isBlank()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                MaedHomeHeroBanner(
                                    onOpenWalkthrough = { viewModel.openWalkthrough() },
                                    onCreateSaltTemplate = { createMaedSaltTable(viewModel) }
                                )
                            }
                        }

                        items(tables, key = { it.id }) { table ->
                            TableCard(
                                table = table,
                                activeTab = activeTab,
                                onOpen = { viewModel.openTable(table.id) },
                                onRename = { tableToRename = table },
                                onDuplicate = { viewModel.duplicateTable(table.id) },
                                onToggleArchive = { viewModel.toggleArchiveTable(table.id) },
                                onMoveToTrash = { viewModel.moveToTrash(table.id) },
                                onRestore = { viewModel.restoreFromTrash(table.id) },
                                onDeletePermanently = { tableToDeletePermanently = table }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (activeTab == DashboardTab.MY_TABLES && searchQuery.isBlank()) {
                            item {
                                MaedHomeHeroBanner(
                                    onOpenWalkthrough = { viewModel.openWalkthrough() },
                                    onCreateSaltTemplate = { createMaedSaltTable(viewModel) }
                                )
                            }
                        }

                        items(tables, key = { it.id }) { table ->
                            TableCard(
                                table = table,
                                activeTab = activeTab,
                                onOpen = { viewModel.openTable(table.id) },
                                onRename = { tableToRename = table },
                                onDuplicate = { viewModel.duplicateTable(table.id) },
                                onToggleArchive = { viewModel.toggleArchiveTable(table.id) },
                                onMoveToTrash = { viewModel.moveToTrash(table.id) },
                                onRestore = { viewModel.restoreFromTrash(table.id) },
                                onDeletePermanently = { tableToDeletePermanently = table }
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Table Dialog
    if (showCreateTableDialog) {
        CreateTableDialog(
            onDismiss = { showCreateTableDialog = false },
            onCreate = { name, desc, color, template ->
                viewModel.createNewTable(name, desc, color, template) { tableId ->
                    viewModel.openTable(tableId)
                }
                showCreateTableDialog = false
            }
        )
    }

    // Rename Table Dialog
    if (tableToRename != null) {
        val tbl = tableToRename!!
        RenameTableDialog(
            table = tbl,
            onDismiss = { tableToRename = null },
            onSave = { newName, newDesc, newColor ->
                viewModel.renameTable(tbl.id, newName, newDesc, newColor)
                tableToRename = null
            }
        )
    }

    // Confirm Delete Permanently Dialog
    if (tableToDeletePermanently != null) {
        val tbl = tableToDeletePermanently!!
        AlertDialog(
            onDismissRequest = { tableToDeletePermanently = null },
            title = { Text("Permanently Delete Table?") },
            text = { Text("Are you sure you want to permanently delete '${tbl.name}' and all its records? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteTable(tbl.id)
                        tableToDeletePermanently = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { tableToDeletePermanently = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Import CSV Dialog
    if (showImportDialog) {
        ImportCsvDialog(
            onDismiss = { showImportDialog = false },
            onImport = { name, csvContent ->
                viewModel.importCsv(name, csvContent) { tableId ->
                    viewModel.openTable(tableId)
                }
                showImportDialog = false
            }
        )
    }

    // User Profile Bottom Sheet
    if (showProfileSheet) {
        ProfileBottomSheet(
            currentUser = currentUser,
            syncStatus = syncStatus,
            isDarkTheme = isDarkTheme,
            onDismiss = { showProfileSheet = false },
            onSync = { viewModel.triggerManualSync() },
            onToggleDarkTheme = { viewModel.toggleDarkTheme() },
            onOpenWalkthrough = {
                showProfileSheet = false
                viewModel.openWalkthrough()
            },
            onSignOut = {
                showProfileSheet = false
                viewModel.signOut()
            }
        )
    }
}

@Composable
fun TableCard(
    table: TableItem,
    activeTab: DashboardTab,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleArchive: () -> Unit,
    onMoveToTrash: () -> Unit,
    onRestore: () -> Unit,
    onDeletePermanently: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    val tableColor = try {
        Color(android.graphics.Color.parseColor(table.colorHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    val formattedDate = remember(table.updatedAt) {
        val sdf = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault())
        sdf.format(Date(table.updatedAt))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (activeTab != DashboardTab.TRASH) onOpen()
            }
            .testTag("table_card_${table.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Color Accent Top Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(tableColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tableColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = tableColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = table.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (table.description.isNotBlank()) {
                                Text(
                                    text = table.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Three-dot Action Menu
                    Box {
                        IconButton(onClick = { isMenuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, "Table actions")
                        }
                        DropdownMenu(
                            expanded = isMenuExpanded,
                            onDismissRequest = { isMenuExpanded = false }
                        ) {
                            if (activeTab != DashboardTab.TRASH) {
                                DropdownMenuItem(
                                    text = { Text("Open Spreadsheet") },
                                    leadingIcon = { Icon(Icons.Default.OpenInNew, null) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onOpen()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Rename") },
                                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onRename()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Duplicate") },
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onDuplicate()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (table.isArchived) "Unarchive" else "Archive") },
                                    leadingIcon = { Icon(if (table.isArchived) Icons.Default.Unarchive else Icons.Default.Archive, null) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onToggleArchive()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onMoveToTrash()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Restore") },
                                    leadingIcon = { Icon(Icons.Default.Restore, null) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onRestore()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Permanently", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        isMenuExpanded = false
                                        onDeletePermanently()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Metadata Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${table.columns.size} columns",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Row: Last modified time and action button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Modified $formattedDate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (activeTab != DashboardTab.TRASH) {
                        Button(
                            onClick = onOpen,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Open", style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRestore,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Restore, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Restore", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyDashboardView(
    tab: DashboardTab,
    searchQuery: String,
    onCreateTableClick: () -> Unit,
    onOpenWalkthrough: () -> Unit = {},
    onCreateSaltTableClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        if (tab == DashboardTab.MY_TABLES && searchQuery.isBlank()) {
            MaedHomeHeroBanner(
                onOpenWalkthrough = onOpenWalkthrough,
                onCreateSaltTemplate = onCreateSaltTableClick,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (tab) {
                    DashboardTab.MY_TABLES -> Icons.Default.TableChart
                    DashboardTab.ARCHIVED -> Icons.Default.Archive
                    DashboardTab.TRASH -> Icons.Default.Delete
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (searchQuery.isNotBlank()) {
            Text(
                text = "No tables found",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "No results match \"$searchQuery\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            when (tab) {
                DashboardTab.MY_TABLES -> {
                    Text(
                        text = "Ready for Records",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Create customized spreadsheets or start with the MA'ED Salt production preset.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCreateSaltTableClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddBusiness, null, tint = Color(0xFF16A34A))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Salt Template", fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }

                        Button(
                            onClick = onCreateTableClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("empty_state_create_table_button")
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Blank Table", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                DashboardTab.ARCHIVED -> {
                    Text(
                        text = "No archived tables",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Archived tables will appear here for safe keeping.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DashboardTab.TRASH -> {
                    Text(
                        text = "Trash is empty",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Deleted tables will remain here until permanently removed. You can recover them anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Templates helper for quick setup
data class TableTemplate(
    val title: String,
    val description: String,
    val color: String,
    val columns: List<ColumnDef>
)

val TEMPLATES = listOf(
    TableTemplate(
        title = "Blank Table",
        description = "Start with clean columns",
        color = "#2563EB",
        columns = listOf(
            ColumnDef(id = "col_title", name = "Title", type = ColumnType.TEXT),
            ColumnDef(id = "col_status", name = "Status", type = ColumnType.SELECTABLE, options = listOf(
                SelectableOption("s1", "Pending", "#F59E0B"),
                SelectableOption("s2", "Active", "#3B82F6"),
                SelectableOption("s3", "Completed", "#10B981")
            )),
            ColumnDef(id = "col_date", name = "Date", type = ColumnType.DATE),
            ColumnDef(id = "col_amount", name = "Amount", type = ColumnType.AMOUNT, currencySymbol = "$")
        )
    ),
    TableTemplate(
        title = "Sales & Orders",
        description = "Products, quantities, prices & formulas",
        color = "#0D9488",
        columns = listOf(
            ColumnDef(id = "col_item", name = "Product Name", type = ColumnType.TEXT),
            ColumnDef(id = "col_qty", name = "Quantity", type = ColumnType.NUMBER, numberDecimals = 0),
            ColumnDef(id = "col_unit_price", name = "Unit Price", type = ColumnType.AMOUNT, currencySymbol = "$"),
            ColumnDef(id = "col_total", name = "Total", type = ColumnType.FORMULA, formula = "[Unit Price] * [Quantity]"),
            ColumnDef(id = "col_order_date", name = "Order Date", type = ColumnType.DATE),
            ColumnDef(id = "col_paid", name = "Paid", type = ColumnType.CHECKBOX)
        )
    ),
    TableTemplate(
        title = "Inventory Tracker",
        description = "SKU, in-stock, supplier & reorder",
        color = "#EA580C",
        columns = listOf(
            ColumnDef(id = "col_sku", name = "SKU", type = ColumnType.TEXT),
            ColumnDef(id = "col_item_name", name = "Item Name", type = ColumnType.TEXT),
            ColumnDef(id = "col_stock", name = "In Stock", type = ColumnType.NUMBER, numberDecimals = 0),
            ColumnDef(id = "col_cost", name = "Cost Price", type = ColumnType.AMOUNT, currencySymbol = "$"),
            ColumnDef(id = "col_supplier", name = "Supplier", type = ColumnType.TEXT),
            ColumnDef(id = "col_reorder", name = "Reorder Needed", type = ColumnType.CHECKBOX)
        )
    ),
    TableTemplate(
        title = "Expenses Log",
        description = "Category, receipt date, amount & paid",
        color = "#E11D48",
        columns = listOf(
            ColumnDef(id = "col_desc", name = "Expense Description", type = ColumnType.TEXT),
            ColumnDef(id = "col_category", name = "Category", type = ColumnType.SELECTABLE, options = listOf(
                SelectableOption("c1", "Office", "#3B82F6"),
                SelectableOption("c2", "Travel", "#8B5CF6"),
                SelectableOption("c3", "Food", "#F59E0B"),
                SelectableOption("c4", "Software", "#10B981")
            )),
            ColumnDef(id = "col_exp_date", name = "Date", type = ColumnType.DATE),
            ColumnDef(id = "col_exp_amt", name = "Amount", type = ColumnType.AMOUNT, currencySymbol = "$"),
            ColumnDef(id = "col_receipt", name = "Receipt Image", type = ColumnType.IMAGE)
        )
    )
)

@Composable
fun CreateTableDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, colorHex: String, template: List<ColumnDef>?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#2563EB") }
    var selectedTemplateIndex by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Create New Table", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Table Name *") },
                    placeholder = { Text("e.g. Sales, Customers, Expenses...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_table_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Optional Description") },
                    placeholder = { Text("What is this table used for?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Color Theme",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                ColorPickerRow(
                    selectedColorHex = selectedColor,
                    onColorSelected = { selectedColor = it }
                )

                Text(
                    text = "Starting Template",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TEMPLATES.forEachIndexed { index, template ->
                        val isSelected = (index == selectedTemplateIndex)
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTemplateIndex = index
                                    if (name.isBlank() && index > 0) {
                                        name = template.title
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioIndicator(selected = isSelected)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = template.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = template.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
                    if (name.isNotBlank()) {
                        val templateCols = TEMPLATES.getOrNull(selectedTemplateIndex)?.columns
                        onCreate(name, description, selectedColor, templateCols)
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_create_table_button")
            ) {
                Text("Create Table")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun RadioIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun RenameTableDialog(
    table: TableItem,
    onDismiss: () -> Unit,
    onSave: (newName: String, newDesc: String, newColor: String) -> Unit
) {
    var name by remember { mutableStateOf(table.name) }
    var description by remember { mutableStateOf(table.description) }
    var color by remember { mutableStateOf(table.colorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Table Details") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Table Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Color",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                ColorPickerRow(
                    selectedColorHex = color,
                    onColorSelected = { color = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onSave(name, description, color)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ImportCsvDialog(
    onDismiss: () -> Unit,
    onImport: (name: String, csvContent: String) -> Unit
) {
    var tableName by remember { mutableStateOf("Imported Table") }
    var csvContent by remember {
        mutableStateOf(
            "Item,Category,Price,Quantity,InStock\nLaptop,Electronics,999.99,5,true\nDesk Chair,Furniture,189.50,12,true\nWireless Mouse,Accessories,29.99,35,true"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import CSV Spreadsheet", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Paste comma-separated (CSV) data below. Column names and data types will be automatically inferred.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = tableName,
                    onValueChange = { tableName = it },
                    label = { Text("Table Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = csvContent,
                    onValueChange = { csvContent = it },
                    label = { Text("CSV Content") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (tableName.isNotBlank() && csvContent.isNotBlank()) {
                        onImport(tableName, csvContent)
                    }
                },
                enabled = tableName.isNotBlank() && csvContent.isNotBlank()
            ) {
                Text("Import Table")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomSheet(
    currentUser: com.example.model.UserAccount?,
    syncStatus: com.example.model.SyncStatus,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onSync: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenWalkthrough: () -> Unit,
    onSignOut: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16A34A)),
                    contentAlignment = Alignment.Center
                ) {
                    val initial = currentUser?.displayName?.firstOrNull()?.toString()
                        ?: currentUser?.email?.firstOrNull()?.toString()
                        ?: "H"
                    Text(
                        text = initial.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = currentUser?.displayName?.ifBlank { "Hiriya Abdii" } ?: "Hiriya Abdii",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Miyawa 3A Salt Operator · MA'ED Salt",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF15803D)
                    )
                    Text(
                        text = currentUser?.email ?: "Offline Account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color(0xFF16A34A).copy(alpha = 0.10f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "መልካም ቀን ለሁላችንም",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                        Text(
                            text = "MA'ED Pure Iodized Table Salt Operator Portal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Actions List
            OutlinedButton(
                onClick = onOpenWalkthrough,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayCircleOutline, null, tint = Color(0xFF16A34A))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Replay 3-Slide Intro Tour")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onSync,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sync with Cloud Database")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onToggleDarkTheme,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun MaedHomeHeroBanner(
    onOpenWalkthrough: () -> Unit,
    onCreateSaltTemplate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("maed_home_hero_banner"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ma'ed Salt Logo badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF16A34A)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.maed_salt_logo_1787730483905),
                        contentDescription = "MA'ED Table Salt",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "እንኳን ደህና መጡ ሂሪያ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "· Welcome Hiriya",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "My Product MA'ED · ማዕድ ጨው",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Miyawa 3A Salt Operator · Hiriya Abdii",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF15803D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Prominent Amharic Wish / Blessing Box
            Surface(
                color = Color(0xFF16A34A).copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "መልካም ቀን ለሁላችንም",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                        Text(
                            text = "Good day to all of us · Pure iodized daily table salt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        color = Color(0xFF16A34A),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "3A SALT",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenWalkthrough,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.PlayCircleOutline,
                        contentDescription = "3 Slides Intro",
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF16A34A)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3-Slide Intro",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onCreateSaltTemplate,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.AddBusiness,
                        contentDescription = "Salt Batch Sheet",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+ Salt Batch Sheet",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

fun createMaedSaltTable(viewModel: MiyawaViewModel) {
    viewModel.createNewTable(
        name = "MA'ED Salt Production (ማዕድ ጨው)",
        description = "Miyawa 3A Salt Operator Hiriya Abdii production and daily batch tracking",
        colorHex = "#16A34A",
        initialColumns = listOf(
            ColumnDef(id = UUID.randomUUID().toString(), name = "Date (ቀን)", type = ColumnType.DATE, widthDp = 130),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Batch No (ባች)", type = ColumnType.TEXT, widthDp = 110),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Product (የምርት አይነት)", type = ColumnType.SELECTABLE, widthDp = 160, options = listOf(
                SelectableOption("1kg", "1kg Table Salt", "#16A34A"),
                SelectableOption("500g", "500g Table Salt", "#0D9488"),
                SelectableOption("25kg", "25kg Commercial Bag", "#2563EB")
            )),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Quantity Bags (ብዛት)", type = ColumnType.NUMBER, widthDp = 140, aggregationType = "SUM"),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Unit Price ETB (ዋጋ)", type = ColumnType.AMOUNT, widthDp = 140, currencySymbol = "ETB "),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Total ETB (ድምር)", type = ColumnType.AMOUNT, widthDp = 140, currencySymbol = "ETB ", aggregationType = "SUM"),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Operator", type = ColumnType.TEXT, widthDp = 130),
            ColumnDef(id = UUID.randomUUID().toString(), name = "Status", type = ColumnType.SELECTABLE, widthDp = 130, options = listOf(
                SelectableOption("done", "Packaged", "#16A34A"),
                SelectableOption("in_progress", "Processing", "#F59E0B"),
                SelectableOption("tested", "Quality Tested", "#3B82F6")
            ))
        )
    ) { tableId ->
        viewModel.openTable(tableId)
    }
}
