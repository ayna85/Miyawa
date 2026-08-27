package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.MiyawaRepository
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.RecordItem
import com.example.model.SyncStatus
import com.example.model.TableItem
import com.example.model.TextAlign
import com.example.model.UserAccount
import com.example.utils.CsvHelper
import com.example.utils.FormulaEvaluator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class SortBy {
    NAME,
    RECENTLY_MODIFIED,
    RECENTLY_CREATED
}

enum class DashboardTab {
    MY_TABLES,
    ARCHIVED,
    TRASH
}

enum class ViewMode {
    GRID,
    LIST
}

data class ColumnFilter(
    val columnId: String,
    val operator: String = "CONTAINS", // "CONTAINS", "EQUALS", "GREATER_THAN", "LESS_THAN", "IS_EMPTY"
    val value: String = ""
)

class MiyawaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application.applicationContext,
        AppDatabase::class.java,
        "miyawa_local.db"
    ).fallbackToDestructiveMigration().build()

    val repository = MiyawaRepository(application.applicationContext, db)

    // Auth State
    val currentUser: StateFlow<UserAccount?> = repository.currentUserSession.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val syncStatus: StateFlow<SyncStatus> = repository.syncStatus

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    // Dashboard State
    private val _dashboardTab = MutableStateFlow(DashboardTab.MY_TABLES)
    val dashboardTab: StateFlow<DashboardTab> = _dashboardTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortBy = MutableStateFlow(SortBy.RECENTLY_MODIFIED)
    val sortBy: StateFlow<SortBy> = _sortBy.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.GRID)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val prefs = application.getSharedPreferences("miyawa_prefs", Context.MODE_PRIVATE)

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("is_dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleDarkTheme() {
        val newVal = !_isDarkTheme.value
        _isDarkTheme.value = newVal
        prefs.edit().putBoolean("is_dark_theme", newVal).apply()
    }

    private val _showWalkthrough = MutableStateFlow(!prefs.getBoolean("has_completed_walkthrough", false))
    val showWalkthrough: StateFlow<Boolean> = _showWalkthrough.asStateFlow()

    fun completeWalkthrough() {
        prefs.edit().putBoolean("has_completed_walkthrough", true).apply()
        _showWalkthrough.value = false
    }

    fun openWalkthrough() {
        _showWalkthrough.value = true
    }

    // Tables List (Reactive depending on current user and tab)
    val displayedTables: StateFlow<List<TableItem>> = combine(
        currentUser,
        _dashboardTab,
        _searchQuery,
        _sortBy
    ) { user, tab, query, sort ->
        user to Triple(tab, query, sort)
    }.flatMapLatest { (user, triple) ->
        val (tab, query, sort) = triple
        if (user == null) {
            flowOf(emptyList())
        } else {
            val tablesFlow = when (tab) {
                DashboardTab.MY_TABLES -> repository.getActiveTables(user.uid)
                DashboardTab.ARCHIVED -> repository.getArchivedTables(user.uid)
                DashboardTab.TRASH -> repository.getTrashTables(user.uid)
            }
            tablesFlow.combine(repository.getActiveTables(user.uid)) { list, _ ->
                var filtered = list
                if (query.isNotBlank()) {
                    filtered = filtered.filter {
                        it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.columns.any { c -> c.name.contains(query, ignoreCase = true) }
                    }
                }
                when (sort) {
                    SortBy.NAME -> filtered.sortedBy { it.name.lowercase() }
                    SortBy.RECENTLY_MODIFIED -> filtered.sortedByDescending { it.updatedAt }
                    SortBy.RECENTLY_CREATED -> filtered.sortedByDescending { it.createdAt }
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active Table View State
    private val _currentTableId = MutableStateFlow<String?>(null)
    val currentTableId: StateFlow<String?> = _currentTableId.asStateFlow()

    val currentTable: StateFlow<TableItem?> = combine(
        _currentTableId,
        currentUser
    ) { tableId, user ->
        if (tableId != null && user != null) {
            repository.getTable(tableId, user.uid)
        } else {
            flowOf(null)
        }
    }.flatMapLatest { it }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Table Search, Sort & Filter
    private val _tableSearchQuery = MutableStateFlow("")
    val tableSearchQuery: StateFlow<String> = _tableSearchQuery.asStateFlow()

    private val _tableSortColumnId = MutableStateFlow<String?>(null)
    val tableSortColumnId: StateFlow<String?> = _tableSortColumnId.asStateFlow()

    private val _tableSortAscending = MutableStateFlow(true)
    val tableSortAscending: StateFlow<Boolean> = _tableSortAscending.asStateFlow()

    private val _activeFilter = MutableStateFlow<ColumnFilter?>(null)
    val activeFilter: StateFlow<ColumnFilter?> = _activeFilter.asStateFlow()

    // Records query params helper
    private data class TableFilterParams(
        val query: String,
        val sortCol: String?,
        val sortAsc: Boolean,
        val filter: ColumnFilter?
    )

    private val tableFilterParams: Flow<TableFilterParams> = combine(
        _tableSearchQuery,
        _tableSortColumnId,
        _tableSortAscending,
        _activeFilter
    ) { query, sortCol, sortAsc, filter ->
        TableFilterParams(query, sortCol, sortAsc, filter)
    }

    // Trashed / Deleted records for active table
    val currentDeletedRecords: StateFlow<List<RecordItem>> = combine(
        _currentTableId,
        currentUser
    ) { tableId, user ->
        tableId to user
    }.flatMapLatest { (tableId, user) ->
        if (tableId == null || user == null) {
            flowOf(emptyList<RecordItem>())
        } else {
            repository.getDeletedRecordsForTable(tableId, user.uid)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Trashed Tables / Missing files flow
    val trashedTables: StateFlow<List<TableItem>> = currentUser.flatMapLatest { user ->
        if (user != null) {
            repository.getTrashTables(user.uid)
        } else {
            flowOf(emptyList<TableItem>())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Records for active table
    val currentRecords: StateFlow<List<RecordItem>> = combine(
        _currentTableId,
        currentUser
    ) { tableId, user ->
        tableId to user
    }.flatMapLatest { (tableId, user) ->
        if (tableId == null || user == null) {
            flowOf(emptyList<RecordItem>())
        } else {
            repository.getRecordsForTable(tableId, user.uid)
        }
    }.combine(currentTable) { list, tbl ->
        list to tbl
    }.combine(tableFilterParams) { (list, tbl), params ->
        var filtered = list

        // 1. Text Search Filter across all cells
        if (params.query.isNotBlank()) {
            filtered = filtered.filter { rec ->
                rec.values.values.any { it.contains(params.query, ignoreCase = true) }
            }
        }

        // 2. Specific Column Filter
        val colFilter = params.filter
        if (colFilter != null && colFilter.columnId.isNotBlank()) {
            filtered = filtered.filter { rec ->
                val cellVal = rec.values[colFilter.columnId] ?: ""
                when (colFilter.operator) {
                    "CONTAINS" -> cellVal.contains(colFilter.value, ignoreCase = true)
                    "EQUALS" -> cellVal.equals(colFilter.value, ignoreCase = true)
                    "GREATER_THAN" -> (cellVal.toDoubleOrNull() ?: 0.0) > (colFilter.value.toDoubleOrNull() ?: 0.0)
                    "LESS_THAN" -> (cellVal.toDoubleOrNull() ?: 0.0) < (colFilter.value.toDoubleOrNull() ?: 0.0)
                    "IS_EMPTY" -> cellVal.isBlank()
                    else -> true
                }
            }
        }

        // 3. Sorting by column
        val sortCol = params.sortCol
        if (sortCol != null) {
            val colDef = tbl?.columns?.find { it.id == sortCol }
            filtered = if (colDef?.type == ColumnType.NUMBER || colDef?.type == ColumnType.AMOUNT) {
                if (params.sortAsc) {
                    filtered.sortedBy { rec ->
                        (rec.values[sortCol] ?: "").replace(Regex("[^0-9.-]"), "").toDoubleOrNull() ?: Double.MIN_VALUE
                    }
                } else {
                    filtered.sortedByDescending { rec ->
                        (rec.values[sortCol] ?: "").replace(Regex("[^0-9.-]"), "").toDoubleOrNull() ?: Double.MIN_VALUE
                    }
                }
            } else {
                if (params.sortAsc) {
                    filtered.sortedBy { (it.values[sortCol] ?: "").lowercase() }
                } else {
                    filtered.sortedByDescending { (it.values[sortCol] ?: "").lowercase() }
                }
            }
        }

        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Authentication Actions ---
    fun signUp(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            _authSuccess.value = null
            val res = repository.signUp(name, email, pass)
            _isAuthLoading.value = false
            if (res.isFailure) {
                _authError.value = res.exceptionOrNull()?.message ?: "Sign up failed"
            }
        }
    }

    fun signIn(email: String, pass: String) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            _authSuccess.value = null
            val res = repository.signIn(email, pass)
            _isAuthLoading.value = false
            if (res.isFailure) {
                _authError.value = res.exceptionOrNull()?.message ?: "Sign in failed"
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            _authSuccess.value = null
            val res = repository.sendPasswordReset(email)
            _isAuthLoading.value = false
            if (res.isSuccess) {
                _authSuccess.value = "Password reset email sent. Please check your inbox."
            } else {
                _authError.value = res.exceptionOrNull()?.message ?: "Failed to send reset email"
            }
        }
    }

    fun setAuthError(message: String) {
        _authError.value = message
        _authSuccess.value = null
    }

    fun continueAsGuest(name: String = "Guest User") {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val guestEmail = "guest_${System.currentTimeMillis()}@miyawa.local"
            val res = repository.signUp(name, guestEmail, "guest_password_123")
            _isAuthLoading.value = false
            if (res.isFailure) {
                _authError.value = res.exceptionOrNull()?.message ?: "Could not create guest session"
            }
        }
    }

    fun clearAuthMessages() {
        _authError.value = null
        _authSuccess.value = null
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _currentTableId.value = null
        }
    }

    // --- Dashboard UI Controls ---
    fun setDashboardTab(tab: DashboardTab) {
        _dashboardTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortBy(sortBy: SortBy) {
        _sortBy.value = sortBy
    }

    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }

    fun triggerManualSync() {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.triggerFullSync(uid)
        }
    }

    // --- Table Management ---
    fun openTable(tableId: String) {
        _currentTableId.value = tableId
        _tableSearchQuery.value = ""
        _tableSortColumnId.value = null
        _activeFilter.value = null
    }

    fun closeTable() {
        _currentTableId.value = null
    }

    fun createNewTable(
        name: String,
        description: String,
        colorHex: String,
        initialColumns: List<ColumnDef>? = null,
        onCreated: (String) -> Unit = {}
    ) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            val tableId = repository.createTable(uid, name, description, colorHex, initialColumns = initialColumns)
            onCreated(tableId)
        }
    }

    fun renameTable(tableId: String, newName: String, description: String, colorHex: String? = null) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.updateTableMetadata(uid, tableId, newName, description, colorHex)
        }
    }

    fun duplicateTable(tableId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.duplicateTable(uid, tableId)
        }
    }

    fun toggleArchiveTable(tableId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.toggleArchiveTable(uid, tableId)
        }
    }

    fun moveToTrash(tableId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.moveToTrash(uid, tableId)
            if (_currentTableId.value == tableId) {
                _currentTableId.value = null
            }
        }
    }

    fun restoreFromTrash(tableId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.restoreFromTrash(uid, tableId)
        }
    }

    fun permanentlyDeleteTable(tableId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.permanentlyDeleteTable(uid, tableId)
        }
    }

    fun emptyTrash() {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repository.emptyTrash(uid)
        }
    }

    // --- Table Content Management ---
    fun setTableSearchQuery(q: String) {
        _tableSearchQuery.value = q
    }

    fun sortByColumn(columnId: String) {
        if (_tableSortColumnId.value == columnId) {
            _tableSortAscending.value = !_tableSortAscending.value
        } else {
            _tableSortColumnId.value = columnId
            _tableSortAscending.value = true
        }
    }

    fun setFilter(filter: ColumnFilter?) {
        _activeFilter.value = filter
    }

    fun updateTableAppearance(
        tableId: String? = null,
        rowHeightDp: Int? = null,
        rowTheme: String? = null,
        hideAddRowButton: Boolean? = null,
        showFooterSummary: Boolean? = null,
        summaryMethod: String? = null
    ) {
        val uid = currentUser.value?.uid ?: return
        val targetTableId = tableId ?: _currentTableId.value ?: return
        viewModelScope.launch {
            repository.updateTableAppearance(
                userId = uid,
                tableId = targetTableId,
                rowHeightDp = rowHeightDp,
                rowTheme = rowTheme,
                hideAddRowButton = hideAddRowButton,
                showFooterSummary = showFooterSummary,
                summaryMethod = summaryMethod
            )
        }
    }

    fun addRecord(initialValues: Map<String, String> = emptyMap()) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.addRecord(uid, tableId, initialValues)
        }
    }

    fun updateCell(recordId: String, columnId: String, value: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.updateCell(uid, tableId, recordId, columnId, value)
        }
    }

    fun softDeleteRecord(recordId: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.softDeleteRecord(uid, tableId, recordId)
        }
    }

    fun restoreRecord(recordId: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.restoreRecord(uid, tableId, recordId)
        }
    }

    fun restoreAllDeletedRecords() {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.restoreAllRecords(uid, tableId)
        }
    }

    fun restoreAllRecords() = restoreAllDeletedRecords()

    fun emptyRecordTrash() {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.emptyRecordTrashForTable(uid, tableId)
        }
    }

    fun deleteRecordPermanently(recordId: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.deleteRecord(uid, tableId, recordId)
        }
    }

    fun duplicateRecord(recordId: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.duplicateRecord(uid, tableId, recordId)
        }
    }

    // --- Column Actions & Recovery ---
    fun addColumn(column: ColumnDef) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.addColumn(uid, tableId, column)
        }
    }

    fun updateColumn(updatedColumn: ColumnDef) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.updateColumn(uid, tableId, updatedColumn)
        }
    }

    fun updateColumnWidth(columnId: String, widthDp: Int) {
        val table = currentTable.value ?: return
        val col = table.columns.find { it.id == columnId } ?: return
        updateColumn(col.copy(widthDp = widthDp))
    }

    fun updateColumnAggregation(columnId: String, aggregationType: String?) {
        val table = currentTable.value ?: return
        val col = table.columns.find { it.id == columnId } ?: return
        updateColumn(col.copy(aggregationType = aggregationType))
    }

    fun deleteColumn(columnId: String) {
        val uid = currentUser.value?.uid ?: return
        val tableId = _currentTableId.value ?: return
        viewModelScope.launch {
            repository.deleteColumnWithRecovery(uid, tableId, columnId)
        }
    }

    fun deleteColumnWithRecovery(tableId: String? = null, columnId: String) {
        val uid = currentUser.value?.uid ?: return
        val targetTableId = tableId ?: _currentTableId.value ?: return
        viewModelScope.launch {
            repository.deleteColumnWithRecovery(uid, targetTableId, columnId)
        }
    }

    fun restoreDeletedColumn(tableId: String? = null, columnId: String) {
        val uid = currentUser.value?.uid ?: return
        val targetTableId = tableId ?: _currentTableId.value ?: return
        viewModelScope.launch {
            repository.restoreDeletedColumn(uid, targetTableId, columnId)
        }
    }

    fun clearDeletedColumnsHistory(tableId: String? = null) {
        val uid = currentUser.value?.uid ?: return
        val targetTableId = tableId ?: _currentTableId.value ?: return
        viewModelScope.launch {
            repository.clearDeletedColumnsHistory(uid, targetTableId)
        }
    }

    fun reorderColumns(fromIndex: Int, toIndex: Int) {
        val uid = currentUser.value?.uid ?: return
        val table = currentTable.value ?: return
        if (fromIndex !in table.columns.indices || toIndex !in table.columns.indices) return
        val list = table.columns.toMutableList()
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        viewModelScope.launch {
            repository.saveColumns(uid, table.id, list)
        }
    }

    // --- Footer Summary & Aggregation Engine ---
    fun calculateColumnSummary(
        column: ColumnDef,
        records: List<RecordItem>,
        columns: List<ColumnDef>? = null,
        overrideMethod: String? = null
    ): String {
        val allCols = columns ?: currentTable.value?.columns ?: emptyList()
        val method = overrideMethod ?: column.aggregationType ?: currentTable.value?.summaryMethod ?: "SUM"
        val values = records.mapNotNull { rec ->
            if (column.type == ColumnType.FORMULA) {
                FormulaEvaluator.evaluate(column.formula, rec.values, allCols)
            } else {
                rec.values[column.id]
            }
        }.filter { it.isNotBlank() }

        if (values.isEmpty()) return "–"

        return when (column.type) {
            ColumnType.NUMBER, ColumnType.AMOUNT, ColumnType.FORMULA -> {
                val numList = values.mapNotNull {
                    it.replace(Regex("[^0-9.-]"), "").toDoubleOrNull()
                }
                if (numList.isEmpty()) return "0"
                when (method.uppercase()) {
                    "SUM" -> formatSummaryNumber(numList.sum(), column)
                    "AVG", "AVERAGE" -> formatSummaryNumber(numList.average(), column)
                    "COUNT" -> "${numList.size}"
                    "MIN" -> formatSummaryNumber(numList.minOrNull() ?: 0.0, column)
                    "MAX" -> formatSummaryNumber(numList.maxOrNull() ?: 0.0, column)
                    "MEDIAN" -> {
                        val sorted = numList.sorted()
                        val median = if (sorted.size % 2 == 0) {
                            (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
                        } else {
                            sorted[sorted.size / 2]
                        }
                        formatSummaryNumber(median, column)
                    }
                    else -> formatSummaryNumber(numList.sum(), column)
                }
            }
            ColumnType.CHECKBOX -> {
                val checkedCount = values.count { it.equals("true", ignoreCase = true) }
                when (method.uppercase()) {
                    "SUM", "COUNT" -> "$checkedCount / ${records.size}"
                    "AVG", "AVERAGE", "PERCENTAGE" -> {
                        val pct = if (records.isNotEmpty()) (checkedCount.toDouble() / records.size * 100).toInt() else 0
                        "$pct%"
                    }
                    else -> "$checkedCount done"
                }
            }
            else -> {
                when (method.uppercase()) {
                    "COUNT" -> "${values.size}"
                    "UNIQUE" -> "${values.distinct().size} uniq"
                    else -> "${values.size}"
                }
            }
        }
    }

    private fun formatSummaryNumber(num: Double, column: ColumnDef): String {
        val formatted = if (num % 1.0 == 0.0) {
            String.format(java.util.Locale.US, "%,.0f", num)
        } else {
            String.format(java.util.Locale.US, "%,.2f", num)
        }
        return when (column.type) {
            ColumnType.AMOUNT -> "${column.currencySymbol.ifBlank { "$" }}$formatted"
            else -> formatted
        }
    }

    // --- Import / Export ---
    fun exportCurrentTableAsCsv(): String {
        val table = currentTable.value ?: return ""
        val records = currentRecords.value
        return CsvHelper.exportToCsv(table.columns, records)
    }

    fun importCsv(name: String, csvContent: String, onImported: (String) -> Unit) {
        val uid = currentUser.value?.uid ?: return
        val (columns, rows) = CsvHelper.parseCsv(csvContent)
        if (columns.isEmpty()) return
        viewModelScope.launch {
            val tableId = repository.importTableWithRecords(uid, name, columns, rows)
            onImported(tableId)
        }
    }
}
