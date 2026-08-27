import React from 'react';
import {
  Sparkles,
  Table2,
  Plus,
  Calendar,
  Layers,
  ChevronRight,
  ShieldCheck,
  Package,
  TrendingUp,
  Clock,
} from 'lucide-react';
import { TableItem, UserAccount } from '../types';
import { EthiopianCalendarHelper } from '../utils/ethiopianCalendar';

interface DashboardPageProps {
  user: UserAccount | null;
  tables: TableItem[];
  onSelectTable: (id: string) => void;
  onCreateTable: () => void;
  onCreateSaltTable: () => void;
  onOpenTour: () => void;
}

export const DashboardPage: React.FC<DashboardPageProps> = ({
  user,
  tables,
  onSelectTable,
  onCreateTable,
  onCreateSaltTable,
  onOpenTour,
}) => {
  const currentEth = EthiopianCalendarHelper.getCurrentEthiopianDate();
  const ethFormatted = EthiopianCalendarHelper.formatEthiopian(
    currentEth.year,
    currentEth.month,
    currentEth.day
  );

  const totalRecords = tables.reduce((sum, t) => sum + (t.recordCount || 0), 0);

  return (
    <div className="flex-1 overflow-y-auto p-4 md:p-8 space-y-6 max-w-7xl mx-auto">
      {/* Hero Banner with MA'ED Salt Branding & Operator Greeting */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-emerald-800 via-emerald-700 to-green-600 text-white p-6 md:p-8 shadow-xl shadow-emerald-900/10">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white/10 backdrop-blur-sm border border-white/20 text-xs font-semibold text-emerald-100">
              <Sparkles className="w-3.5 h-3.5 text-amber-300" />
              <span>መልካም ቀን ለሁላችንም · {ethFormatted}</span>
            </div>

            <h1 className="text-2xl md:text-3xl font-black tracking-tight">
              Welcome Hiriya / እንኳን ደህና መጡ ሂሪያ
            </h1>
            <p className="text-sm md:text-base text-emerald-100/90 font-medium max-w-2xl">
              My Product MA'ED (ማዕድ ጨው) · Miyawa 3A Salt Operator · Hiriya Abdii
            </p>
            <p className="text-xs text-emerald-200/70">
              Pure Iodized Crystal Salt Production, Storage Batches & Real-Time Sync
            </p>
          </div>

          {/* Hero Action Buttons */}
          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={onCreateSaltTable}
              className="flex items-center gap-2 px-5 py-3 rounded-2xl bg-white text-emerald-900 font-black text-xs shadow-lg hover:bg-emerald-50 active:scale-95 transition-all"
            >
              <Package className="w-4 h-4 text-emerald-600" />
              <span>+ New Salt Batch</span>
            </button>

            <button
              onClick={onOpenTour}
              className="flex items-center gap-1.5 px-4 py-3 rounded-2xl bg-emerald-900/50 hover:bg-emerald-900/80 text-white font-semibold text-xs border border-white/20 active:scale-95 transition-all"
            >
              <span>Product Tour</span>
            </button>
          </div>
        </div>

        {/* Decorative background glow */}
        <div className="absolute -right-10 -bottom-10 w-64 h-64 bg-white/5 rounded-full blur-3xl pointer-events-none" />
      </div>

      {/* Metrics Row */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="p-4 rounded-2xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 shadow-sm flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-emerald-100 dark:bg-emerald-950/60 text-emerald-600 dark:text-emerald-400 flex items-center justify-center">
            <Table2 className="w-5 h-5" />
          </div>
          <div>
            <div className="text-xl font-black text-slate-800 dark:text-slate-100">
              {tables.length}
            </div>
            <div className="text-xs text-slate-400 font-medium">Active Tables</div>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 shadow-sm flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-teal-100 dark:bg-teal-950/60 text-teal-600 dark:text-teal-400 flex items-center justify-center">
            <TrendingUp className="w-5 h-5" />
          </div>
          <div>
            <div className="text-xl font-black text-slate-800 dark:text-slate-100">
              {totalRecords}
            </div>
            <div className="text-xs text-slate-400 font-medium">Logged Records</div>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 shadow-sm flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-sky-100 dark:bg-sky-950/60 text-sky-600 dark:text-sky-400 flex items-center justify-center">
            <Calendar className="w-5 h-5" />
          </div>
          <div>
            <div className="text-xs font-bold text-slate-800 dark:text-slate-100">
              {ethFormatted}
            </div>
            <div className="text-[11px] text-slate-400 font-medium">Ethiopian Date</div>
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 shadow-sm flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-amber-100 dark:bg-amber-950/60 text-amber-600 dark:text-amber-400 flex items-center justify-center">
            <ShieldCheck className="w-5 h-5" />
          </div>
          <div>
            <div className="text-xs font-bold text-slate-800 dark:text-slate-100">
              Encrypted
            </div>
            <div className="text-[11px] text-slate-400 font-medium">Offline & Cloud Sync</div>
          </div>
        </div>
      </div>

      {/* Spreadsheets Grid */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-bold text-slate-800 dark:text-slate-100">
            My Production Spreadsheets
          </h2>
          <button
            onClick={onCreateTable}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-300 text-xs font-bold transition-colors"
          >
            <Plus className="w-4 h-4" />
            <span>Create Blank Table</span>
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {tables.map((table) => (
            <div
              key={table.id}
              onClick={() => onSelectTable(table.id)}
              className="group p-5 rounded-3xl bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 hover:border-emerald-500/50 shadow-sm hover:shadow-xl transition-all cursor-pointer relative overflow-hidden"
            >
              <div className="flex items-start justify-between mb-3">
                <div
                  className="w-10 h-10 rounded-2xl flex items-center justify-center text-white shadow-md shadow-emerald-600/20"
                  style={{ backgroundColor: table.colorHex || '#16a34a' }}
                >
                  <Table2 className="w-5 h-5" />
                </div>
                <span className="text-[11px] font-semibold px-2 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-500">
                  {table.columns.length} cols · {table.recordCount || 0} rows
                </span>
              </div>

              <h3 className="font-bold text-base text-slate-900 dark:text-white group-hover:text-emerald-600 dark:group-hover:text-emerald-400 transition-colors">
                {table.name}
              </h3>
              <p className="text-xs text-slate-400 mt-1 line-clamp-2 min-h-[32px]">
                {table.description || 'Production tracking and batch logs.'}
              </p>

              <div className="mt-4 pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between text-xs text-slate-400">
                <div className="flex items-center gap-1">
                  <Clock className="w-3.5 h-3.5" />
                  <span>{new Date(table.updatedAt).toLocaleDateString()}</span>
                </div>
                <div className="flex items-center gap-1 text-emerald-600 dark:text-emerald-400 font-bold group-hover:translate-x-1 transition-transform">
                  <span>Open</span>
                  <ChevronRight className="w-3.5 h-3.5" />
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
