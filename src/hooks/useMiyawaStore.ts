import { useState, useEffect, useCallback } from 'react';
import {
  TableItem,
  RecordItem,
  ColumnDef,
  ColumnType,
  FolderItem,
  FileHistoryItem,
  DeletedColumnBackup,
  SummaryMethod,
  RowTheme,
  UserAccount,
} from '../types';
import { IndexedDbService } from '../services/database/indexedDb';
import { SyncEngine } from '../services/sync/syncEngine';
import { FormulaEvaluator } from '../utils/formulaEvaluator';
import { EthiopianCalendarHelper } from '../utils/ethiopianCalendar';

export function useMiyawaStore(user: UserAccount | null) {
  const [tables, setTables] = useState<TableItem[]>([]);
  const [activeTableId, setActiveTableId] = useState<string | null>(null);
  const [activeTable, setActiveTable] = useState<TableItem | null>(null);
  const [records, setRecords] = useState<RecordItem[]>([]);
  const [folders, setFolders] = useState<FolderItem[]>([]);
  const [recycleBin, setRecycleBin] = useState<any[]>([]);
  const [fileHistory, setFileHistory] = useState<FileHistoryItem[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [activeTab, setActiveTab] = useState<'MY_TABLES' | 'ARCHIVED' | 'TRASH'>('MY_TABLES');

  const syncEngine = SyncEngine.getInstance();

  // Load user data on auth
  const loadData = useCallback(async () => {
    if (!user) {
      setTables([]);
      setRecords([]);
      setFolders([]);
      setIsLoading(false);
      return;
    }

    setIsLoading(true);
    syncEngine.init(user.uid);

    try {
      let loadedTables = await IndexedDbService.getTables(user.uid);
      let loadedFolders = await IndexedDbService.getFolders(user.uid);
      const binItems = await IndexedDbService.getRecycleBinItems(user.uid);

      // Initialize default protected Backups folder if absent
      if (!loadedFolders.some((f) => f.name === 'Backups')) {
        const backupFolder: FolderItem = {
          id: 'folder_backups_protected',
          userId: user.uid,
          name: 'Backups',
          colorHex: '#0284c7',
          icon: 'shield',
          isProtected: true,
          createdAt: Date.now(),
          updatedAt: Date.now(),
          isDeleted: false,
        };
        await IndexedDbService.saveFolder(backupFolder);
        await syncEngine.enqueue('folders', backupFolder.id, 'SET', backupFolder);
        loadedFolders = [backupFolder, ...loadedFolders];
      }

      // Initialize default MA'ED Salt template if user has zero tables
      if (loadedTables.length === 0) {
        const defaultSaltTable = createMaedSaltTableItem(user.uid);
        await IndexedDbService.saveTable(defaultSaltTable);
        await syncEngine.enqueue('files', defaultSaltTable.id, 'SET', defaultSaltTable);

        // Add sample initial production batch records
        const sampleRecords = createSampleSaltRecords(defaultSaltTable.id, user.uid, defaultSaltTable.columns);
        await IndexedDbService.saveRecordsBatch(sampleRecords);
        for (const r of sampleRecords) {
          await syncEngine.enqueue('records', r.id, 'SET', r);
        }

        loadedTables = [defaultSaltTable];
      }

      setTables(loadedTables);
      setFolders(loadedFolders);
      setRecycleBin(binItems);
    } catch (e) {
      console.error('Error loading data:', e);
    } finally {
      setIsLoading(false);
    }
  }, [user]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  // Load records and history when active table changes
  useEffect(() => {
    if (!activeTableId) {
      setActiveTable(null);
      setRecords([]);
      setFileHistory([]);
      return;
    }

    const tbl = tables.find((t) => t.id === activeTableId) || null;
    setActiveTable(tbl);

    if (tbl) {
      IndexedDbService.getRecordsForTable(tbl.id).then(setRecords);
      IndexedDbService.getFileHistory(tbl.id).then(setFileHistory);
    }
  }, [activeTableId, tables]);

  // === TABLE OPERATIONS ===
  const createTable = async (
    name: string,
    description = '',
    colorHex = '#16a34a',
    columns?: ColumnDef[],
    folderId?: string | null
  ): Promise<TableItem> => {
    if (!user) throw new Error('Not authenticated');

    const defaultCols: ColumnDef[] = columns || [
      { id: 'col_date', name: 'Date', type: 'DATE', widthDp: 140, calendarType: 'ETHIOPIAN' },
      { id: 'col_desc', name: 'Description', type: 'TEXT', widthDp: 180 },
      { id: 'col_qty', name: 'Quantity', type: 'NUMBER', widthDp: 120, aggregationType: 'SUM' },
      { id: 'col_price', name: 'Unit Price', type: 'AMOUNT', widthDp: 130, currencySymbol: 'ETB ' },
      { id: 'col_total', name: 'Total', type: 'FORMULA', widthDp: 140, formula: '[Quantity] * [Unit Price]', aggregationType: 'SUM' },
    ];

    const newTable: TableItem = {
      id: 'tbl_' + Math.random().toString(36).substring(2, 10),
      userId: user.uid,
      folderId: folderId || null,
      name: name.trim() || 'New Spreadsheet',
      description,
      colorHex,
      icon: 'table',
      columns: defaultCols,
      rowHeightDp: 48,
      rowTheme: 'DEFAULT',
      hideAddRowButton: false,
      showFooterSummary: true,
      summaryMethod: 'SUM',
      deletedColumns: [],
      isArchived: false,
      isDeleted: false,
      createdAt: Date.now(),
      updatedAt: Date.now(),
      recordCount: 0,
      version: 1,
    };

    await IndexedDbService.saveTable(newTable);
    await syncEngine.enqueue('files', newTable.id, 'SET', newTable);

    // Add History
    await addHistory(newTable.id, 'CREATE', `Created spreadsheet "${newTable.name}"`);

    setTables((prev) => [newTable, ...prev]);
    return newTable;
  };

  const createSaltTable = async (): Promise<TableItem> => {
    if (!user) throw new Error('Not authenticated');
    const saltTable = createMaedSaltTableItem(user.uid);
    await IndexedDbService.saveTable(saltTable);
    await syncEngine.enqueue('files', saltTable.id, 'SET', saltTable);

    const sampleRecords = createSampleSaltRecords(saltTable.id, user.uid, saltTable.columns);
    await IndexedDbService.saveRecordsBatch(sampleRecords);
    for (const r of sampleRecords) {
      await syncEngine.enqueue('records', r.id, 'SET', r);
    }

    await addHistory(saltTable.id, 'CREATE', 'Created MA\'ED Salt Production Preset Table');
    setTables((prev) => [saltTable, ...prev]);
    return saltTable;
  };

  const updateTable = async (updated: TableItem) => {
    const tableWithMeta: TableItem = {
      ...updated,
      updatedAt: Date.now(),
      version: (updated.version || 1) + 1,
    };

    await IndexedDbService.saveTable(tableWithMeta);
    await syncEngine.enqueue('files', tableWithMeta.id, 'UPDATE', tableWithMeta);

    setTables((prev) => prev.map((t) => (t.id === tableWithMeta.id ? tableWithMeta : t)));
    if (activeTableId === tableWithMeta.id) {
      setActiveTable(tableWithMeta);
    }
  };

  const softDeleteTable = async (tableId: string) => {
    if (!user) return;
    const table = tables.find((t) => t.id === tableId);
    if (!table) return;

    const deletedTable: TableItem = {
      ...table,
      isDeleted: true,
      deletedAt: Date.now(),
      updatedAt: Date.now(),
    };

    // Save to recycle bin store
    const binItem = {
      id: `bin_${table.id}`,
      userId: user.uid,
      itemType: 'table',
      originalItem: table,
      deletedAt: Date.now(),
    };

    await IndexedDbService.saveTable(deletedTable);
    await IndexedDbService.saveRecycleBinItem(binItem);

    await syncEngine.enqueue('files', table.id, 'UPDATE', deletedTable);
    await syncEngine.enqueue('recycleBin', binItem.id, 'SET', binItem);
    await addHistory(table.id, 'DELETE', `Moved table "${table.name}" to Recycle Bin`);

    setTables((prev) => prev.filter((t) => t.id !== tableId));
    setRecycleBin((prev) => [binItem, ...prev]);
    if (activeTableId === tableId) {
      setActiveTableId(null);
    }
  };

  const restoreFromRecycleBin = async (binItemId: string) => {
    if (!user) return;
    const item = recycleBin.find((b) => b.id === binItemId);
    if (!item) return;

    if (item.itemType === 'table') {
      const restored: TableItem = {
        ...item.originalItem,
        isDeleted: false,
        deletedAt: null,
        updatedAt: Date.now(),
      };

      await IndexedDbService.saveTable(restored);
      await IndexedDbService.removeRecycleBinItem(binItemId);

      await syncEngine.enqueue('files', restored.id, 'UPDATE', restored);
      await syncEngine.enqueue('recycleBin', binItemId, 'DELETE', { id: binItemId });
      await addHistory(restored.id, 'RESTORE', `Restored table "${restored.name}" from Recycle Bin`);

      setTables((prev) => [restored, ...prev]);
      setRecycleBin((prev) => prev.filter((b) => b.id !== binItemId));
    }
  };

  // === COLUMN OPERATIONS ===
  const addColumn = async (column: ColumnDef) => {
    if (!activeTable) return;
    const updatedCols = [...activeTable.columns, column];
    await updateTable({
      ...activeTable,
      columns: updatedCols,
    });
    await addHistory(activeTable.id, 'COLUMN_EDIT', `Added column "${column.name}"`);
  };

  const updateColumn = async (column: ColumnDef) => {
    if (!activeTable) return;
    const updatedCols = activeTable.columns.map((c) => (c.id === column.id ? column : c));
    await updateTable({
      ...activeTable,
      columns: updatedCols,
    });
  };

  const deleteColumn = async (columnId: string) => {
    if (!activeTable) return;
    const targetCol = activeTable.columns.find((c) => c.id === columnId);
    if (!targetCol) return;

    // Backup column values in table history
    const rowValuesMap: Record<string, string> = {};
    for (const r of records) {
      if (r.values[columnId] !== undefined) {
        rowValuesMap[r.id] = r.values[columnId];
      }
    }

    const backup: DeletedColumnBackup = {
      id: 'del_col_' + Date.now(),
      column: targetCol,
      deletedAt: Date.now(),
      rowValues: rowValuesMap,
    };

    const remainingCols = activeTable.columns.filter((c) => c.id !== columnId);
    const updatedBackups = [backup, ...(activeTable.deletedColumns || [])];

    await updateTable({
      ...activeTable,
      columns: remainingCols,
      deletedColumns: updatedBackups,
    });

    await addHistory(activeTable.id, 'COLUMN_EDIT', `Deleted column "${targetCol.name}" (can be restored)`);
  };

  const restoreColumn = async (backupId: string) => {
    if (!activeTable) return;
    const backup = (activeTable.deletedColumns || []).find((b) => b.id === backupId);
    if (!backup) return;

    const restoredCols = [...activeTable.columns, backup.column];
    const remainingBackups = activeTable.deletedColumns.filter((b) => b.id !== backupId);

    // Restore cell values to active records
    const updatedRecords = records.map((r) => {
      if (backup.rowValues[r.id] !== undefined) {
        return {
          ...r,
          values: { ...r.values, [backup.column.id]: backup.rowValues[r.id] },
          updatedAt: Date.now(),
        };
      }
      return r;
    });

    await updateTable({
      ...activeTable,
      columns: restoredCols,
      deletedColumns: remainingBackups,
    });

    await IndexedDbService.saveRecordsBatch(updatedRecords);
    for (const r of updatedRecords) {
      await syncEngine.enqueue('records', r.id, 'UPDATE', r);
    }
    setRecords(updatedRecords);
    await addHistory(activeTable.id, 'COLUMN_EDIT', `Restored column "${backup.column.name}"`);
  };

  // === ROW / CELL OPERATIONS ===
  const addRow = async (initialValues: Record<string, string> = {}) => {
    if (!activeTable || !user) return;

    // Evaluate initial formulas
    const values = { ...initialValues };
    for (const col of activeTable.columns) {
      if (col.type === 'FORMULA' && col.formula) {
        values[col.id] = FormulaEvaluator.evaluate(col.formula, values, activeTable.columns);
      } else if (col.type === 'DATE' && !values[col.id]) {
        // Default to today in Ethiopian calendar if set to Ethiopian
        if (col.calendarType === 'ETHIOPIAN') {
          const eth = EthiopianCalendarHelper.getCurrentEthiopianDate();
          values[col.id] = EthiopianCalendarHelper.formatEthiopian(eth.year, eth.month, eth.day);
        } else {
          values[col.id] = new Date().toISOString().split('T')[0];
        }
      }
    }

    const newRecord: RecordItem = {
      id: 'rec_' + Math.random().toString(36).substring(2, 10),
      tableId: activeTable.id,
      userId: user.uid,
      values,
      createdAt: Date.now(),
      updatedAt: Date.now(),
      isDeleted: false,
      version: 1,
    };

    await IndexedDbService.saveRecord(newRecord);
    await syncEngine.enqueue('records', newRecord.id, 'SET', newRecord);

    const newRecords = [...records, newRecord];
    setRecords(newRecords);

    // Update table record count
    await updateTable({
      ...activeTable,
      recordCount: newRecords.length,
    });
  };

  const updateCell = async (recordId: string, columnId: string, value: string) => {
    if (!activeTable) return;

    const targetRecord = records.find((r) => r.id === recordId);
    if (!targetRecord) return;

    const updatedValues = { ...targetRecord.values, [columnId]: value };

    // Re-evaluate any formula columns that depend on this row
    for (const col of activeTable.columns) {
      if (col.type === 'FORMULA' && col.formula) {
        updatedValues[col.id] = FormulaEvaluator.evaluate(col.formula, updatedValues, activeTable.columns);
      }
    }

    const updatedRecord: RecordItem = {
      ...targetRecord,
      values: updatedValues,
      updatedAt: Date.now(),
      version: (targetRecord.version || 1) + 1,
    };

    await IndexedDbService.saveRecord(updatedRecord);
    await syncEngine.enqueue('records', updatedRecord.id, 'UPDATE', updatedRecord);

    setRecords((prev) => prev.map((r) => (r.id === recordId ? updatedRecord : r)));
  };

  const deleteRow = async (recordId: string) => {
    if (!activeTable) return;

    await IndexedDbService.deleteRecord(recordId);
    await syncEngine.enqueue('records', recordId, 'DELETE', { id: recordId });

    const newRecords = records.filter((r) => r.id !== recordId);
    setRecords(newRecords);

    await updateTable({
      ...activeTable,
      recordCount: newRecords.length,
    });
  };

  // === FILE HISTORY ===
  const addHistory = async (tableId: string, action: any, description: string) => {
    if (!user) return;
    const item: FileHistoryItem = {
      id: 'hist_' + Date.now() + '_' + Math.random().toString(36).substring(2, 6),
      tableId,
      userId: user.uid,
      action,
      description,
      timestamp: Date.now(),
      version: Date.now(),
      deviceId: syncEngine.getDeviceId(),
    };
    await IndexedDbService.addFileHistory(item);
    await syncEngine.enqueue('fileHistory', item.id, 'SET', item);
    setFileHistory((prev) => [item, ...prev]);
  };

  return {
    tables,
    activeTable,
    activeTableId,
    records,
    folders,
    recycleBin,
    fileHistory,
    isLoading,
    searchQuery,
    setSearchQuery,
    activeTab,
    setActiveTab,
    setActiveTableId,
    createTable,
    createSaltTable,
    updateTable,
    softDeleteTable,
    restoreFromRecycleBin,
    addColumn,
    updateColumn,
    deleteColumn,
    restoreColumn,
    addRow,
    updateCell,
    deleteRow,
    loadData,
  };
}

// Helper: MA'ED Salt Factory default template
function createMaedSaltTableItem(userId: string): TableItem {
  const saltCols: ColumnDef[] = [
    {
      id: 'col_date',
      name: 'Date (ቀን)',
      type: 'DATE',
      widthDp: 140,
      calendarType: 'ETHIOPIAN',
      textAlign: 'LEFT',
    },
    {
      id: 'col_batch',
      name: 'Batch No (ባች)',
      type: 'TEXT',
      widthDp: 120,
      textAlign: 'CENTER',
      isBold: true,
    },
    {
      id: 'col_product',
      name: 'Product (የምርት አይነት)',
      type: 'SELECTABLE',
      widthDp: 170,
      options: [
        { id: '1kg', label: '1kg Pure Table Salt', colorHex: '#16a34a' },
        { id: '500g', label: '500g Table Salt', colorHex: '#0d9488' },
        { id: '25kg', label: '25kg Commercial Bag', colorHex: '#2563eb' },
      ],
    },
    {
      id: 'col_qty',
      name: 'Quantity Bags (ብዛት)',
      type: 'NUMBER',
      widthDp: 140,
      textAlign: 'RIGHT',
      aggregationType: 'SUM',
      numberDecimals: 0,
      thousandSeparator: true,
    },
    {
      id: 'col_price',
      name: 'Unit Price ETB (ዋጋ)',
      type: 'AMOUNT',
      widthDp: 140,
      textAlign: 'RIGHT',
      currencySymbol: 'ETB ',
      numberDecimals: 2,
    },
    {
      id: 'col_total',
      name: 'Total ETB (ድምር)',
      type: 'FORMULA',
      widthDp: 150,
      textAlign: 'RIGHT',
      formula: '[Quantity Bags (ብዛት)] * [Unit Price ETB (ዋጋ)]',
      aggregationType: 'SUM',
      currencySymbol: 'ETB ',
      numberDecimals: 2,
      isBold: true,
    },
    {
      id: 'col_operator',
      name: 'Operator',
      type: 'TEXT',
      widthDp: 130,
      textAlign: 'LEFT',
    },
    {
      id: 'col_status',
      name: 'Status',
      type: 'SELECTABLE',
      widthDp: 140,
      options: [
        { id: 'packaged', label: 'Packaged', colorHex: '#16a34a' },
        { id: 'processing', label: 'Processing', colorHex: '#f59e0b' },
        { id: 'tested', label: 'Quality Tested', colorHex: '#3b82f6' },
      ],
    },
  ];

  return {
    id: 'tbl_maed_salt_production',
    userId,
    name: "MA'ED Salt Production (ማዕድ ጨው)",
    description: "Miyawa 3A Salt Operator Hiriya Abdii pure iodized salt production batch tracking",
    colorHex: '#16a34a',
    icon: 'salt',
    columns: saltCols,
    rowHeightDp: 48,
    rowTheme: 'DEFAULT',
    hideAddRowButton: false,
    showFooterSummary: true,
    summaryMethod: 'SUM',
    deletedColumns: [],
    isArchived: false,
    isDeleted: false,
    createdAt: Date.now(),
    updatedAt: Date.now(),
    recordCount: 3,
    version: 1,
  };
}

function createSampleSaltRecords(tableId: string, userId: string, cols: ColumnDef[]): RecordItem[] {
  const todayEth = EthiopianCalendarHelper.getCurrentEthiopianDate();
  const dateStr = EthiopianCalendarHelper.formatEthiopian(todayEth.year, todayEth.month, todayEth.day);

  return [
    {
      id: 'rec_salt_1',
      tableId,
      userId,
      values: {
        col_date: dateStr,
        col_batch: '3A-2026-08',
        col_product: '1kg Pure Table Salt',
        col_qty: '500',
        col_price: '45.00',
        col_total: '22500.00',
        col_operator: 'Hiriya Abdii',
        col_status: 'Packaged',
      },
      createdAt: Date.now() - 3600000 * 4,
      updatedAt: Date.now(),
      isDeleted: false,
      version: 1,
    },
    {
      id: 'rec_salt_2',
      tableId,
      userId,
      values: {
        col_date: dateStr,
        col_batch: '3A-2026-09',
        col_product: '500g Table Salt',
        col_qty: '1200',
        col_price: '25.00',
        col_total: '30000.00',
        col_operator: 'Hiriya Abdii',
        col_status: 'Quality Tested',
      },
      createdAt: Date.now() - 3600000 * 2,
      updatedAt: Date.now(),
      isDeleted: false,
      version: 1,
    },
    {
      id: 'rec_salt_3',
      tableId,
      userId,
      values: {
        col_date: dateStr,
        col_batch: '3A-2026-10',
        col_product: '25kg Commercial Bag',
        col_qty: '80',
        col_price: '950.00',
        col_total: '76000.00',
        col_operator: 'Hiriya Abdii',
        col_status: 'Processing',
      },
      createdAt: Date.now() - 1800000,
      updatedAt: Date.now(),
      isDeleted: false,
      version: 1,
    },
  ];
}
