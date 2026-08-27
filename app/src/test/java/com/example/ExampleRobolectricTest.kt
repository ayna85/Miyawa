package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.JsonAdapters
import com.example.data.local.RecordEntity
import com.example.data.local.TableEntity
import com.example.model.ColumnDef
import com.example.model.ColumnType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var db: AppDatabase

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Miyawa", appName)
  }

  @Test
  fun `test table and record persistence`() = runBlocking {
    val tableDao = db.tableDao()
    val recordDao = db.recordDao()

    val columns = listOf(
      ColumnDef(id = "col_name", name = "Full Name", type = ColumnType.TEXT),
      ColumnDef(id = "col_balance", name = "Balance", type = ColumnType.AMOUNT, currencySymbol = "$")
    )

    val table = TableEntity(
      tableId = "tbl_test_1",
      userId = "user_123",
      name = "Customers",
      description = "Customer records",
      colorHex = "#2563EB",
      columnsJson = JsonAdapters.columnsToJson(columns),
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis()
    )

    tableDao.insertTable(table)

    val fetchedTable = tableDao.getTableByIdDirect("tbl_test_1", "user_123")
    assertNotNull(fetchedTable)
    assertEquals("Customers", fetchedTable?.name)

    val record = RecordEntity(
      recordId = "rec_test_1",
      tableId = "tbl_test_1",
      userId = "user_123",
      valuesJson = JsonAdapters.valuesMapToJson(mapOf("col_name" to "Abebe Bikila", "col_balance" to "1500.00")),
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis()
    )

    recordDao.insertRecord(record)

    val records = recordDao.getRecordsForTableDirect("tbl_test_1", "user_123")
    assertEquals(1, records.size)
    val parsedVals = JsonAdapters.valuesMapFromJson(records[0].valuesJson)
    assertEquals("Abebe Bikila", parsedVals["col_name"])
  }
}
