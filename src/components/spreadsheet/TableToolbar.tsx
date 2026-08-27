import React, { useRef } from 'react';
import {
  TableItem,
  RowTheme,
  SummaryMethod,
} from '../../types';
import {
  Plus,
  Search,
  Download,
  Upload,
  Palette,
  RotateCcw,
  History,
  Trash2,
  TableProperties,
} from 'lucide-react';
import { CsvHelper } from '../../utils/csvHelper';

interface TableToolbarProps {
  table: TableItem;
  searchQuery: string;
  onSearchChange: (q: string) => void;
  onAddRow: () => void;
  onAddColumn: () => void;
  onUpdateTable: (tbl: TableItem) => void;
  onOpenHistory: () => void;
  onOpenColumnRecovery: () => void;
  onDeleteTable: () => void;
  onImportCsv: (records: any[]) => void;
  records: any[];
}

export const TableToolbar: React.FC<TableToolbarProps> = ({
  table,
  searchQuery,
  onSearchChange,
  onAddRow,
  onAddColumn,
  onUpdateTable,
  onOpenHistory,
  onOpenColumnRecovery,
  onDeleteTable,
  onImportCsv,
  records,
}) => {
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleExportCsv = () => {
    const csvData = CsvHelper.exportToCsv(table.columns, records);
    CsvHelper.downloadCsv(table.name || 'miyawa_export', csvData);
  };

  const handleCsvFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = (event) => {
      const text = event.target?.result as string;
      if (text) {
        const { headers, rows } = CsvHelper.parseCsv(text);
        if (rows.length > 0) {
          // Map CSV rows into records based on column indexes
          const importedRecords = rows.map((rowArr, i) => {
            const values: Record<string, string> = {};
            table.columns.forEach((col, cIdx) => {
              values[col.id] = rowArr[cIdx] || '';
            });
            return values;
          });
          onImportCsv(importedRecords);
        }
      }
    };
    reader.readAsText(file);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  return (
    <div className="flex flex-wrap items-center justify-between gap-3 p-3 bg-white dark:bg-slate-900 border-b border-slate-200 dark:border-slate-800">
      {/* Left side: Table info & Quick Actions */}
      <div className="flex flex-wrap items-center gap-2">
        <div className="flex items-center gap-2">
          <input
            type="text"
            value={table.name}
            onChange={(e) => onUpdateTable({ ...table, name: e.target.value })}
            className="font-black text-lg bg-transparent border-b border-transparent hover:border-slate-300 dark:hover:border-slate-700 focus:border-emerald-500 outline-none text-slate-900 dark:text-white px-1"
          />
          <span className="text-xs px-2 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-500 dark:text-slate-400 font-semibold">
            {records.length} records
          </span>
        </div>

        <div className="h-4 w-px bg-slate-200 dark:bg-slate-700 mx-1 hidden sm:block" />

        {/* Add Row Button */}
        {!table.hideAddRowButton && (
          <button
            onClick={onAddRow}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-sm shadow-emerald-600/20 active:scale-95 transition-all"
          >
            <Plus className="w-3.5 h-3.5" />
            <span>Add Row</span>
          </button>
        )}

        {/* Add Column Button */}
        <button
          onClick={onAddColumn}
          className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold border border-slate-200 dark:border-slate-700 active:scale-95 transition-all"
        >
          <Plus className="w-3.5 h-3.5" />
          <span>Add Column</span>
        </button>
      </div>

      {/* Right side: Search, Theme, CSV, Column Recovery, History */}
      <div className="flex flex-wrap items-center gap-2">
        {/* Search */}
        <div className="relative">
          <Search className="w-3.5 h-3.5 absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
            placeholder="Search records..."
            className="pl-8 pr-3 py-1.5 rounded-xl text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:outline-none focus:ring-2 focus:ring-emerald-500 w-36 sm:w-44"
          />
        </div>

        {/* Theme Selector */}
        <div className="flex items-center gap-1">
          <Palette className="w-3.5 h-3.5 text-slate-400 hidden sm:block" />
          <select
            value={table.rowTheme || 'DEFAULT'}
            onChange={(e) => onUpdateTable({ ...table, rowTheme: e.target.value as RowTheme })}
            className="px-2 py-1.5 rounded-xl text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300 outline-none cursor-pointer"
            title="Row Styling Theme"
          >
            <option value="DEFAULT">Theme: Default</option>
            <option value="ZEBRA">Theme: Zebra</option>
            <option value="MINT">Theme: Mint Fresh</option>
            <option value="AZURE">Theme: Azure Blue</option>
            <option value="CREAM">Theme: Warm Cream</option>
            <option value="SLATE">Theme: Modern Slate</option>
            <option value="LAVENDER">Theme: Soft Lavender</option>
            <option value="SUNSET">Theme: Amber Sunset</option>
            <option value="HIGH_CONTRAST">Theme: High Contrast</option>
          </select>
        </div>

        {/* CSV Export & Import */}
        <button
          onClick={handleExportCsv}
          className="p-1.5 rounded-xl bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-600 dark:text-slate-300 border border-slate-200 dark:border-slate-700 transition-colors"
          title="Export as CSV"
        >
          <Download className="w-4 h-4" />
        </button>

        <label
          className="p-1.5 rounded-xl bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-600 dark:text-slate-300 border border-slate-200 dark:border-slate-700 transition-colors cursor-pointer"
          title="Import CSV"
        >
          <Upload className="w-4 h-4" />
          <input
            type="file"
            ref={fileInputRef}
            accept=".csv,.txt"
            onChange={handleCsvFileChange}
            className="hidden"
          />
        </label>

        {/* Deleted Column Recovery */}
        {(table.deletedColumns || []).length > 0 && (
          <button
            onClick={onOpenColumnRecovery}
            className="flex items-center gap-1 px-2 py-1.5 rounded-xl bg-amber-50 dark:bg-amber-950/50 border border-amber-300 dark:border-amber-800 text-amber-700 dark:text-amber-300 text-xs font-bold hover:scale-105 transition-all"
            title="Restore Deleted Columns"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            <span>Restore Col ({(table.deletedColumns || []).length})</span>
          </button>
        )}

        {/* History */}
        <button
          onClick={onOpenHistory}
          className="p-1.5 rounded-xl bg-slate-50 dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-600 dark:text-slate-300 border border-slate-200 dark:border-slate-700 transition-colors"
          title="File History Timeline"
        >
          <History className="w-4 h-4" />
        </button>

        {/* Delete Table */}
        <button
          onClick={() => {
            if (confirm(`Move "${table.name}" to Recycle Bin?`)) {
              onDeleteTable();
            }
          }}
          className="p-1.5 rounded-xl hover:bg-rose-50 dark:hover:bg-rose-950/40 text-slate-400 hover:text-rose-600 transition-colors"
          title="Move Table to Trash"
        >
          <Trash2 className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
};
