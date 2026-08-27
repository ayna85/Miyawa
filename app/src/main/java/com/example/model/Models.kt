package com.example.model

import com.squareup.moshi.JsonClass

enum class ColumnType {
    TEXT,
    NUMBER,
    AMOUNT,
    DATE,
    IMAGE,
    FORMULA,
    SELECTABLE,
    CHECKBOX
}

enum class TextAlign {
    LEFT,
    CENTER,
    RIGHT
}

enum class CalendarType {
    GREGORIAN,
    ETHIOPIAN
}

@JsonClass(generateAdapter = true)
data class SelectableOption(
    val id: String,
    val label: String,
    val colorHex: String = "#3B82F6"
)

@JsonClass(generateAdapter = true)
data class DeletedColumnBackup(
    val id: String,
    val column: ColumnDef,
    val deletedAt: Long = System.currentTimeMillis(),
    val rowValues: Map<String, String> = emptyMap() // recordId -> cell value
)

@JsonClass(generateAdapter = true)
data class ColumnDef(
    val id: String,
    val name: String,
    val type: ColumnType = ColumnType.TEXT,
    val widthDp: Int = 150,
    val textAlign: TextAlign = TextAlign.LEFT,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val textColorHex: String? = null,
    val bgColorHex: String? = null,
    val numberDecimals: Int = 2,
    val thousandSeparator: Boolean = true,
    val currencySymbol: String = "$",
    val calendarType: CalendarType = CalendarType.GREGORIAN,
    val dateFormat: String = "YYYY-MM-DD",
    val formula: String = "",
    val aggregationType: String? = null, // SUM, AVG, COUNT, MIN, MAX, or null for default
    val options: List<SelectableOption> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TableItem(
    val id: String,
    val userId: String,
    val name: String,
    val description: String = "",
    val colorHex: String = "#2563EB",
    val icon: String = "table",
    val columns: List<ColumnDef> = emptyList(),
    val rowHeightDp: Int = 48,
    val rowTheme: String = "DEFAULT", // DEFAULT, ZEBRA, MINT, AZURE, CREAM, SLATE, LAVENDER, SUNSET, HIGH_CONTRAST
    val hideAddRowButton: Boolean = false,
    val showFooterSummary: Boolean = true,
    val summaryMethod: String = "SUM", // SUM, AVG, COUNT, MIN, MAX
    val deletedColumns: List<DeletedColumnBackup> = emptyList(),
    val isArchived: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val recordCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class RecordItem(
    val id: String,
    val tableId: String,
    val userId: String,
    val values: Map<String, String> = emptyMap(), // colId -> raw string value
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)

data class UserAccount(
    val uid: String,
    val email: String,
    val displayName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class SyncState {
    ONLINE,
    SYNCING,
    OFFLINE
}

data class SyncStatus(
    val state: SyncState = SyncState.ONLINE,
    val lastSynced: Long = System.currentTimeMillis(),
    val pendingQueueCount: Int = 0
)
