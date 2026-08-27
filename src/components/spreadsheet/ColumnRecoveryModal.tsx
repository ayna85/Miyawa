import React from 'react';
import { RotateCcw, X, Layers, Clock } from 'lucide-react';
import { DeletedColumnBackup } from '../../types';

interface ColumnRecoveryModalProps {
  isOpen: boolean;
  onClose: () => void;
  deletedColumns: DeletedColumnBackup[];
  onRestore: (backupId: string) => void;
}

export const ColumnRecoveryModal: React.FC<ColumnRecoveryModalProps> = ({
  isOpen,
  onClose,
  deletedColumns,
  onRestore,
}) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/70 backdrop-blur-sm animate-in fade-in">
      <div className="w-full max-w-md bg-white dark:bg-slate-900 rounded-3xl shadow-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div className="p-4 bg-amber-50 dark:bg-amber-950/40 border-b border-amber-200 dark:border-amber-800 flex items-center justify-between">
          <div className="flex items-center gap-2 text-amber-800 dark:text-amber-300">
            <RotateCcw className="w-5 h-5" />
            <h3 className="font-bold text-sm">Deleted Column Recovery</h3>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-5 max-h-[60vh] overflow-y-auto space-y-3">
          {deletedColumns.length === 0 ? (
            <p className="text-center py-6 text-xs text-slate-400">
              No deleted columns available for recovery.
            </p>
          ) : (
            deletedColumns.map((item) => (
              <div
                key={item.id}
                className="p-3 rounded-2xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 flex items-center justify-between gap-3"
              >
                <div>
                  <p className="text-xs font-bold text-slate-800 dark:text-slate-100">
                    {item.column.name}
                  </p>
                  <div className="flex items-center gap-2 text-[11px] text-slate-400 mt-0.5">
                    <span>Type: {item.column.type}</span>
                    <span>•</span>
                    <span>{Object.keys(item.rowValues || {}).length} values saved</span>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => {
                    onRestore(item.id);
                    onClose();
                  }}
                  className="flex items-center gap-1 px-3 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-sm active:scale-95 transition-all"
                >
                  <RotateCcw className="w-3.5 h-3.5" />
                  <span>Restore</span>
                </button>
              </div>
            ))
          )}
        </div>

        <div className="p-3 bg-slate-50 dark:bg-slate-800/50 border-t border-slate-200 dark:border-slate-800 flex justify-end">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-1.5 rounded-xl bg-slate-200 dark:bg-slate-700 hover:bg-slate-300 text-xs font-bold text-slate-700 dark:text-slate-200"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
};
