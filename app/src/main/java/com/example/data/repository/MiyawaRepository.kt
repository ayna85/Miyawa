package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.JsonAdapters
import com.example.data.local.RecordEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.TableEntity
import com.example.data.local.UserSessionEntity
import com.example.data.remote.FirebaseAuthService
import com.example.data.remote.FirestoreSyncService
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.DeletedColumnBackup
import com.example.model.RecordItem
import com.example.model.SelectableOption
import com.example.model.SyncState
import com.example.model.SyncStatus
import com.example.model.TableItem
import com.example.model.UserAccount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MiyawaRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val authService: FirebaseAuthService = FirebaseAuthService(),
    private val firestoreService: FirestoreSyncService = FirestoreSyncService(),
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val tableDao = database.tableDao()
    private val recordDao = database.recordDao()
    private val syncQueueDao = database.syncQueueDao()
    private val userSessionDao = database.userSessionDao()

    private val _syncStatus = MutableStateFlow(SyncStatus(state = SyncState.ONLINE))
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    val currentUserSession: Flow<UserAccount?> = userSessionDao.getCurrentSession().map { session ->
        if (session != null && session.isLoggedIn) {
            UserAccount(
                uid = session.uid,
                email = session.email,
                displayName = session.displayName,
                createdAt = session.lastLogin
            )
        } else {
            null
        }
    }

    init {
        setupNetworkMonitoring()
        // Try restoring user session if Firebase has a user or local database has a session
        externalScope.launch {
            val fbUser = authService.currentFirebaseUser
            if (fbUser != null) {
                userSessionDao.saveSession(
                    UserSessionEntity(
                        uid = fbUser.uid,
                        email = fbUser.email ?: "",
                        displayName = fbUser.displayName ?: "",
                        isLoggedIn = true
                    )
                )
                triggerFullSync(fbUser.uid)
            }
        }
    }

    private fun setupNetworkMonitoring() {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (connectivityManager == null) {
            _syncStatus.value = _syncStatus.value.copy(state = SyncState.ONLINE)
            return
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _syncStatus.value = _syncStatus.value.copy(state = SyncState.ONLINE)
                externalScope.launch {
                    val currentUid = userSessionDao.getCurrentSessionDirect()?.uid
                    if (currentUid != null) {
                        flushSyncQueue(currentUid)
                    }
                }
            }

            override fun onLost(network: Network) {
                _syncStatus.value = _syncStatus.value.copy(state = SyncState.OFFLINE)
            }
        })
    }

    // --- Authentication ---
    suspend fun signUp(name: String, email: String, pass: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val result = authService.signUp(name, email, pass)
        result.onSuccess { account ->
            userSessionDao.clearActiveSessions()
            userSessionDao.saveSession(
                UserSessionEntity(
                    uid = account.uid,
                    email = account.email,
                    displayName = account.displayName,
                    isLoggedIn = true
                )
            )
            triggerFullSync(account.uid)
        }
        result
    }

    suspend fun signIn(email: String, pass: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val result = authService.signIn(email, pass)
        result.onSuccess { account ->
            userSessionDao.clearActiveSessions()
            userSessionDao.saveSession(
                UserSessionEntity(
                    uid = account.uid,
                    email = account.email,
                    displayName = account.displayName,
                    isLoggedIn = true
                )
            )
            triggerFullSync(account.uid)
        }
        result
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        authService.sendPasswordReset(email)
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        authService.signOut()
        userSessionDao.clearActiveSessions()
    }

    // --- Tables Flow ---
    fun getActiveTables(userId: String): Flow<List<TableItem>> {
        return tableDao.getActiveTables(userId).map { list ->
            list.map { it.toTableItem() }
        }
    }

    fun getArchivedTables(userId: String): Flow<List<TableItem>> {
        return tableDao.getArchivedTables(userId).map { list ->
            list.map { it.toTableItem() }
        }
    }

    fun getTrashTables(userId: String): Flow<List<TableItem>> {
        return tableDao.getTrashTables(userId).map { list ->
            list.map { it.toTableItem() }
        }
    }

    fun getTable(tableId: String, userId: String): Flow<TableItem?> {
        return tableDao.getTableById(tableId, userId).map { it?.toTableItem() }
    }

    // --- Table Operations ---
    suspend fun createTable(
        userId: String,
        name: String,
        description: String = "",
        colorHex: String = "#2563EB",
        icon: String = "table",
        initialColumns: List<ColumnDef>? = null
    ): String = withContext(Dispatchers.IO) {
        val tableId = "tbl_${UUID.randomUUID().toString().take(8)}"
        val defaultCols = initialColumns ?: listOf(
            ColumnDef(id = "col_${UUID.randomUUID().toString().take(6)}", name = "Title", type = ColumnType.TEXT),
            ColumnDef(id = "col_${UUID.randomUUID().toString().take(6)}", name = "Category", type = ColumnType.SELECTABLE, options = listOf(
                SelectableOption("opt_1", "General", "#3B82F6"),
                SelectableOption("opt_2", "Important", "#EF4444")
            )),
            ColumnDef(id = "col_${UUID.randomUUID().toString().take(6)}", name = "Date", type = ColumnType.DATE),
            ColumnDef(id = "col_${UUID.randomUUID().toString().take(6)}", name = "Amount", type = ColumnType.AMOUNT, currencySymbol = "$"),
            ColumnDef(id = "col_${UUID.randomUUID().toString().take(6)}", name = "Done", type = ColumnType.CHECKBOX)
        )

        val entity = TableEntity(
            tableId = tableId,
            userId = userId,
            name = name.trim(),
            description = description.trim(),
            colorHex = colorHex,
            icon = icon,
            columnsJson = JsonAdapters.columnsToJson(defaultCols),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        tableDao.insertTable(entity)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", entity)
        tableId
    }

    suspend fun updateTableMetadata(
        userId: String,
        tableId: String,
        name: String,
        description: String,
        colorHex: String? = null
    ) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            name = name.trim(),
            description = description.trim(),
            colorHex = colorHex ?: existing.colorHex,
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun duplicateTable(userId: String, tableId: String): String = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext ""
        val newTableId = "tbl_${UUID.randomUUID().toString().take(8)}"
        val newTable = existing.copy(
            tableId = newTableId,
            name = "${existing.name} (Copy)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(newTable)

        // Duplicate records
        val records = recordDao.getRecordsForTableDirect(tableId, userId)
        val newRecords = records.map { rec ->
            rec.copy(
                recordId = "rec_${UUID.randomUUID().toString().take(8)}",
                tableId = newTableId,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        }
        recordDao.insertRecords(newRecords)

        enqueueSync(userId, "TABLE", newTableId, "UPSERT", newTable)
        newRecords.forEach { rec ->
            enqueueSync(userId, "RECORD", rec.recordId, "UPSERT", rec)
        }
        newTableId
    }

    suspend fun toggleArchiveTable(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            isArchived = !existing.isArchived,
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun moveToTrash(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            isDeleted = true,
            deletedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun restoreFromTrash(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            isDeleted = false,
            deletedAt = null,
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun permanentlyDeleteTable(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        tableDao.deleteTablePermanently(tableId, userId)
        recordDao.deleteRecordsForTable(tableId, userId)
        enqueueSync(userId, "TABLE", tableId, "DELETE", null)
    }

    suspend fun emptyTrash(userId: String) = withContext(Dispatchers.IO) {
        val trashed = tableDao.getTrashTables(userId).firstOrNull() ?: emptyList()
        tableDao.emptyTrash(userId)
        trashed.forEach { tbl ->
            recordDao.deleteRecordsForTable(tbl.tableId, userId)
            enqueueSync(userId, "TABLE", tbl.tableId, "DELETE", null)
        }
    }

    // --- Column Management & Recovery ---
    suspend fun saveColumns(userId: String, tableId: String, columns: List<ColumnDef>) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            columnsJson = JsonAdapters.columnsToJson(columns),
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun addColumn(userId: String, tableId: String, column: ColumnDef) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val cols = JsonAdapters.columnsFromJson(existing.columnsJson).toMutableList()
        cols.add(column)
        saveColumns(userId, tableId, cols)
    }

    suspend fun updateColumn(userId: String, tableId: String, column: ColumnDef) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val cols = JsonAdapters.columnsFromJson(existing.columnsJson).map {
            if (it.id == column.id) column else it
        }
        saveColumns(userId, tableId, cols)
    }

    suspend fun deleteColumnWithRecovery(userId: String, tableId: String, columnId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val currentCols = JsonAdapters.columnsFromJson(existing.columnsJson)
        val colToDelete = currentCols.find { it.id == columnId } ?: return@withContext
        val remainingCols = currentCols.filter { it.id != columnId }

        // Backup existing cell values for this column across all active records
        val records = recordDao.getRecordsForTableDirect(tableId, userId)
        val cellValues = mutableMapOf<String, String>()
        for (rec in records) {
            val map = JsonAdapters.valuesMapFromJson(rec.valuesJson)
            map[columnId]?.let { cellValues[rec.recordId] = it }
        }

        val existingBackups = JsonAdapters.deletedColumnsFromJson(existing.deletedColumnsJson).toMutableList()
        existingBackups.add(
            DeletedColumnBackup(
                id = colToDelete.id,
                column = colToDelete,
                deletedAt = System.currentTimeMillis(),
                rowValues = cellValues
            )
        )

        val updated = existing.copy(
            columnsJson = JsonAdapters.columnsToJson(remainingCols),
            deletedColumnsJson = JsonAdapters.deletedColumnsToJson(existingBackups),
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun restoreDeletedColumn(userId: String, tableId: String, columnId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val existingBackups = JsonAdapters.deletedColumnsFromJson(existing.deletedColumnsJson).toMutableList()
        val backupToRestore = existingBackups.find { it.id == columnId } ?: return@withContext

        existingBackups.removeAll { it.id == columnId }
        val currentCols = JsonAdapters.columnsFromJson(existing.columnsJson).toMutableList()
        currentCols.add(backupToRestore.column)

        // Restore cell values to records
        val records = recordDao.getRecordsForTableDirect(tableId, userId)
        for (rec in records) {
            val restoredVal = backupToRestore.rowValues[rec.recordId]
            if (!restoredVal.isNullOrBlank()) {
                val map = JsonAdapters.valuesMapFromJson(rec.valuesJson).toMutableMap()
                map[backupToRestore.column.id] = restoredVal
                val updatedRec = rec.copy(
                    valuesJson = JsonAdapters.valuesMapToJson(map),
                    updatedAt = System.currentTimeMillis()
                )
                recordDao.insertRecord(updatedRec)
                enqueueSync(userId, "RECORD", rec.recordId, "UPSERT", updatedRec)
            }
        }

        val updated = existing.copy(
            columnsJson = JsonAdapters.columnsToJson(currentCols),
            deletedColumnsJson = JsonAdapters.deletedColumnsToJson(existingBackups),
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    suspend fun clearDeletedColumnsHistory(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            deletedColumnsJson = "[]",
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    // --- Table Theme & Appearance Customization ---
    suspend fun updateTableAppearance(
        userId: String,
        tableId: String,
        rowHeightDp: Int? = null,
        rowTheme: String? = null,
        hideAddRowButton: Boolean? = null,
        showFooterSummary: Boolean? = null,
        summaryMethod: String? = null
    ) = withContext(Dispatchers.IO) {
        val existing = tableDao.getTableByIdDirect(tableId, userId) ?: return@withContext
        val updated = existing.copy(
            rowHeightDp = rowHeightDp ?: existing.rowHeightDp,
            rowTheme = rowTheme ?: existing.rowTheme,
            hideAddRowButton = hideAddRowButton ?: existing.hideAddRowButton,
            showFooterSummary = showFooterSummary ?: existing.showFooterSummary,
            summaryMethod = summaryMethod ?: existing.summaryMethod,
            updatedAt = System.currentTimeMillis()
        )
        tableDao.insertTable(updated)
        enqueueSync(userId, "TABLE", tableId, "UPSERT", updated)
    }

    // --- Records Management & Row Recovery ---
    fun getRecordsForTable(tableId: String, userId: String): Flow<List<RecordItem>> {
        return recordDao.getRecordsForTable(tableId, userId).map { list ->
            list.map { it.toRecordItem() }
        }
    }

    fun getDeletedRecordsForTable(tableId: String, userId: String): Flow<List<RecordItem>> {
        return recordDao.getDeletedRecordsForTable(tableId, userId).map { list ->
            list.map { it.toRecordItem() }
        }
    }

    suspend fun addRecord(
        userId: String,
        tableId: String,
        initialValues: Map<String, String> = emptyMap()
    ): String = withContext(Dispatchers.IO) {
        val recordId = "rec_${UUID.randomUUID().toString().take(8)}"
        val entity = RecordEntity(
            recordId = recordId,
            tableId = tableId,
            userId = userId,
            valuesJson = JsonAdapters.valuesMapToJson(initialValues),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        recordDao.insertRecord(entity)
        enqueueSync(userId, "RECORD", recordId, "UPSERT", entity)
        recordId
    }

    suspend fun updateCell(
        userId: String,
        tableId: String,
        recordId: String,
        columnId: String,
        value: String
    ) = withContext(Dispatchers.IO) {
        val records = recordDao.getRecordsForTableDirect(tableId, userId)
        val existing = records.find { it.recordId == recordId } ?: return@withContext
        val map = JsonAdapters.valuesMapFromJson(existing.valuesJson).toMutableMap()
        map[columnId] = value

        val updated = existing.copy(
            valuesJson = JsonAdapters.valuesMapToJson(map),
            updatedAt = System.currentTimeMillis()
        )
        recordDao.insertRecord(updated)
        enqueueSync(userId, "RECORD", recordId, "UPSERT", updated)
    }

    suspend fun softDeleteRecord(userId: String, tableId: String, recordId: String) = withContext(Dispatchers.IO) {
        recordDao.softDeleteRecord(recordId, userId)
        enqueueSync(userId, "RECORD", recordId, "UPSERT", mapOf("tableId" to tableId, "isDeleted" to "true"))
    }

    suspend fun restoreRecord(userId: String, tableId: String, recordId: String) = withContext(Dispatchers.IO) {
        recordDao.restoreRecord(recordId, userId)
        enqueueSync(userId, "RECORD", recordId, "UPSERT", mapOf("tableId" to tableId, "isDeleted" to "false"))
    }

    suspend fun restoreAllRecords(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        recordDao.restoreAllRecordsForTable(tableId, userId)
    }

    suspend fun emptyRecordTrashForTable(userId: String, tableId: String) = withContext(Dispatchers.IO) {
        recordDao.emptyRecordTrashForTable(tableId, userId)
    }

    suspend fun deleteRecord(userId: String, tableId: String, recordId: String) = withContext(Dispatchers.IO) {
        recordDao.deleteRecordPermanently(recordId, userId)
        enqueueSync(userId, "RECORD", recordId, "DELETE", mapOf("tableId" to tableId))
    }

    suspend fun duplicateRecord(userId: String, tableId: String, recordId: String) = withContext(Dispatchers.IO) {
        val records = recordDao.getRecordsForTableDirect(tableId, userId)
        val existing = records.find { it.recordId == recordId } ?: return@withContext
        val newRecordId = "rec_${UUID.randomUUID().toString().take(8)}"
        val newRecord = existing.copy(
            recordId = newRecordId,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        recordDao.insertRecord(newRecord)
        enqueueSync(userId, "RECORD", newRecordId, "UPSERT", newRecord)
    }

    // --- Import / Batch Insert ---
    suspend fun importTableWithRecords(
        userId: String,
        name: String,
        columns: List<ColumnDef>,
        records: List<Map<String, String>>
    ): String = withContext(Dispatchers.IO) {
        val tableId = createTable(userId, name, "Imported spreadsheet", initialColumns = columns)
        val recordEntities = records.map { rowValues ->
            RecordEntity(
                recordId = "rec_${UUID.randomUUID().toString().take(8)}",
                tableId = tableId,
                userId = userId,
                valuesJson = JsonAdapters.valuesMapToJson(rowValues),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        }
        recordDao.insertRecords(recordEntities)
        recordEntities.forEach { rec ->
            enqueueSync(userId, "RECORD", rec.recordId, "UPSERT", rec)
        }
        tableId
    }

    // --- Sync Engine ---
    private suspend fun enqueueSync(userId: String, entityType: String, entityId: String, action: String, payload: Any?) {
        val json = when (payload) {
            is TableEntity -> JsonAdapters.moshi.adapter(TableEntity::class.java).toJson(payload)
            is RecordEntity -> JsonAdapters.moshi.adapter(RecordEntity::class.java).toJson(payload)
            is Map<*, *> -> JsonAdapters.valuesMapToJson(payload as Map<String, String>)
            else -> ""
        }
        val syncItem = SyncQueueEntity(
            userId = userId,
            entityType = entityType,
            entityId = entityId,
            action = action,
            payloadJson = json,
            timestamp = System.currentTimeMillis()
        )
        syncQueueDao.enqueue(syncItem)
        flushSyncQueue(userId)
    }

    suspend fun triggerFullSync(userId: String) = withContext(Dispatchers.IO) {
        try {
            _syncStatus.value = _syncStatus.value.copy(state = SyncState.SYNCING)

            // 1. Fetch remote tables
            val remoteTablesRes = firestoreService.fetchAllRemoteTables(userId)
            if (remoteTablesRes.isSuccess) {
                val remoteTables = remoteTablesRes.getOrNull() ?: emptyList()
                if (remoteTables.isNotEmpty()) {
                    tableDao.insertTables(remoteTables)
                    for (tbl in remoteTables) {
                        val recsRes = firestoreService.fetchAllRemoteRecords(userId, tbl.tableId)
                        if (recsRes.isSuccess) {
                            val recs = recsRes.getOrNull() ?: emptyList()
                            if (recs.isNotEmpty()) {
                                recordDao.insertRecords(recs)
                            }
                        }
                    }
                }
            }

            // 2. Flush pending local queue
            flushSyncQueue(userId)

            _syncStatus.value = SyncStatus(
                state = SyncState.ONLINE,
                lastSynced = System.currentTimeMillis(),
                pendingQueueCount = 0
            )
        } catch (e: Exception) {
            Log.w("MiyawaRepository", "Full sync error: ${e.message}")
            _syncStatus.value = _syncStatus.value.copy(state = SyncState.OFFLINE)
        }
    }

    suspend fun flushSyncQueue(userId: String) = withContext(Dispatchers.IO) {
        val pending = syncQueueDao.getPendingSyncItems(userId)
        if (pending.isEmpty()) return@withContext

        _syncStatus.value = _syncStatus.value.copy(
            state = SyncState.SYNCING,
            pendingQueueCount = pending.size
        )

        for (item in pending) {
            try {
                if (item.entityType == "TABLE") {
                    if (item.action == "UPSERT") {
                        val table = JsonAdapters.moshi.adapter(TableEntity::class.java).fromJson(item.payloadJson)
                        if (table != null) {
                            val res = firestoreService.uploadTable(userId, table)
                            if (res.isSuccess) syncQueueDao.removeSyncItem(item.id)
                        }
                    } else if (item.action == "DELETE") {
                        val res = firestoreService.deleteTableRemote(userId, item.entityId)
                        if (res.isSuccess) syncQueueDao.removeSyncItem(item.id)
                    }
                } else if (item.entityType == "RECORD") {
                    if (item.action == "UPSERT") {
                        val record = JsonAdapters.moshi.adapter(RecordEntity::class.java).fromJson(item.payloadJson)
                        if (record != null) {
                            val res = firestoreService.uploadRecord(userId, record)
                            if (res.isSuccess) syncQueueDao.removeSyncItem(item.id)
                        }
                    } else if (item.action == "DELETE") {
                        val map = JsonAdapters.valuesMapFromJson(item.payloadJson)
                        val tableId = map["tableId"] ?: ""
                        val res = firestoreService.deleteRecordRemote(userId, tableId, item.entityId)
                        if (res.isSuccess) syncQueueDao.removeSyncItem(item.id)
                    }
                }
            } catch (e: Exception) {
                Log.w("MiyawaRepository", "Error processing sync item ${item.id}: ${e.message}")
            }
        }

        _syncStatus.value = _syncStatus.value.copy(
            state = SyncState.ONLINE,
            lastSynced = System.currentTimeMillis(),
            pendingQueueCount = 0
        )
    }

    // Converters
    private fun TableEntity.toTableItem(): TableItem {
        val cols = JsonAdapters.columnsFromJson(this.columnsJson)
        val deletedCols = JsonAdapters.deletedColumnsFromJson(this.deletedColumnsJson)
        return TableItem(
            id = this.tableId,
            userId = this.userId,
            name = this.name,
            description = this.description,
            colorHex = this.colorHex,
            icon = this.icon,
            columns = cols,
            rowHeightDp = this.rowHeightDp,
            rowTheme = this.rowTheme,
            hideAddRowButton = this.hideAddRowButton,
            showFooterSummary = this.showFooterSummary,
            summaryMethod = this.summaryMethod,
            deletedColumns = deletedCols,
            isArchived = this.isArchived,
            isDeleted = this.isDeleted,
            deletedAt = this.deletedAt,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun RecordEntity.toRecordItem(): RecordItem {
        val vals = JsonAdapters.valuesMapFromJson(this.valuesJson)
        return RecordItem(
            id = this.recordId,
            tableId = this.tableId,
            userId = this.userId,
            values = vals,
            createdAt = this.createdAt,
            updatedAt = this.updatedAt,
            isDeleted = this.isDeleted
        )
    }
}
