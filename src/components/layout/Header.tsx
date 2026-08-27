import React, { useState } from 'react';
import {
  Table2,
  Sparkles,
  HelpCircle,
  LogOut,
  User,
  ShieldCheck,
  Moon,
  Sun,
  Menu,
} from 'lucide-react';
import { UserAccount } from '../../types';
import { SyncIndicator } from './SyncIndicator';
import { EthiopianCalendarHelper } from '../../utils/ethiopianCalendar';

interface HeaderProps {
  user: UserAccount | null;
  onOpenTour: () => void;
  onLogout: () => void;
  onToggleSidebar?: () => void;
  isDark: boolean;
  onToggleDark: () => void;
}

export const Header: React.FC<HeaderProps> = ({
  user,
  onOpenTour,
  onLogout,
  onToggleSidebar,
  isDark,
  onToggleDark,
}) => {
  const [showUserMenu, setShowUserMenu] = useState(false);
  const currentEth = EthiopianCalendarHelper.getCurrentEthiopianDate();
  const ethDateFormatted = EthiopianCalendarHelper.formatEthiopian(
    currentEth.year,
    currentEth.month,
    currentEth.day
  );

  return (
    <header className="sticky top-0 z-30 flex items-center justify-between px-4 py-2.5 bg-white/90 dark:bg-slate-900/90 backdrop-blur border-b border-slate-200 dark:border-slate-800 shadow-sm">
      <div className="flex items-center gap-3">
        {onToggleSidebar && (
          <button
            onClick={onToggleSidebar}
            className="p-1.5 rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 md:hidden"
            aria-label="Toggle menu"
          >
            <Menu className="w-5 h-5" />
          </button>
        )}

        <div className="flex items-center gap-2">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-emerald-600 to-green-500 flex items-center justify-center text-white shadow-md shadow-emerald-600/20">
            <Table2 className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-1.5">
              <span className="font-extrabold text-base tracking-tight bg-gradient-to-r from-emerald-700 to-green-600 dark:from-emerald-400 dark:to-green-300 bg-clip-text text-transparent">
                Miyawa
              </span>
              <span className="text-[10px] uppercase font-bold tracking-widest px-1.5 py-0.5 rounded bg-emerald-100 dark:bg-emerald-950/70 text-emerald-800 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800">
                MA'ED SALT
              </span>
            </div>
            <p className="text-[11px] text-slate-500 dark:text-slate-400 leading-none">
              Miyawa 3A Salt Operator · ማዕድ ጨው
            </p>
          </div>
        </div>
      </div>

      {/* Center Blessing & Ethiopian Date badge (hidden on tiny screens) */}
      <div className="hidden lg:flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-50/80 dark:bg-emerald-950/40 border border-emerald-200/60 dark:border-emerald-800/60 text-emerald-800 dark:text-emerald-300 text-xs">
        <Sparkles className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400" />
        <span className="font-semibold font-amharic">መልካም ቀን ለሁላችንም</span>
        <span className="text-slate-400 dark:text-slate-600">|</span>
        <span className="font-medium">{ethDateFormatted}</span>
      </div>

      <div className="flex items-center gap-2">
        <SyncIndicator />

        <button
          onClick={onOpenTour}
          className="hidden sm:inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-xs font-semibold text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 border border-slate-200 dark:border-slate-700 transition-colors"
          title="Open 3-Slide Introductory Tour"
        >
          <HelpCircle className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />
          <span>Intro Tour</span>
        </button>

        <button
          onClick={onToggleDark}
          className="p-1.5 rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
          title={isDark ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
        >
          {isDark ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4 text-slate-600" />}
        </button>

        {user && (
          <div className="relative">
            <button
              onClick={() => setShowUserMenu(!showUserMenu)}
              className="flex items-center gap-2 p-1 pl-2 rounded-full hover:bg-slate-100 dark:hover:bg-slate-800 border border-slate-200 dark:border-slate-700 transition-all"
            >
              <span className="text-xs font-semibold text-slate-700 dark:text-slate-200 max-w-[100px] truncate hidden sm:inline">
                {user.displayName || 'Hiriya Abdii'}
              </span>
              <div className="w-7 h-7 rounded-full bg-emerald-600 text-white flex items-center justify-center text-xs font-bold shadow-sm">
                {(user.displayName || 'H').charAt(0).toUpperCase()}
              </div>
            </button>

            {showUserMenu && (
              <div className="absolute right-0 mt-2 w-64 rounded-2xl bg-white dark:bg-slate-900 shadow-2xl border border-slate-200 dark:border-slate-800 p-2 z-50 animate-in fade-in zoom-in-95">
                <div className="px-3 py-2 border-b border-slate-100 dark:border-slate-800">
                  <p className="text-sm font-bold text-slate-800 dark:text-slate-100">
                    {user.displayName || 'Hiriya Abdii'}
                  </p>
                  <p className="text-xs text-emerald-600 dark:text-emerald-400 font-medium">
                    Miyawa 3A Salt Operator
                  </p>
                  <p className="text-[11px] text-slate-400 dark:text-slate-500 truncate mt-0.5">
                    {user.email || 'Offline User'}
                  </p>
                </div>

                <div className="p-1 space-y-1">
                  <div className="flex items-center gap-2 px-3 py-2 text-xs text-slate-600 dark:text-slate-300 rounded-lg bg-slate-50 dark:bg-slate-800/50">
                    <ShieldCheck className="w-4 h-4 text-emerald-500" />
                    <span>Protected Cloud & Offline Storage</span>
                  </div>

                  <button
                    onClick={() => {
                      setShowUserMenu(false);
                      onOpenTour();
                    }}
                    className="w-full flex items-center gap-2 px-3 py-2 text-xs text-left text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg"
                  >
                    <HelpCircle className="w-4 h-4 text-slate-400" />
                    <span>3-Slide Product Tour</span>
                  </button>

                  <button
                    onClick={() => {
                      setShowUserMenu(false);
                      onLogout();
                    }}
                    className="w-full flex items-center gap-2 px-3 py-2 text-xs text-left text-rose-600 dark:text-rose-400 hover:bg-rose-50 dark:hover:bg-rose-950/40 rounded-lg font-semibold"
                  >
                    <LogOut className="w-4 h-4" />
                    <span>Log Out</span>
                  </button>
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </header>
  );
};
