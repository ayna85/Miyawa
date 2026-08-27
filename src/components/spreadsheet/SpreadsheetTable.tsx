import React, { useState, useMemo } from 'react';
import {
  TableItem,
  RecordItem,
  ColumnDef,
  SummaryMethod,
} from '../../types';
import { ColumnHeaderMenu } from './ColumnHeaderMenu';
import { CellEditor } from './CellEditor';
import { SummaryFooter } from './SummaryFooter';
import { EthiopianDatePickerModal } from '../calendar/EthiopianDatePickerModal';
import { Settings, Trash2, Plus } from 'lucide-react';

interface SpreadsheetTableProps {
  table: TableItem;
  records: RecordItem[];
  searchQuery: string;
  onUpdateTable: (tbl: TableItem) => void;
  onUpdateColumn: (col: ColumnDef) => void;
  onDeleteColumn: (colId: string) => void;
  onUpdateCell: (recId: string, colId: string, val: string) => void;
  onDeleteRow: (recId: string) => void;
  onAddRow: () => void;
}

export const SpreadsheetTable: React.FC<SpreadsheetTableProps> = ({
  table,
  records,
  searchQuery,
  onUpdateTable,
  onUpdateColumn,
  onDeleteColumn,
  onUpdateCell,
  onDeleteRow,
  onAddRow,
}) => {
  const [selectedColumnForMenu, setSelectedColumnForMenu] = useState<ColumnDef | null>(null);

  // Calendar Modal state
  const [calendarState, setCalendarState] = useState<{
    isOpen: boolean;
    column: ColumnDef | null;
    record: RecordItem | null;
    initialVal: string;
  }>({
    isOpen: false,
    column: null,
    record: null,
    initialVal: '',
  });

  // Filter records based on search query
  const filteredRecords = useMemo(() => {
    if (!searchQuery || !searchQuery.trim()) return records;
    const q = searchQuery.toLowerCase();
    return records.filter((r) =>
      Object.values(r.values).some((v) => String(v).toLowerCase().includes(q))
    );
  }, [records, searchQuery]);

  const handleOpenCalendar = (column: ColumnDef, record: RecordItem, currentVal: string) => {
    setCalendarState({
      isOpen: true,
      column,
      record,
      initialVal: currentVal,
    });
  };

  const handleApplyCalendarDate = (formattedDate: string) => {
    if (calendarState.column && calendarState.record) {
      onUpdateCell(calendarState.record.id, calendarState.column.id, formattedDate);
    }
  };

  // Row Theme styling generator
  const getRowBgClass = (index: number) => {
    const isEven = index % 2 === 0;
    switch (table.rowTheme) {
      case 'ZEBRA':
        return isEven
          ? 'bg-white dark:bg-slate-900'
          : 'bg-slate-50 dark:bg-slate-800/60';
      case 'MINT':
        return isEven
          ? 'bg-emerald-50/40 dark:bg-emerald-950/20'
          : 'bg-emerald-100/30 dark:bg-emerald-900/30';
      case 'AZURE':
        return isEven
          ? 'bg-sky-50/40 dark:bg-sky-950/20'
          : 'bg-sky-100/30 dark:bg-sky-900/30';
      case 'CREAM':
        return isEven
          ? 'bg-amber-50/40 dark:bg-amber-950/20'
          : 'bg-orange-50/50 dark:bg-amber-900/30';
      case 'SLATE':
        return isEven
          ? 'bg-slate-100/60 dark:bg-slate-800/80'
          : 'bg-slate-200/50 dark:bg-slate-800/40';
      case 'LAVENDER':
        return isEven
          ? 'bg-purple-50/40 dark:bg-purple-950/20'
          : 'bg-indigo-50/50 dark:bg-indigo-950/40';
      case 'SUNSET':
        return isEven
          ? 'bg-rose-50/40 dark:bg-rose-950/20'
          : 'bg-orange-50/50 dark:bg-orange-950/30';
      case 'HIGH_CONTRAST':
        return isEven
          ? 'bg-white dark:bg-black border-b border-black dark:border-white'
          : 'bg-slate-100 dark:bg-slate-900 border-b border-black dark:border-white';
      default:
        return 'bg-white dark:bg-slate-900 hover:bg-emerald-50/30 dark:hover:bg-emerald-950/20';
    }
  };

  return (
    <div className="flex-1 flex flex-col h-[calc(100vh-120px)] overflow-hidden bg-slate-100 dark:bg-slate-950">
      <div className="flex-1 overflow-auto relative">
        <div className="min-w-max">
          {/* HEADER ROW */}
          <div className="sticky top-0 z-20 flex bg-slate-200/90 dark:bg-slate-800/90 backdrop-blur border-b border-slate-300 dark:border-slate-700 shadow-sm font-semibold text-xs text-slate-700 dark:text-slate-300">
            {/* Row Number Column Header */}
            <div className="w-14 flex-shrink-0 flex items-center justify-center p-2.5 border-r border-slate-300 dark:border-slate-700 bg-slate-300/60 dark:bg-slate-800/60 text-slate-500">
              #
            </div>

            {/* Column Headers */}
            {table.columns.map((col) => (
              <div
                key={col.id}
                style={{ width: `${col.widthDp}px` }}
                className="flex-shrink-0 flex items-center justify-between p-2.5 border-r border-slate-300 dark:border-slate-700 group hover:bg-slate-300/40 dark:hover:bg-slate-700/60 transition-colors"
              >
                <span className="font-bold truncate" title={col.name}>
                  {col.name}
                </span>

                <button
                  type="button"
                  onClick={() => setSelectedColumnForMenu(col)}
                  className="p-1 rounded opacity-60 group-hover:opacity-100 hover:bg-slate-300 dark:hover:bg-slate-600 transition-all"
                  title="Column Settings"
                >
                  <Settings className="w-3.5 h-3.5" />
                </button>
              </div>
            ))}

            {/* Actions header spacer */}
            <div className="w-12 flex-shrink-0 p-2.5 border-r border-transparent" />
          </div>

          {/* TABLE BODY (DATA ROWS) */}
          <div className="divide-y divide-slate-200 dark:divide-slate-800">
            {filteredRecords.length === 0 ? (
              <div className="p-12 text-center text-slate-400">
                <p className="text-sm font-medium">No records match your view.</p>
                <button
                  onClick={onAddRow}
                  className="mt-3 inline-flex items-center gap-1.5 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-md shadow-emerald-600/20"
                >
                  <Plus className="w-4 h-4" />
                  <span>Add First Row</span>
                </button>
              </div>
            ) : (
              filteredRecords.map((record, rIdx) => {
                const rowClass = getRowBgClass(rIdx);

                return (
                  <div
                    key={record.id}
                    style={{ minHeight: `${table.rowHeightDp || 48}px` }}
                    className={`flex items-stretch transition-colors group ${rowClass}`}
                  >
                    {/* Row Index */}
                    <div className="w-14 flex-shrink-0 flex items-center justify-center border-r border-slate-200 dark:border-slate-800 text-[11px] font-mono text-slate-400 select-none bg-slate-50/50 dark:bg-slate-900/50">
                      {rIdx + 1}
                    </div>

                    {/* Cells */}
                    {table.columns.map((col) => (
                      <div
                        key={col.id}
                        style={{ width: `${col.widthDp}px` }}
                        className="flex-shrink-0 border-r border-slate-200 dark:border-slate-800 flex items-center relative"
                      >
                        <CellEditor
                          column={col}
                          record={record}
                          value={record.values[col.id] || ''}
                          onUpdate={(val) => onUpdateCell(record.id, col.id, val)}
                          onOpenCalendar={handleOpenCalendar}
                        />
                      </div>
                    ))}

                    {/* Delete Row Action */}
                    <div className="w-12 flex-shrink-0 flex items-center justify-center p-1 opacity-0 group-hover:opacity-100 transition-opacity">
                      <button
                        onClick={() => onDeleteRow(record.id)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/40 transition-colors"
                        title="Delete Row"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                );
              })
            )}
          </div>

          {/* SUMMARY FOOTER */}
          {table.showFooterSummary && (
            <SummaryFooter
              columns={table.columns}
              records={filteredRecords}
              summaryMethod={table.summaryMethod || 'SUM'}
              onSelectSummaryMethod={(m: SummaryMethod) =>
                onUpdateTable({ ...table, summaryMethod: m })
              }
            />
          )}
        </div>
      </div>

      {/* Column Header Settings Menu Modal */}
      {selectedColumnForMenu && (
        <ColumnHeaderMenu
          column={selectedColumnForMenu}
          isOpen={Boolean(selectedColumnForMenu)}
          onClose={() => setSelectedColumnForMenu(null)}
          onUpdate={onUpdateColumn}
          onDelete={() => onDeleteColumn(selectedColumnForMenu.id)}
          availableColumns={table.columns}
        />
      )}

      {/* Ethiopian Date Picker Modal */}
      <EthiopianDatePickerModal
        isOpen={calendarState.isOpen}
        onClose={() => setCalendarState((prev) => ({ ...prev, isOpen: false }))}
        initialDateStr={calendarState.initialVal}
        onSelectDate={handleApplyCalendarDate}
      />
    </div>
  );
};
