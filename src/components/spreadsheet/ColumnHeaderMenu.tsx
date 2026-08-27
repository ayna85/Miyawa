import React, { useState } from 'react';
import {
  ColumnDef,
  ColumnType,
  TextAlign,
  CalendarType,
  SummaryMethod,
} from '../../types';
import {
  Settings,
  Trash2,
  AlignLeft,
  AlignCenter,
  AlignRight,
  Calculator,
  Calendar,
  DollarSign,
  Type,
  Hash,
  List,
  CheckSquare,
  X,
  Check,
} from 'lucide-react';

interface ColumnHeaderMenuProps {
  column: ColumnDef;
  isOpen: boolean;
  onClose: () => void;
  onUpdate: (updated: ColumnDef) => void;
  onDelete: () => void;
  availableColumns: ColumnDef[];
}

export const ColumnHeaderMenu: React.FC<ColumnHeaderMenuProps> = ({
  column,
  isOpen,
  onClose,
  onUpdate,
  onDelete,
  availableColumns,
}) => {
  const [name, setName] = useState(column.name);
  const [type, setType] = useState<ColumnType>(column.type);
  const [widthDp, setWidthDp] = useState(column.widthDp);
  const [textAlign, setTextAlign] = useState<TextAlign>(column.textAlign || 'LEFT');
  const [calendarType, setCalendarType] = useState<CalendarType>(
    column.calendarType || 'GREGORIAN'
  );
  const [currencySymbol, setCurrencySymbol] = useState(column.currencySymbol || 'ETB ');
  const [formula, setFormula] = useState(column.formula || '');
  const [aggregationType, setAggregationType] = useState<SummaryMethod | ''>(
    column.aggregationType || ''
  );
  const [optionsStr, setOptionsStr] = useState(
    (column.options || []).map((o) => o.label).join(', ')
  );

  if (!isOpen) return null;

  const handleSave = () => {
    const parsedOptions = optionsStr
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((label, idx) => ({
        id: `opt_${idx}_${label.toLowerCase().replace(/\s+/g, '_')}`,
        label,
        colorHex: '#16a34a',
      }));

    onUpdate({
      ...column,
      name: name.trim() || column.name,
      type,
      widthDp: Math.max(80, Math.min(600, widthDp)),
      textAlign,
      calendarType,
      currencySymbol,
      formula: formula.trim(),
      aggregationType: (aggregationType as SummaryMethod) || null,
      options: parsedOptions.length > 0 ? parsedOptions : column.options,
    });
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-sm animate-in fade-in">
      <div className="w-full max-w-md bg-white dark:bg-slate-900 rounded-3xl shadow-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div className="p-4 bg-slate-100 dark:bg-slate-800 flex items-center justify-between border-b border-slate-200 dark:border-slate-700">
          <div className="flex items-center gap-2">
            <Settings className="w-5 h-5 text-emerald-600 dark:text-emerald-400" />
            <h3 className="font-bold text-sm text-slate-800 dark:text-slate-100">
              Edit Column: {column.name}
            </h3>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-5 space-y-4 max-h-[75vh] overflow-y-auto">
          {/* Column Name */}
          <div>
            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
              Column Title
            </label>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full px-3 py-2 rounded-xl text-sm bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:ring-2 focus:ring-emerald-500 focus:outline-none"
            />
          </div>

          {/* Column Type */}
          <div>
            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
              Data Type
            </label>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-1.5">
              {[
                { type: 'TEXT', label: 'Text', icon: <Type className="w-3.5 h-3.5" /> },
                { type: 'NUMBER', label: 'Number', icon: <Hash className="w-3.5 h-3.5" /> },
                { type: 'AMOUNT', label: 'Currency', icon: <DollarSign className="w-3.5 h-3.5" /> },
                { type: 'DATE', label: 'Date', icon: <Calendar className="w-3.5 h-3.5" /> },
                { type: 'FORMULA', label: 'Formula', icon: <Calculator className="w-3.5 h-3.5" /> },
                { type: 'SELECTABLE', label: 'Dropdown', icon: <List className="w-3.5 h-3.5" /> },
                { type: 'CHECKBOX', label: 'Checkbox', icon: <CheckSquare className="w-3.5 h-3.5" /> },
              ].map((item) => (
                <button
                  key={item.type}
                  type="button"
                  onClick={() => setType(item.type as ColumnType)}
                  className={`flex items-center gap-1.5 px-2.5 py-2 rounded-xl text-xs font-medium border transition-all ${
                    type === item.type
                      ? 'bg-emerald-50 dark:bg-emerald-950/60 border-emerald-500 text-emerald-700 dark:text-emerald-300 font-bold'
                      : 'border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-400 hover:bg-slate-50 dark:hover:bg-slate-800'
                  }`}
                >
                  {item.icon}
                  <span>{item.label}</span>
                </button>
              ))}
            </div>
          </div>

          {/* Date Options (Ethiopian Calendar toggle) */}
          {type === 'DATE' && (
            <div className="p-3 bg-emerald-50/60 dark:bg-emerald-950/40 rounded-2xl border border-emerald-200 dark:border-emerald-800 space-y-2">
              <label className="block text-xs font-bold text-emerald-900 dark:text-emerald-200">
                Calendar Mode
              </label>
              <div className="flex gap-2">
                <button
                  type="button"
                  onClick={() => setCalendarType('ETHIOPIAN')}
                  className={`flex-1 py-1.5 text-xs rounded-xl font-bold transition-all ${
                    calendarType === 'ETHIOPIAN'
                      ? 'bg-emerald-600 text-white shadow-sm'
                      : 'bg-white dark:bg-slate-800 text-slate-600 dark:text-slate-300 border'
                  }`}
                >
                  🇪🇹 Ethiopian (13 Months)
                </button>
                <button
                  type="button"
                  onClick={() => setCalendarType('GREGORIAN')}
                  className={`flex-1 py-1.5 text-xs rounded-xl font-bold transition-all ${
                    calendarType === 'GREGORIAN'
                      ? 'bg-emerald-600 text-white shadow-sm'
                      : 'bg-white dark:bg-slate-800 text-slate-600 dark:text-slate-300 border'
                  }`}
                >
                  🌐 Gregorian (ISO)
                </button>
              </div>
            </div>
          )}

          {/* Formula Builder */}
          {type === 'FORMULA' && (
            <div className="p-3 bg-slate-50 dark:bg-slate-800/60 rounded-2xl border border-slate-200 dark:border-slate-700 space-y-2">
              <label className="block text-xs font-bold text-slate-800 dark:text-slate-200">
                Formula Expression
              </label>
              <input
                type="text"
                value={formula}
                onChange={(e) => setFormula(e.target.value)}
                placeholder="e.g. [Quantity] * [Unit Price] or IF([Qty] > 10, [Price]*0.9, [Price])"
                className="w-full px-3 py-2 rounded-xl text-xs font-mono bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 focus:ring-2 focus:ring-emerald-500 focus:outline-none"
              />
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                Available columns to insert:
              </div>
              <div className="flex flex-wrap gap-1">
                {availableColumns
                  .filter((c) => c.id !== column.id)
                  .map((c) => (
                    <button
                      key={c.id}
                      type="button"
                      onClick={() => setFormula((f) => `${f} [${c.name}]`)}
                      className="px-2 py-0.5 rounded-lg bg-slate-200 dark:bg-slate-700 hover:bg-emerald-100 text-[11px] font-mono text-slate-700 dark:text-slate-300"
                    >
                      [{c.name}]
                    </button>
                  ))}
              </div>
            </div>
          )}

          {/* Dropdown Options */}
          {type === 'SELECTABLE' && (
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Dropdown Options (comma separated)
              </label>
              <input
                type="text"
                value={optionsStr}
                onChange={(e) => setOptionsStr(e.target.value)}
                placeholder="1kg Salt, 500g Salt, 25kg Bag"
                className="w-full px-3 py-2 rounded-xl text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:ring-2 focus:ring-emerald-500 focus:outline-none"
              />
            </div>
          )}

          {/* Alignment & Width */}
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Alignment
              </label>
              <div className="flex bg-slate-100 dark:bg-slate-800 p-1 rounded-xl">
                <button
                  type="button"
                  onClick={() => setTextAlign('LEFT')}
                  className={`flex-1 py-1.5 flex items-center justify-center rounded-lg ${
                    textAlign === 'LEFT' ? 'bg-white dark:bg-slate-700 shadow-sm' : 'text-slate-400'
                  }`}
                >
                  <AlignLeft className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => setTextAlign('CENTER')}
                  className={`flex-1 py-1.5 flex items-center justify-center rounded-lg ${
                    textAlign === 'CENTER' ? 'bg-white dark:bg-slate-700 shadow-sm' : 'text-slate-400'
                  }`}
                >
                  <AlignCenter className="w-4 h-4" />
                </button>
                <button
                  type="button"
                  onClick={() => setTextAlign('RIGHT')}
                  className={`flex-1 py-1.5 flex items-center justify-center rounded-lg ${
                    textAlign === 'RIGHT' ? 'bg-white dark:bg-slate-700 shadow-sm' : 'text-slate-400'
                  }`}
                >
                  <AlignRight className="w-4 h-4" />
                </button>
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                Width ({widthDp}px)
              </label>
              <input
                type="range"
                min="90"
                max="400"
                step="10"
                value={widthDp}
                onChange={(e) => setWidthDp(parseInt(e.target.value, 10))}
                className="w-full accent-emerald-600 mt-2"
              />
            </div>
          </div>

          {/* Footer Aggregation Calculation Type */}
          <div>
            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
              Footer Summary Calculation
            </label>
            <select
              value={aggregationType}
              onChange={(e) => setAggregationType(e.target.value as SummaryMethod | '')}
              className="w-full px-3 py-2 rounded-xl text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 focus:ring-2 focus:ring-emerald-500 focus:outline-none"
            >
              <option value="">None / Default</option>
              <option value="SUM">SUM (Total)</option>
              <option value="AVG">AVG (Average)</option>
              <option value="COUNT">COUNT (Rows with values)</option>
              <option value="MIN">MIN (Smallest)</option>
              <option value="MAX">MAX (Largest)</option>
            </select>
          </div>
        </div>

        {/* Footer Actions */}
        <div className="p-4 bg-slate-50 dark:bg-slate-800/50 border-t border-slate-200 dark:border-slate-700 flex items-center justify-between">
          <button
            type="button"
            onClick={() => {
              if (confirm(`Are you sure you want to delete column "${column.name}"? (You can restore it later from Column Recovery)`)) {
                onDelete();
                onClose();
              }
            }}
            className="flex items-center gap-1.5 px-3 py-2 rounded-xl text-xs font-bold text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/50 transition-colors"
          >
            <Trash2 className="w-4 h-4" />
            <span>Delete Column</span>
          </button>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onClose}
              className="px-3 py-2 rounded-xl text-xs font-semibold text-slate-600 dark:text-slate-400 hover:bg-slate-200 dark:hover:bg-slate-700"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={handleSave}
              className="flex items-center gap-1 px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-md shadow-emerald-600/20 transition-all"
            >
              <Check className="w-4 h-4" />
              <span>Apply Changes</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
