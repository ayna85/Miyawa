package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.model.ColumnDef
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

// Entities
@Entity(tableName = "tables")
data class TableEntity(
    @PrimaryKey val tableId: String,
    val userId: String,
    val name: String,
    val description: String = "",
    val colorHex: String = "#2563EB",
    val icon: String = "table",
    val columnsJson: String = "[]",
    val rowHeightDp: Int = 48,
    val rowTheme: String = "DEFAULT",
    val hideAddRowButton: Boolean = false,
    val showFooterSummary: Boolean = true,
    val summaryMethod: String = "SUM",
    val deletedColumnsJson: String = "[]",
    val isArchived: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey val recordId: String,
    val tableId: String,
    val userId: String,
    val valuesJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val entityType: String, // "TABLE" or "RECORD"
    val entityId: String,
    val action: String, // "UPSERT" or "DELETE"
    val payloadJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_session")
data class UserSessionEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String = "",
    val isLoggedIn: Boolean = true,
    val lastLogin: Long = System.currentTimeMillis()
)

// DAOs
@Dao
interface TableDao {
    @Query("SELECT * FROM tables WHERE userId = :userId AND isDeleted = 0 AND isArchived = 0 ORDER BY updatedAt DESC")
    fun getActiveTables(userId: String): Flow<List<TableEntity>>

    @Query("SELECT * FROM tables WHERE userId = :userId AND isDeleted = 0 AND isArchived = 1 ORDER BY updatedAt DESC")
    fun getArchivedTables(userId: String): Flow<List<TableEntity>>

    @Query("SELECT * FROM tables WHERE userId = :userId AND isDeleted = 1 ORDER BY deletedAt DESC")
    fun getTrashTables(userId: String): Flow<List<TableEntity>>

    @Query("SELECT * FROM tables WHERE tableId = :tableId AND userId = :userId LIMIT 1")
    fun getTableById(tableId: String, userId: String): Flow<TableEntity?>

    @Query("SELECT * FROM tables WHERE tableId = :tableId AND userId = :userId LIMIT 1")
    suspend fun getTableByIdDirect(tableId: String, userId: String): TableEntity?

    @Query("SELECT * FROM tables WHERE userId = :userId")
    suspend fun getAllTablesDirect(userId: String): List<TableEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTable(table: TableEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(tables: List<TableEntity>)

    @Query("DELETE FROM tables WHERE tableId = :tableId AND userId = :userId")
    suspend fun deleteTablePermanently(tableId: String, userId: String)

    @Query("DELETE FROM tables WHERE userId = :userId AND isDeleted = 1")
    suspend fun emptyTrash(userId: String)
}

@Dao
interface RecordDao {
    @Query("SELECT * FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 0 ORDER BY createdAt ASC")
    fun getRecordsForTable(tableId: String, userId: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 0 ORDER BY createdAt ASC")
    suspend fun getRecordsForTableDirect(tableId: String, userId: String): List<RecordEntity>

    @Query("SELECT * FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 1 ORDER BY updatedAt DESC")
    fun getDeletedRecordsForTable(tableId: String, userId: String): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 1 ORDER BY updatedAt DESC")
    suspend fun getDeletedRecordsForTableDirect(tableId: String, userId: String): List<RecordEntity>

    @Query("SELECT COUNT(*) FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 0")
    fun getRecordCountFlow(tableId: String, userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 0")
    suspend fun getRecordCount(tableId: String, userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: RecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<RecordEntity>)

    @Query("UPDATE records SET isDeleted = 1, updatedAt = :updatedAt WHERE recordId = :recordId AND userId = :userId")
    suspend fun softDeleteRecord(recordId: String, userId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE records SET isDeleted = 0, updatedAt = :updatedAt WHERE recordId = :recordId AND userId = :userId")
    suspend fun restoreRecord(recordId: String, userId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE records SET isDeleted = 0, updatedAt = :updatedAt WHERE tableId = :tableId AND userId = :userId AND isDeleted = 1")
    suspend fun restoreAllRecordsForTable(tableId: String, userId: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM records WHERE recordId = :recordId AND userId = :userId")
    suspend fun deleteRecordPermanently(recordId: String, userId: String)

    @Query("DELETE FROM records WHERE tableId = :tableId AND userId = :userId AND isDeleted = 1")
    suspend fun emptyRecordTrashForTable(tableId: String, userId: String)

    @Query("DELETE FROM records WHERE tableId = :tableId AND userId = :userId")
    suspend fun deleteRecordsForTable(tableId: String, userId: String)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM sync_queue WHERE userId = :userId ORDER BY timestamp ASC")
    suspend fun getPendingSyncItems(userId: String): List<SyncQueueEntity>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE userId = :userId")
    fun getPendingCountFlow(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun removeSyncItem(id: Long)

    @Query("DELETE FROM sync_queue WHERE userId = :userId")
    suspend fun clearQueueForUser(userId: String)
}

@Dao
interface UserSessionDao {
    @Query("SELECT * FROM user_session WHERE isLoggedIn = 1 LIMIT 1")
    fun getCurrentSession(): Flow<UserSessionEntity?>

    @Query("SELECT * FROM user_session WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getCurrentSessionDirect(): UserSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: UserSessionEntity)

    @Query("UPDATE user_session SET isLoggedIn = 0")
    suspend fun clearActiveSessions()
}

// Database
@Database(
    entities = [
        TableEntity::class,
        RecordEntity::class,
        SyncQueueEntity::class,
        UserSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tableDao(): TableDao
    abstract fun recordDao(): RecordDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun userSessionDao(): UserSessionDao
}
