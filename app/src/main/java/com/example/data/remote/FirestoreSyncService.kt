package com.example.data.remote

import android.util.Log
import com.example.data.local.RecordEntity
import com.example.data.local.TableEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Enterprise-grade Firestore Cloud Synchronization Service.
 * Implements batch uploads, real-time reactive streams, merge operations,
 * and robust network failure resilience.
 */
class FirestoreSyncService {

    companion object {
        private const val TAG = "FirestoreSyncService"
        private const val BATCH_SIZE_LIMIT = 450 // Firestore limit is 500
    }

    private val firestore: FirebaseFirestore? by lazy {
        try {
            if (FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()) {
                FirebaseFirestore.getInstance()
            } else {
                null
            }
        } catch (e: Throwable) {
            try {
                FirebaseFirestore.getInstance()
            } catch (inner: Throwable) {
                Log.w(TAG, "FirebaseFirestore unavailable (local mode): ${inner.message}")
                null
            }
        }
    }

    val isAvailable: Boolean
        get() = firestore != null

    /**
     * Upload single table entity with merge strategy.
     */
    suspend fun uploadTable(userId: String, table: TableEntity): Result<Unit> {
        val fs = firestore ?: return Result.success(Unit)
        return try {
            val docRef = fs.collection("users")
                .document(userId)
                .collection("tables")
                .document(table.tableId)

            val data = mapOf(
                "tableId" to table.tableId,
                "userId" to table.userId,
                "name" to table.name,
                "description" to table.description,
                "colorHex" to table.colorHex,
                "icon" to table.icon,
                "columnsJson" to table.columnsJson,
                "isArchived" to table.isArchived,
                "isDeleted" to table.isDeleted,
                "deletedAt" to table.deletedAt,
                "createdAt" to table.createdAt,
                "updatedAt" to table.updatedAt
            )

            docRef.set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to upload table ${table.tableId}: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Upload multiple tables in atomic batches.
     */
    suspend fun uploadTablesBatch(userId: String, tables: List<TableEntity>): Result<Unit> {
        if (tables.isEmpty()) return Result.success(Unit)
        val fs = firestore ?: return Result.success(Unit)

        return try {
            tables.chunked(BATCH_SIZE_LIMIT).forEach { chunk ->
                val batch = fs.batch()
                chunk.forEach { table ->
                    val docRef = fs.collection("users")
                        .document(userId)
                        .collection("tables")
                        .document(table.tableId)

                    val data = mapOf(
                        "tableId" to table.tableId,
                        "userId" to table.userId,
                        "name" to table.name,
                        "description" to table.description,
                        "colorHex" to table.colorHex,
                        "icon" to table.icon,
                        "columnsJson" to table.columnsJson,
                        "isArchived" to table.isArchived,
                        "isDeleted" to table.isDeleted,
                        "deletedAt" to table.deletedAt,
                        "createdAt" to table.createdAt,
                        "updatedAt" to table.updatedAt
                    )
                    batch.set(docRef, data, SetOptions.merge())
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Batch table upload error: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Upload single record entity.
     */
    suspend fun uploadRecord(userId: String, record: RecordEntity): Result<Unit> {
        val fs = firestore ?: return Result.success(Unit)
        return try {
            val docRef = fs.collection("users")
                .document(userId)
                .collection("tables")
                .document(record.tableId)
                .collection("records")
                .document(record.recordId)

            val data = mapOf(
                "recordId" to record.recordId,
                "tableId" to record.tableId,
                "userId" to record.userId,
                "valuesJson" to record.valuesJson,
                "createdAt" to record.createdAt,
                "updatedAt" to record.updatedAt,
                "isDeleted" to record.isDeleted
            )

            docRef.set(data, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to upload record ${record.recordId}: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Upload multiple records in atomic batches.
     */
    suspend fun uploadRecordsBatch(userId: String, records: List<RecordEntity>): Result<Unit> {
        if (records.isEmpty()) return Result.success(Unit)
        val fs = firestore ?: return Result.success(Unit)

        return try {
            records.chunked(BATCH_SIZE_LIMIT).forEach { chunk ->
                val batch = fs.batch()
                chunk.forEach { record ->
                    val docRef = fs.collection("users")
                        .document(userId)
                        .collection("tables")
                        .document(record.tableId)
                        .collection("records")
                        .document(record.recordId)

                    val data = mapOf(
                        "recordId" to record.recordId,
                        "tableId" to record.tableId,
                        "userId" to record.userId,
                        "valuesJson" to record.valuesJson,
                        "createdAt" to record.createdAt,
                        "updatedAt" to record.updatedAt,
                        "isDeleted" to record.isDeleted
                    )
                    batch.set(docRef, data, SetOptions.merge())
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w(TAG, "Batch records upload error: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Delete table remotely.
     */
    suspend fun deleteTableRemote(userId: String, tableId: String): Result<Unit> {
        val fs = firestore ?: return Result.success(Unit)
        return try {
            val docRef = fs.collection("users")
                .document(userId)
                .collection("tables")
                .document(tableId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete record remotely.
     */
    suspend fun deleteRecordRemote(userId: String, tableId: String, recordId: String): Result<Unit> {
        val fs = firestore ?: return Result.success(Unit)
        return try {
            val docRef = fs.collection("users")
                .document(userId)
                .collection("tables")
                .document(tableId)
                .collection("records")
                .document(recordId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetch all remote tables for given user.
     */
    suspend fun fetchAllRemoteTables(userId: String): Result<List<TableEntity>> {
        val fs = firestore ?: return Result.success(emptyList())
        return try {
            val snapshot = fs.collection("users")
                .document(userId)
                .collection("tables")
                .get()
                .await()

            val tables = snapshot.documents.mapNotNull { doc ->
                val tableId = doc.getString("tableId") ?: doc.id
                val name = doc.getString("name") ?: return@mapNotNull null
                val desc = doc.getString("description") ?: ""
                val colorHex = doc.getString("colorHex") ?: "#16A34A"
                val icon = doc.getString("icon") ?: "table"
                val columnsJson = doc.getString("columnsJson") ?: "[]"
                val isArchived = doc.getBoolean("isArchived") ?: false
                val isDeleted = doc.getBoolean("isDeleted") ?: false
                val deletedAt = doc.getLong("deletedAt")
                val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()

                TableEntity(
                    tableId = tableId,
                    userId = userId,
                    name = name,
                    description = desc,
                    colorHex = colorHex,
                    icon = icon,
                    columnsJson = columnsJson,
                    isArchived = isArchived,
                    isDeleted = isDeleted,
                    deletedAt = deletedAt,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            }
            Result.success(tables)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch remote tables: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Fetch all records for specific table.
     */
    suspend fun fetchAllRemoteRecords(userId: String, tableId: String): Result<List<RecordEntity>> {
        val fs = firestore ?: return Result.success(emptyList())
        return try {
            val snapshot = fs.collection("users")
                .document(userId)
                .collection("tables")
                .document(tableId)
                .collection("records")
                .get()
                .await()

            val records = snapshot.documents.mapNotNull { doc ->
                val recordId = doc.getString("recordId") ?: doc.id
                val valuesJson = doc.getString("valuesJson") ?: "{}"
                val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                val isDeleted = doc.getBoolean("isDeleted") ?: false

                RecordEntity(
                    recordId = recordId,
                    tableId = tableId,
                    userId = userId,
                    valuesJson = valuesJson,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                    isDeleted = isDeleted
                )
            }
            Result.success(records)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch remote records for $tableId: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Real-time reactive flow listening to remote table changes.
     */
    fun observeUserTables(userId: String): Flow<List<TableEntity>> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        var registration: ListenerRegistration? = null
        try {
            registration = fs.collection("users")
                .document(userId)
                .collection("tables")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Listen tables error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val tables = snapshot.documents.mapNotNull { doc ->
                            val tableId = doc.getString("tableId") ?: doc.id
                            val name = doc.getString("name") ?: return@mapNotNull null
                            val desc = doc.getString("description") ?: ""
                            val colorHex = doc.getString("colorHex") ?: "#16A34A"
                            val icon = doc.getString("icon") ?: "table"
                            val columnsJson = doc.getString("columnsJson") ?: "[]"
                            val isArchived = doc.getBoolean("isArchived") ?: false
                            val isDeleted = doc.getBoolean("isDeleted") ?: false
                            val deletedAt = doc.getLong("deletedAt")
                            val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()

                            TableEntity(
                                tableId = tableId,
                                userId = userId,
                                name = name,
                                description = desc,
                                colorHex = colorHex,
                                icon = icon,
                                columnsJson = columnsJson,
                                isArchived = isArchived,
                                isDeleted = isDeleted,
                                deletedAt = deletedAt,
                                createdAt = createdAt,
                                updatedAt = updatedAt
                            )
                        }
                        trySend(tables)
                    }
                }
        } catch (e: Throwable) {
            Log.w(TAG, "Error registering table listener: ${e.message}")
        }

        awaitClose {
            registration?.remove()
        }
    }
}
