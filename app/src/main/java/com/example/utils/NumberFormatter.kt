package com.example.utils

import com.example.model.CalendarType
import com.example.model.ColumnDef
import com.example.model.ColumnType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {

    fun formatValue(raw: String, column: ColumnDef): String {
        if (raw.isBlank()) return ""
        return when (column.type) {
            ColumnType.NUMBER -> formatNumber(raw, column.numberDecimals, column.thousandSeparator)
            ColumnType.AMOUNT -> formatAmount(raw, column.currencySymbol, column.numberDecimals, column.thousandSeparator)
            ColumnType.DATE -> formatDate(raw, column)
            else -> raw
        }
    }

    fun formatNumber(value: String, column: ColumnDef): String {
        return if (column.type == ColumnType.AMOUNT) {
            formatAmount(value, column.currencySymbol, column.numberDecimals, column.thousandSeparator)
        } else {
            formatNumber(value, column.numberDecimals, column.thousandSeparator)
        }
    }

    fun formatNumber(value: String, decimals: Int, useSeparator: Boolean): String {
        val clean = value.replace(Regex("[^0-9.-]"), "")
        val num = clean.toDoubleOrNull() ?: return value

        val pattern = buildString {
            if (useSeparator) append("#,##0") else append("0")
            if (decimals > 0) {
                append(".")
                repeat(decimals) { append("0") }
            }
        }
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat(pattern, symbols)
        return df.format(num)
    }

    fun formatAmount(value: String, currencySymbol: String, decimals: Int, useSeparator: Boolean): String {
        val numFormatted = formatNumber(value, decimals, useSeparator)
        val symbol = if (currencySymbol.isNotBlank()) "$currencySymbol " else ""
        return "$symbol$numFormatted"
    }

    fun formatDate(raw: String, column: ColumnDef): String {
        if (raw.isBlank()) return ""
        if (column.calendarType == CalendarType.ETHIOPIAN) {
            if (raw.contains("E.C.")) return raw
            // Try to convert ISO date (YYYY-MM-DD) to Ethiopian
            val parts = raw.split("-", "/")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull() ?: 2026
                val m = parts[1].toIntOrNull() ?: 1
                val d = parts[2].toIntOrNull() ?: 1
                val (ey, em, ed) = EthiopianCalendarHelper.gregorianToEthiopian(y, m, d)
                return EthiopianCalendarHelper.formatEthiopian(ey, em, ed, column.dateFormat)
            }
        }
        return raw
    }

    fun getSamplePreview(column: ColumnDef): String {
        return when (column.type) {
            ColumnType.TEXT -> "Sample Text"
            ColumnType.NUMBER -> formatNumber("12450.75", column.numberDecimals, column.thousandSeparator)
            ColumnType.AMOUNT -> formatAmount("12450.75", column.currencySymbol, column.numberDecimals, column.thousandSeparator)
            ColumnType.DATE -> {
                if (column.calendarType == CalendarType.ETHIOPIAN) {
                    val (ey, em, ed) = EthiopianCalendarHelper.getCurrentEthiopianDate()
                    EthiopianCalendarHelper.formatEthiopian(ey, em, ed, column.dateFormat)
                } else {
                    "2026-08-25"
                }
            }
            ColumnType.IMAGE -> "https://images.unsplash.com/photo-example.jpg"
            ColumnType.FORMULA -> "= [Price] * [Qty] (Result: 1,450.00)"
            ColumnType.SELECTABLE -> {
                column.options.firstOrNull()?.label ?: "Option 1"
            }
            ColumnType.CHECKBOX -> "✓ Checked"
        }
    }
}
