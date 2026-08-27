import React, { useState } from 'react';
import { TableItem, RecordItem, ColumnDef, ColumnType } from '../types';
import { TableToolbar } from '../components/spreadsheet/TableToolbar';
import { SpreadsheetTable } from '../components/spreadsheet/SpreadsheetTable';
import { ColumnRecoveryModal } from '../components/spreadsheet/ColumnRecoveryModal';
import { FileHistoryModal } from '../components/history/FileHistoryModal';
import { Plus, X } from 'lucide-react';

interface SpreadsheetPageProps {
  table: TableItem;
  records: RecordItem[];
  fileHistory: any[];
  searchQuery: string;
  onSearchChange: (q: string) => void;
  onUpdateTable: (tbl: TableItem) => void;
  onAddRow: () => void;
  onAddColumn: (col: ColumnDef) => void;
  onUpdateColumn: (col: ColumnDef) => void;
  onDeleteColumn: (colId: string) => void;
  onRestoreColumn: (backupId: string) => void;
  onUpdateCell: (recId: string, colId: string, val: string) => void;
  onDeleteRow: (recId: string) => void;
  onDeleteTable: () => void;
  onImportCsv: (records: any[]) => void;
}

export const SpreadsheetPage: React.FC<SpreadsheetPageProps> = ({
  table,
  records,
  fileHistory,
  searchQuery,
  onSearchChange,
  onUpdateTable,
  onAddRow,
  onAddColumn,
  onUpdateColumn,
  onDeleteColumn,
  onRestoreColumn,
  onUpdateCell,
  onDeleteRow,
  onDeleteTable,
  onImportCsv,
}) => {
  const [isColumnRecoveryOpen, setIsColumnRecoveryOpen] = useState(false);
  const [isFileHistoryOpen, setIsFileHistoryOpen] = useState(false);
  const [isAddColumnModalOpen, setIsAddColumnModalOpen] = useState(false);

  // New Column form state
  const [newColName, setNewColName] = useState('');
  const [newColType, setNewColType] = useState<ColumnType>('TEXT');
  const [newColCalendar, setNewColCalendar] = useState<'ETHIOPIAN' | 'GREGORIAN'>('ETHIOPIAN');

  const handleCreateColumn = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newColName.trim()) return;

    const newCol: ColumnDef = {
      id: 'col_' + Math.random().toString(36).substring(2, 8),
      name: newColName.trim(),
      type: newColType,
      widthDp: newColType === 'DATE' ? 140 : 130,
      calendarType: newColType === 'DATE' ? newColCalendar : undefined,
      textAlign: newColType === 'NUMBER' || newColType === 'AMOUNT' ? 'RIGHT' : 'LEFT',
      currencySymbol: newColType === 'AMOUNT' ? 'ETB ' : undefined,
    };

    onAddColumn(newCol);
    setNewColName('');
    setIsAddColumnModalOpen(false);
  };

  return (
    <div className="flex-1 flex flex-col h-[calc(100vh-57px)] overflow-hidden">
      {/* Top Toolbar */}
      <TableToolbar
        table={table}
        searchQuery={searchQuery}
        onSearchChange={onSearchChange}
        onAddRow={onAddRow}
        onAddColumn={() => setIsAddColumnModalOpen(true)}
        onUpdateTable={onUpdateTable}
        onOpenHistory={() => setIsFileHistoryOpen(true)}
        onOpenColumnRecovery={() => setIsColumnRecoveryOpen(true)}
        onDeleteTable={onDeleteTable}
        onImportCsv={onImportCsv}
        records={records}
      />

      {/* Spreadsheet Grid Container */}
      <SpreadsheetTable
        table={table}
        records={records}
        searchQuery={searchQuery}
        onUpdateTable={onUpdateTable}
        onUpdateColumn={onUpdateColumn}
        onDeleteColumn={onDeleteColumn}
        onUpdateCell={onUpdateCell}
        onDeleteRow={onDeleteRow}
        onAddRow={onAddRow}
      />

      {/* Add Column Modal */}
      {isAddColumnModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-sm animate-in fade-in">
          <div className="w-full max-w-sm bg-white dark:bg-slate-900 rounded-3xl shadow-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
            <div className="p-4 bg-slate-100 dark:bg-slate-800 flex items-center justify-between border-b border-slate-200 dark:border-slate-700">
              <h3 className="font-bold text-sm text-slate-800 dark:text-slate-100">
                Add New Column
              </h3>
              <button
                onClick={() => setIsAddColumnModalOpen(false)}
                className="p-1 rounded-lg text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <form onSubmit={handleCreateColumn} className="p-5 space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                  Column Name
                </label>
                <input
                  type="text"
                  required
                  autoFocus
                  value={newColName}
                  onChange={(e) => setNewColName(e.target.value)}
                  placeholder="e.g. Batch Number, Price, Notes"
                  className="w-full px-3 py-2 rounded-xl text-sm bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:outline-none focus:ring-2 focus:ring-emerald-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                  Data Type
                </label>
                <select
                  value={newColType}
                  onChange={(e) => setNewColType(e.target.value as ColumnType)}
                  className="w-full px-3 py-2 rounded-xl text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:ring-2 focus:ring-emerald-500 outline-none"
                >
                  <option value="TEXT">Text (Standard)</option>
                  <option value="NUMBER">Number</option>
                  <option value="AMOUNT">Currency (ETB)</option>
                  <option value="DATE">Date</option>
                  <option value="FORMULA">Formula</option>
                  <option value="SELECTABLE">Dropdown Selection</option>
                  <option value="CHECKBOX">Checkbox</option>
                </select>
              </div>

              {newColType === 'DATE' && (
                <div>
                  <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                    Date Picker Style
                  </label>
                  <div className="flex gap-2">
                    <button
                      type="button"
                      onClick={() => setNewColCalendar('ETHIOPIAN')}
                      className={`flex-1 py-1.5 text-xs rounded-xl font-bold transition-all ${
                        newColCalendar === 'ETHIOPIAN'
                          ? 'bg-emerald-600 text-white shadow-sm'
                          : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
                      }`}
                    >
                      🇪🇹 Ethiopian (13-mo)
                    </button>
                    <button
                      type="button"
                      onClick={() => setNewColCalendar('GREGORIAN')}
                      className={`flex-1 py-1.5 text-xs rounded-xl font-bold transition-all ${
                        newColCalendar === 'GREGORIAN'
                          ? 'bg-emerald-600 text-white shadow-sm'
                          : 'bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300'
                      }`}
                    >
                      🌐 Gregorian
                    </button>
                  </div>
                </div>
              )}

              <div className="pt-2 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setIsAddColumnModalOpen(false)}
                  className="px-3 py-1.5 text-xs font-semibold text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-xl"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-1.5 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold rounded-xl shadow-md shadow-emerald-600/20"
                >
                  Create Column
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Column Recovery Modal */}
      <ColumnRecoveryModal
        isOpen={isColumnRecoveryOpen}
        onClose={() => setIsColumnRecoveryOpen(false)}
        deletedColumns={table.deletedColumns || []}
        onRestore={onRestoreColumn}
      />

      {/* File History Audit Log Modal */}
      <FileHistoryModal
        isOpen={isFileHistoryOpen}
        onClose={() => setIsFileHistoryOpen(false)}
        history={fileHistory}
        tableName={table.name}
      />
    </div>
  );
};
