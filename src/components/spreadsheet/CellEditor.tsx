import React, { useState, useEffect } from 'react';
import { ColumnDef, RecordItem } from '../../types';
import { Calendar, Check, ChevronDown } from 'lucide-react';
import { EthiopianCalendarHelper } from '../../utils/ethiopianCalendar';

interface CellEditorProps {
  column: ColumnDef;
  record: RecordItem;
  value: string;
  onUpdate: (val: string) => void;
  onOpenCalendar: (col: ColumnDef, rec: RecordItem, currentVal: string) => void;
  isFormula?: boolean;
}

export const CellEditor: React.FC<CellEditorProps> = ({
  column,
  record,
  value,
  onUpdate,
  onOpenCalendar,
  isFormula = false,
}) => {
  const [isEditing, setIsEditing] = useState(false);
  const [tempVal, setTempVal] = useState(value);

  useEffect(() => {
    setTempVal(value);
  }, [value]);

  const handleBlur = () => {
    setIsEditing(false);
    if (tempVal !== value) {
      onUpdate(tempVal);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleBlur();
    } else if (e.key === 'Escape') {
      setTempVal(value);
      setIsEditing(false);
    }
  };

  // 1. DATE TYPE: shows date string with a prominent calendar icon
  if (column.type === 'DATE') {
    return (
      <div className="flex items-center justify-between w-full h-full px-2 py-1 group">
        <span className="text-xs truncate select-none">
          {value || <span className="text-slate-300 dark:text-slate-600 italic">Select Date</span>}
        </span>
        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            onOpenCalendar(column, record, value);
          }}
          className="p-1 rounded-md text-slate-400 group-hover:text-emerald-600 dark:group-hover:text-emerald-400 hover:bg-emerald-50 dark:hover:bg-emerald-950/60 transition-colors"
          title="Open Ethiopian Date Picker"
        >
          <Calendar className="w-3.5 h-3.5" />
        </button>
      </div>
    );
  }

  // 2. CHECKBOX TYPE
  if (column.type === 'CHECKBOX') {
    const checked = value === 'true' || value === '1';
    return (
      <div className="flex items-center justify-center w-full h-full">
        <input
          type="checkbox"
          checked={checked}
          onChange={(e) => onUpdate(e.target.checked ? 'true' : 'false')}
          className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 cursor-pointer"
        />
      </div>
    );
  }

  // 3. SELECTABLE / DROPDOWN TYPE
  if (column.type === 'SELECTABLE' && (column.options || []).length > 0) {
    const selectedOpt = column.options?.find((o) => o.label === value || o.id === value);
    return (
      <div className="relative w-full h-full flex items-center px-1">
        <select
          value={value}
          onChange={(e) => onUpdate(e.target.value)}
          className="w-full text-xs font-medium py-1 px-2 rounded-lg bg-transparent border-0 focus:ring-1 focus:ring-emerald-500 appearance-none cursor-pointer"
        >
          <option value="">-- None --</option>
          {column.options?.map((opt) => (
            <option key={opt.id} value={opt.label}>
              {opt.label}
            </option>
          ))}
        </select>
        <ChevronDown className="w-3 h-3 absolute right-2 text-slate-400 pointer-events-none" />
      </div>
    );
  }

  // 4. FORMULA TYPE (Computed / Read-only with formula styling)
  if (column.type === 'FORMULA' || isFormula) {
    return (
      <div
        className={`w-full h-full flex items-center px-2.5 text-xs font-mono font-bold ${
          column.textAlign === 'RIGHT'
            ? 'justify-end'
            : column.textAlign === 'CENTER'
            ? 'justify-center'
            : 'justify-start'
        } ${value === '#ERR' ? 'text-rose-500' : 'text-emerald-700 dark:text-emerald-300'}`}
        title={`Formula: ${column.formula || 'Calculated'}`}
      >
        {column.currencySymbol && value !== '#ERR' && value ? `${column.currencySymbol} ` : ''}
        {value || '0'}
      </div>
    );
  }

  // 5. STANDARD TEXT / NUMBER / AMOUNT INLINE EDITING
  const alignClass =
    column.textAlign === 'RIGHT'
      ? 'text-right'
      : column.textAlign === 'CENTER'
      ? 'text-center'
      : 'text-left';

  if (isEditing) {
    return (
      <input
        type={column.type === 'NUMBER' || column.type === 'AMOUNT' ? 'text' : 'text'}
        autoFocus
        value={tempVal}
        onChange={(e) => setTempVal(e.target.value)}
        onBlur={handleBlur}
        onKeyDown={handleKeyDown}
        className={`w-full h-full px-2 py-1 text-xs bg-white dark:bg-slate-800 border-2 border-emerald-500 rounded outline-none ${alignClass}`}
      />
    );
  }

  return (
    <div
      onClick={() => setIsEditing(true)}
      className={`w-full h-full flex items-center px-2.5 text-xs select-none cursor-text truncate ${
        column.textAlign === 'RIGHT'
          ? 'justify-end'
          : column.textAlign === 'CENTER'
          ? 'justify-center'
          : 'justify-start'
      } ${column.isBold ? 'font-bold' : ''} ${column.isItalic ? 'italic' : ''}`}
    >
      {column.type === 'AMOUNT' && column.currencySymbol && value ? `${column.currencySymbol} ` : ''}
      {value || <span className="text-slate-300 dark:text-slate-600 italic">--</span>}
    </div>
  );
};
