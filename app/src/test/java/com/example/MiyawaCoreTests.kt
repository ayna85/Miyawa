package com.example

import com.example.model.CalendarType
import com.example.model.ColumnDef
import com.example.model.ColumnType
import com.example.model.RecordItem
import com.example.model.SelectableOption
import com.example.model.TextAlign
import com.example.utils.CsvHelper
import com.example.utils.EthiopianCalendarHelper
import com.example.utils.FormulaEvaluator
import com.example.utils.NumberFormatter
import org.junit.Assert.*
import org.junit.Test

class MiyawaCoreTests {

    @Test
    fun testEthiopianCalendarConversions() {
        // Test Ethiopian to Gregorian to Ethiopian roundtrip
        val eYear = 2018
        val eMonth = 12
        val eDay = 19

        val (gy, gm, gd) = EthiopianCalendarHelper.ethiopianToGregorian(eYear, eMonth, eDay)
        val (backEy, backEm, backEd) = EthiopianCalendarHelper.gregorianToEthiopian(gy, gm, gd)

        assertEquals(eYear, backEy)
        assertEquals(eMonth, backEm)
        assertEquals(eDay, backEd)

        // Test month naming (English & Amharic)
        assertEquals("Meskerem", EthiopianCalendarHelper.getMonthName(1, amharic = false))
        assertEquals("መስከረም", EthiopianCalendarHelper.getMonthName(1, amharic = true))
        assertEquals("Pagume", EthiopianCalendarHelper.getMonthName(13, amharic = false))
        assertEquals("ጳጉሜ", EthiopianCalendarHelper.getMonthName(13, amharic = true))

        // Test formatting
        val formatted = EthiopianCalendarHelper.formatEthiopian(2018, 1, 1, "DD/MM/YYYY")
        assertEquals("01/01/2018 E.C.", formatted)
    }

    @Test
    fun testFormulaEvaluatorCalculations() {
        val columns = listOf(
            ColumnDef(id = "col_price", name = "Price", type = ColumnType.AMOUNT),
            ColumnDef(id = "col_qty", name = "Quantity", type = ColumnType.NUMBER),
            ColumnDef(id = "col_tax", name = "TaxRate", type = ColumnType.NUMBER),
            ColumnDef(id = "col_total", name = "Total", type = ColumnType.FORMULA, formula = "([Price] * [Quantity]) * (1 + [TaxRate])")
        )

        val rowValues = mapOf(
            "col_price" to "$100.00",
            "col_qty" to "5",
            "col_tax" to "0.15"
        )

        val result = FormulaEvaluator.evaluate("([Price] * [Quantity]) * (1 + [TaxRate])", rowValues, columns)
        val numResult = result.toDoubleOrNull()
        assertNotNull(numResult)
        assertEquals(575.0, numResult!!, 0.001)
    }

    @Test
    fun testNumberAndCurrencyFormatting() {
        val numCol = ColumnDef(
            id = "col_num",
            name = "NumberCol",
            type = ColumnType.NUMBER,
            numberDecimals = 2,
            thousandSeparator = true
        )
        val formattedNum = NumberFormatter.formatNumber("1234567.891", numCol)
        assertEquals("1,234,567.89", formattedNum)

        val amtCol = ColumnDef(
            id = "col_amt",
            name = "AmountCol",
            type = ColumnType.AMOUNT,
            currencySymbol = "ETB",
            numberDecimals = 2,
            thousandSeparator = true
        )
        val formattedAmt = NumberFormatter.formatNumber("5000", amtCol)
        assertEquals("ETB 5,000.00", formattedAmt)
    }

    @Test
    fun testCsvImportAndExport() {
        val columns = listOf(
            ColumnDef(id = "col_1", name = "Product", type = ColumnType.TEXT),
            ColumnDef(id = "col_2", name = "Price", type = ColumnType.AMOUNT, currencySymbol = "$"),
            ColumnDef(id = "col_3", name = "InStock", type = ColumnType.CHECKBOX)
        )

        val records = listOf(
            RecordItem(id = "r1", tableId = "t1", userId = "u1", values = mapOf("col_1" to "Laptop", "col_2" to "$1,200.00", "col_3" to "true")),
            RecordItem(id = "r2", tableId = "t1", userId = "u1", values = mapOf("col_1" to "Mouse", "col_2" to "$25.00", "col_3" to "false"))
        )

        val csv = CsvHelper.exportToCsv(columns, records)
        assertTrue(csv.contains("Product,Price,InStock"))
        assertTrue(csv.contains("Laptop"))
        assertTrue(csv.contains("Mouse"))

        // Test parsing back
        val (parsedCols, parsedRows) = CsvHelper.parseCsv(csv)
        assertEquals(3, parsedCols.size)
        assertEquals("Product", parsedCols[0].name)
        assertEquals("Price", parsedCols[1].name)
        assertEquals("InStock", parsedCols[2].name)
        assertEquals(2, parsedRows.size)
    }
}
