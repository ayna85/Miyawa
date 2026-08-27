import React from 'react';
import {
  Table2,
  Archive,
  Trash2,
  Folder,
  Shield,
  Plus,
  Sparkles,
  Layers,
  ChevronRight,
} from 'lucide-react';
import { FolderItem, TableItem } from '../../types';

interface SidebarProps {
  activeTab: 'MY_TABLES' | 'ARCHIVED' | 'TRASH';
  onSelectTab: (tab: 'MY_TABLES' | 'ARCHIVED' | 'TRASH') => void;
  folders: FolderItem[];
  selectedFolderId: string | null;
  onSelectFolder: (folderId: string | null) => void;
  tables: TableItem[];
  activeTableId: string | null;
  onSelectTable: (tableId: string) => void;
  onCreateTable: () => void;
  onCreateSaltTable: () => void;
  onOpenRecycleBin: () => void;
  recycleBinCount: number;
}

export const Sidebar: React.FC<SidebarProps> = ({
  activeTab,
  onSelectTab,
  folders,
  selectedFolderId,
  onSelectFolder,
  tables,
  activeTableId,
  onSelectTable,
  onCreateTable,
  onCreateSaltTable,
  onOpenRecycleBin,
  recycleBinCount,
}) => {
  return (
    <aside className="w-64 flex-shrink-0 bg-slate-50/80 dark:bg-slate-900/60 border-r border-slate-200 dark:border-slate-800 flex flex-col h-[calc(100vh-57px)] overflow-y-auto p-3">
      {/* Quick Action Buttons */}
      <div className="space-y-2 mb-4">
        <button
          onClick={onCreateSaltTable}
          className="w-full flex items-center justify-center gap-2 py-2.5 px-3 rounded-xl bg-gradient-to-r from-emerald-600 to-green-600 hover:from-emerald-500 hover:to-green-500 text-white font-bold text-xs shadow-md shadow-emerald-600/20 active:scale-[0.98] transition-all"
        >
          <Sparkles className="w-4 h-4 text-emerald-100" />
          <span>+ MA'ED Salt Batch</span>
        </button>

        <button
          onClick={onCreateTable}
          className="w-full flex items-center justify-center gap-2 py-2 px-3 rounded-xl bg-white dark:bg-slate-800 hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-800 dark:text-slate-200 font-semibold text-xs border border-slate-200 dark:border-slate-700 shadow-sm active:scale-[0.98] transition-all"
        >
          <Plus className="w-4 h-4 text-slate-500" />
          <span>New Blank Table</span>
        </button>
      </div>

      {/* Primary Navigation */}
      <div className="space-y-1 mb-5">
        <div className="px-2 pb-1 text-[11px] font-bold uppercase tracking-wider text-slate-400 dark:text-slate-500">
          Navigation
        </div>

        <button
          onClick={() => {
            onSelectTab('MY_TABLES');
            onSelectFolder(null);
          }}
          className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-semibold transition-colors ${
            activeTab === 'MY_TABLES' && selectedFolderId === null
              ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-300 font-bold'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-200/50 dark:hover:bg-slate-800/50'
          }`}
        >
          <div className="flex items-center gap-2.5">
            <Table2 className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />
            <span>My Tables</span>
          </div>
          <span className="text-[11px] px-1.5 py-0.5 rounded-full bg-slate-200 dark:bg-slate-800 text-slate-600 dark:text-slate-300">
            {tables.filter((t) => !t.isArchived).length}
          </span>
        </button>

        <button
          onClick={() => onSelectTab('ARCHIVED')}
          className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-semibold transition-colors ${
            activeTab === 'ARCHIVED'
              ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-300 font-bold'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-200/50 dark:hover:bg-slate-800/50'
          }`}
        >
          <div className="flex items-center gap-2.5">
            <Archive className="w-4 h-4 text-amber-500" />
            <span>Archived</span>
          </div>
          <span className="text-[11px] px-1.5 py-0.5 rounded-full bg-slate-200 dark:bg-slate-800 text-slate-600 dark:text-slate-300">
            {tables.filter((t) => t.isArchived).length}
          </span>
        </button>

        <button
          onClick={() => {
            onSelectTab('TRASH');
            onOpenRecycleBin();
          }}
          className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-semibold transition-colors ${
            activeTab === 'TRASH'
              ? 'bg-rose-500/10 text-rose-700 dark:text-rose-300 font-bold'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-200/50 dark:hover:bg-slate-800/50'
          }`}
        >
          <div className="flex items-center gap-2.5">
            <Trash2 className="w-4 h-4 text-rose-500" />
            <span>Recycle Bin</span>
          </div>
          {recycleBinCount > 0 && (
            <span className="text-[11px] px-1.5 py-0.5 rounded-full bg-rose-100 dark:bg-rose-950/60 text-rose-700 dark:text-rose-300 font-bold">
              {recycleBinCount}
            </span>
          )}
        </button>
      </div>

      {/* Folders & Protected Backups Section */}
      <div className="space-y-1 mb-5">
        <div className="px-2 pb-1 text-[11px] font-bold uppercase tracking-wider text-slate-400 dark:text-slate-500 flex items-center justify-between">
          <span>Folders & Vault</span>
        </div>

        {folders.map((folder) => {
          const isSelected = selectedFolderId === folder.id;
          const isBackup = folder.name === 'Backups' || folder.isProtected;
          const folderTablesCount = tables.filter((t) => t.folderId === folder.id).length;

          return (
            <button
              key={folder.id}
              onClick={() => {
                onSelectTab('MY_TABLES');
                onSelectFolder(folder.id);
              }}
              className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs font-medium transition-colors ${
                isSelected
                  ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-300 font-bold'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-200/50 dark:hover:bg-slate-800/50'
              }`}
            >
              <div className="flex items-center gap-2.5 truncate">
                {isBackup ? (
                  <Shield className="w-4 h-4 text-sky-500 flex-shrink-0" />
                ) : (
                  <Folder className="w-4 h-4 text-amber-500 flex-shrink-0" />
                )}
                <span className="truncate">{folder.name}</span>
              </div>
              <span className="text-[10px] text-slate-400">{folderTablesCount}</span>
            </button>
          );
        })}
      </div>

      {/* Recent Spreadsheets list */}
      <div className="flex-1 overflow-y-auto space-y-1">
        <div className="px-2 pb-1 text-[11px] font-bold uppercase tracking-wider text-slate-400 dark:text-slate-500">
          Tables
        </div>

        {tables.length === 0 ? (
          <p className="px-3 py-2 text-xs text-slate-400 italic">No tables created</p>
        ) : (
          tables.map((table) => {
            const isActive = activeTableId === table.id;
            return (
              <button
                key={table.id}
                onClick={() => onSelectTable(table.id)}
                className={`w-full flex items-center justify-between px-3 py-2 rounded-xl text-xs transition-colors ${
                  isActive
                    ? 'bg-emerald-600 text-white font-bold shadow-sm shadow-emerald-600/30'
                    : 'text-slate-700 dark:text-slate-300 hover:bg-slate-200/50 dark:hover:bg-slate-800/50'
                }`}
              >
                <div className="flex items-center gap-2.5 truncate">
                  <div
                    className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                    style={{ backgroundColor: table.colorHex || '#16a34a' }}
                  />
                  <span className="truncate">{table.name}</span>
                </div>
                <ChevronRight className={`w-3.5 h-3.5 ${isActive ? 'text-emerald-100' : 'text-slate-400'}`} />
              </button>
            );
          })
        )}
      </div>

      {/* Footer Branding Info */}
      <div className="pt-3 border-t border-slate-200 dark:border-slate-800 text-[10px] text-slate-400 dark:text-slate-500 text-center">
        Miyawa v2.0 · MA'ED Salt Systems
      </div>
    </aside>
  );
};
