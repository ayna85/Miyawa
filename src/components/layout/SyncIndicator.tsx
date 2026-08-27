import React from 'react';
import { Cloud, CloudOff, RefreshCw } from 'lucide-react';
import { useSyncStatus } from '../../hooks/useSyncStatus';

export const SyncIndicator: React.FC = () => {
  const { status, triggerSync } = useSyncStatus();

  const getStatusDisplay = () => {
    if (status.state === 'SYNCING') {
      return {
        icon: <RefreshCw className="w-4 h-4 text-amber-500 animate-spin" />,
        text: status.pendingQueueCount > 0 ? `Syncing (${status.pendingQueueCount})...` : 'Syncing...',
        bg: 'bg-amber-50 dark:bg-amber-950/40 text-amber-700 dark:text-amber-300 border-amber-200 dark:border-amber-800',
      };
    }
    if (!status.isOnline || status.state === 'OFFLINE') {
      return {
        icon: <CloudOff className="w-4 h-4 text-rose-500" />,
        text: status.pendingQueueCount > 0 ? `Offline (${status.pendingQueueCount} queued)` : 'Offline Cache',
        bg: 'bg-rose-50 dark:bg-rose-950/40 text-rose-700 dark:text-rose-300 border-rose-200 dark:border-rose-800',
      };
    }
    return {
      icon: <Cloud className="w-4 h-4 text-emerald-600 dark:text-emerald-400" />,
      text: status.pendingQueueCount > 0 ? `Pending (${status.pendingQueueCount})` : 'Cloud Synced',
      bg: 'bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 border-emerald-200 dark:border-emerald-800',
    };
  };

  const display = getStatusDisplay();

  return (
    <button
      onClick={triggerSync}
      title="Click to trigger manual cloud sync"
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold border transition-all hover:scale-105 active:scale-95 ${display.bg}`}
    >
      {display.icon}
      <span>{display.text}</span>
    </button>
  );
};
