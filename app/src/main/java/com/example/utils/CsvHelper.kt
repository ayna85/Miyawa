package com.example.utils

import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.RecordItem
import java.util.UUID

object CsvHelper {

    fun exportToCsv(
        columns: List<ColumnDef>,
        records: List<RecordItem>
    ): String {
        val sb = StringBuilder()

        // Header row
        val header = columns.joinToString(",") { escapeCsv(it.name) }
        sb.append(header).append("\n")

        // Record rows
        for (record in records) {
            val row = columns.joinToString(",") { col ->
                val rawVal = if (col.type == ColumnType.FORMULA) {
                    FormulaEvaluator.evaluate(col.formula, record.values, columns)
                } else {
                    record.values[col.id] ?: ""
                }
                escapeCsv(rawVal)
            }
            sb.append(row).append("\n")
        }

        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        var clean = value
        if (clean.contains(",") || clean.contains("\"") || clean.contains("\n")) {
            clean = clean.replace("\"", "\"\"")
            return "\"$clean\""
        }
        return clean
    }

    fun parseCsv(
        csvText: String
    ): Pair<List<ColumnDef>, List<Map<String, String>>> {
        val lines = csvText.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return Pair(emptyList(), emptyList())

        val rawHeaders = parseCsvLine(lines[0])
        if (rawHeaders.isEmpty()) return Pair(emptyList(), emptyList())

        val rawRows = mutableListOf<List<String>>()
        for (i in 1 until lines.size) {
            val parsedRow = parseCsvLine(lines[i])
            if (parsedRow.isNotEmpty()) {
                rawRows.add(parsedRow)
            }
        }

        // Infer column types
        val columns = rawHeaders.mapIndexed { index, headerName ->
            val sampleValues = rawRows.mapNotNull { it.getOrNull(index) }.filter { it.isNotBlank() }
            val detectedType = detectColumnType(sampleValues)
            ColumnDef(
                id = "col_${UUID.randomUUID().toString().take(8)}",
                name = headerName.ifBlank { "Column ${index + 1}" },
                type = detectedType
            )
        }

        val rows = rawRows.map { rowValues ->
            val map = mutableMapOf<String, String>()
            columns.forEachIndexed { index, col ->
                map[col.id] = rowValues.getOrNull(index) ?: ""
            }
            map
        }

        return Pair(columns, rows)
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    sb.append('"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString().trim())
                sb.clear()
            } else {
                sb.append(c)
            }
            i++
        }
        result.add(sb.toString().trim())
        return result
    }

    private fun detectColumnType(samples: List<String>): ColumnType {
        if (samples.isEmpty()) return ColumnType.TEXT
        
        var isCheckbox = true
        var isNumber = true
        var isDate = true

        for (sample in samples) {
            val lower = sample.lowercase()
            if (lower != "true" && lower != "false" && lower != "yes" && lower != "no" && lower != "1" && lower != "0") {
                isCheckbox = false
            }
            val numClean = sample.replace(",", "").replace("$", "").replace("€", "").trim()
            if (numClean.toDoubleOrNull() == null) {
                isNumber = false
            }
            if (!sample.matches(Regex("\\d{4}-\\d{2}-\\d{2}|\\d{2}/\\d{2}/\\d{4}|.*E\\.C\\."))) {
                isDate = false
            }
        }

        return when {
            isCheckbox -> ColumnType.CHECKBOX
            isNumber -> ColumnType.NUMBER
            isDate -> ColumnType.DATE
            else -> ColumnType.TEXT
        }
    }
}
