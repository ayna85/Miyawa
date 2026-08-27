package com.example.data.local

import com.example.model.ColumnDef
import com.example.model.DeletedColumnBackup
import com.example.model.SelectableOption
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object JsonAdapters {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val columnListType = Types.newParameterizedType(List::class.java, ColumnDef::class.java)
    private val columnListAdapter = moshi.adapter<List<ColumnDef>>(columnListType)

    private val deletedColumnListType = Types.newParameterizedType(List::class.java, DeletedColumnBackup::class.java)
    private val deletedColumnListAdapter = moshi.adapter<List<DeletedColumnBackup>>(deletedColumnListType)

    private val stringMapType = Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    private val stringMapAdapter = moshi.adapter<Map<String, String>>(stringMapType)

    fun columnsToJson(columns: List<ColumnDef>): String {
        return try {
            columnListAdapter.toJson(columns)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun columnsFromJson(json: String): List<ColumnDef> {
        if (json.isBlank()) return emptyList()
        return try {
            columnListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deletedColumnsToJson(columns: List<DeletedColumnBackup>): String {
        return try {
            deletedColumnListAdapter.toJson(columns)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deletedColumnsFromJson(json: String): List<DeletedColumnBackup> {
        if (json.isBlank()) return emptyList()
        return try {
            deletedColumnListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun valuesMapToJson(values: Map<String, String>): String {
        return try {
            stringMapAdapter.toJson(values)
        } catch (e: Exception) {
            "{}"
        }
    }

    fun valuesMapFromJson(json: String): Map<String, String> {
        if (json.isBlank()) return emptyMap()
        return try {
            stringMapAdapter.fromJson(json) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
