import { useState, useEffect } from 'react';
import { SyncEngine } from '../services/sync/syncEngine';
import { SyncStatus } from '../types';

export function useSyncStatus() {
  const syncEngine = SyncEngine.getInstance();
  const [status, setStatus] = useState<SyncStatus>({
    state: navigator.onLine ? 'ONLINE' : 'OFFLINE',
    lastSynced: Date.now(),
    pendingQueueCount: 0,
    isOnline: navigator.onLine,
  });

  useEffect(() => {
    const unsub = syncEngine.subscribeStatus((newStatus) => {
      setStatus(newStatus);
    });
    return unsub;
  }, []);

  return {
    status,
    triggerSync: () => syncEngine.triggerManualSync(),
    deviceId: syncEngine.getDeviceId(),
  };
}
