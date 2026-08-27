import React from 'react';
import { ColumnDef, RecordItem, SummaryMethod } from '../../types';
import { FormulaEvaluator } from '../../utils/formulaEvaluator';
import { Calculator } from 'lucide-react';

interface SummaryFooterProps {
  columns: ColumnDef[];
  records: RecordItem[];
  summaryMethod: SummaryMethod;
  onSelectSummaryMethod: (method: SummaryMethod) => void;
}

export const SummaryFooter: React.FC<SummaryFooterProps> = ({
  columns,
  records,
  summaryMethod,
  onSelectSummaryMethod,
}) => {
  const calculateColumnSummary = (col: ColumnDef): string => {
    // If specific column has custom aggregation override, use it; otherwise table default
    const method = col.aggregationType || summaryMethod;

    if (records.length === 0) return '-';

    // Numeric and Amount and Formula columns
    if (['NUMBER', 'AMOUNT', 'FORMULA'].includes(col.type)) {
      const numbers: number[] = records.map((r) => {
        const raw = r.values[col.id];
        return FormulaEvaluator.parseNumber(raw);
      });

      if (numbers.length === 0) return '0';

      let result = 0;
      switch (method) {
        case 'SUM':
          result = numbers.reduce((a, b) => a + b, 0);
          break;
        case 'AVG':
          result = numbers.reduce((a, b) => a + b, 0) / numbers.length;
          break;
        case 'COUNT':
          return String(numbers.filter((n) => n !== 0).length);
        case 'MIN':
          result = Math.min(...numbers);
          break;
        case 'MAX':
          result = Math.max(...numbers);
          break;
        default:
          result = numbers.reduce((a, b) => a + b, 0);
      }

      const formatted = Number.isInteger(result) ? String(result) : result.toFixed(2);
      return col.currencySymbol ? `${col.currencySymbol} ${formatted}` : formatted;
    }

    if (col.type === 'DATE' || col.type === 'TEXT') {
      const filledCount = records.filter((r) => Boolean(r.values[col.id]?.trim())).length;
      return `${filledCount} entries`;
    }

    return '-';
  };

  return (
    <div className="sticky bottom-0 z-20 flex bg-emerald-50/95 dark:bg-slate-900/95 backdrop-blur border-t-2 border-emerald-500/40 shadow-inner font-mono text-xs font-bold text-slate-800 dark:text-slate-100 min-w-max">
      {/* Row Index Column Cell */}
      <div className="w-14 flex-shrink-0 flex items-center justify-center p-2 border-r border-emerald-200 dark:border-slate-700 bg-emerald-100/60 dark:bg-emerald-950/40">
        <select
          value={summaryMethod}
          onChange={(e) => onSelectSummaryMethod(e.target.value as SummaryMethod)}
          className="bg-transparent text-[11px] font-bold text-emerald-800 dark:text-emerald-300 border-none outline-none cursor-pointer"
          title="Change Summary Method"
        >
          <option value="SUM">SUM</option>
          <option value="AVG">AVG</option>
          <option value="COUNT">CNT</option>
          <option value="MIN">MIN</option>
          <option value="MAX">MAX</option>
        </select>
      </div>

      {/* Each Column Summary */}
      {columns.map((col) => {
        const val = calculateColumnSummary(col);
        return (
          <div
            key={col.id}
            style={{ width: `${col.widthDp}px` }}
            className={`flex-shrink-0 flex items-center p-2 border-r border-emerald-200 dark:border-slate-700 truncate ${
              col.textAlign === 'RIGHT'
                ? 'justify-end'
                : col.textAlign === 'CENTER'
                ? 'justify-center'
                : 'justify-start'
            }`}
          >
            <span className="truncate">{val}</span>
          </div>
        );
      })}

      {/* Trailing action column space */}
      <div className="w-12 flex-shrink-0 p-2 border-r border-transparent" />
    </div>
  );
};
