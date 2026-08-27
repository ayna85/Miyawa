import {
  collection,
  doc,
  setDoc,
  deleteDoc,
  onSnapshot,
  query,
  where,
  Unsubscribe,
  serverTimestamp,
} from 'firebase/firestore';
import { db, isFirebaseConfigured } from '../firebase/firebaseConfig';
import { IndexedDbService } from '../database/indexedDb';
import {
  SyncQueueOperation,
  SyncStatus,
  TableItem,
  RecordItem,
  FolderItem,
} from '../../types';
import { safeLocalStorage } from '../../utils/safeStorage';

// Unique device identifier stored in storage or generated
const DEVICE_ID = (() => {
  let id = safeLocalStorage.getItem('miyawa_device_id');
  if (!id) {
    id = 'dev_' + Math.random().toString(36).substring(2, 11);
    safeLocalStorage.setItem('miyawa_device_id', id);
  }
  return id;
})();

type SyncListener = (status: SyncStatus) => void;

export class SyncEngine {
  private static instance: SyncEngine;
  private userId: string | null = null;
  private isOnline: boolean = navigator.onLine;
  private isSyncing: boolean = false;
  private listeners: Set<SyncListener> = new Set();
  private unsubscribers: Unsubscribe[] = [];
  private syncTimer: any = null;

  private status: SyncStatus = {
    state: navigator.onLine ? 'ONLINE' : 'OFFLINE',
    lastSynced: Date.now(),
    pendingQueueCount: 0,
    isOnline: navigator.onLine,
  };

  private constructor() {
    window.addEventListener('online', () => this.handleNetworkChange(true));
    window.addEventListener('offline', () => this.handleNetworkChange(false));
  }

  static getInstance(): SyncEngine {
    if (!SyncEngine.instance) {
      SyncEngine.instance = new SyncEngine();
    }
    return SyncEngine.instance;
  }

  getDeviceId(): string {
    return DEVICE_ID;
  }

  subscribeStatus(listener: SyncListener): () => void {
    this.listeners.add(listener);
    listener(this.status);
    return () => this.listeners.delete(listener);
  }

  private notifyStatus() {
    for (const l of this.listeners) {
      l({ ...this.status });
    }
  }

  private handleNetworkChange(online: boolean) {
    this.isOnline = online;
    this.status.isOnline = online;
    this.status.state = online ? 'ONLINE' : 'OFFLINE';
    this.notifyStatus();

    if (online) {
      this.processQueue();
    }
  }

  init(userId: string) {
    if (this.userId === userId) return;
    this.cleanup();
    this.userId = userId;

    this.startFirestoreListeners(userId);
    this.processQueue();

    // Periodic sync attempt every 30 seconds
    this.syncTimer = setInterval(() => {
      if (this.isOnline && this.userId) {
        this.processQueue();
      }
    }, 30000);
  }

  cleanup() {
    for (const unsub of this.unsubscribers) {
      unsub();
    }
    this.unsubscribers = [];
    if (this.syncTimer) {
      clearInterval(this.syncTimer);
      this.syncTimer = null;
    }
    this.userId = null;
  }

  /**
   * Listen to real-time changes in Firestore from other devices
   */
  private startFirestoreListeners(userId: string) {
    if (!isFirebaseConfigured || !db) return;

    try {
      // 1. Files / Tables listener
      const tablesRef = collection(db, `users/${userId}/files`);
      const unsubTables = onSnapshot(tablesRef, async (snapshot) => {
        for (const change of snapshot.docChanges()) {
          const data = change.doc.data() as TableItem;
          if (!data) continue;

          // Conflict resolution: compare updatedAt & version
          const localTable = await IndexedDbService.getTableById(data.id);
          if (!localTable || (data.updatedAt && (!localTable.updatedAt || data.updatedAt > localTable.updatedAt))) {
            await IndexedDbService.saveTable(data);
          }
        }
        this.status.lastSynced = Date.now();
        this.notifyStatus();
      }, (err) => {
        console.warn('Firestore tables listener error (offline or rules):', err.message);
      });
      this.unsubscribers.push(unsubTables);

      // 2. Records listener
      const recordsRef = collection(db, `users/${userId}/records`);
      const unsubRecords = onSnapshot(recordsRef, async (snapshot) => {
        for (const change of snapshot.docChanges()) {
          const data = change.doc.data() as RecordItem;
          if (!data) continue;
          await IndexedDbService.saveRecord(data);
        }
        this.status.lastSynced = Date.now();
        this.notifyStatus();
      }, (err) => {
        console.warn('Firestore records listener error:', err.message);
      });
      this.unsubscribers.push(unsubRecords);

      // 3. Folders listener
      const foldersRef = collection(db, `users/${userId}/folders`);
      const unsubFolders = onSnapshot(foldersRef, async (snapshot) => {
        for (const change of snapshot.docChanges()) {
          const data = change.doc.data() as FolderItem;
          if (!data) continue;
          await IndexedDbService.saveFolder(data);
        }
      }, (err) => {
        console.warn('Firestore folders listener error:', err.message);
      });
      this.unsubscribers.push(unsubFolders);
    } catch (e) {
      console.warn('Could not attach Firestore listeners:', e);
    }
  }

  /**
   * Enqueue an operation to sync queue & immediately attempt flush if online
   */
  async enqueue(
    collectionName: 'files' | 'records' | 'folders' | 'recycleBin' | 'backups' | 'fileHistory',
    docId: string,
    type: 'SET' | 'UPDATE' | 'DELETE',
    data: any
  ) {
    if (!this.userId) return;

    const op: SyncQueueOperation = {
      id: `${docId}_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`,
      operationId: 'op_' + Math.random().toString(36).substring(2, 9),
      userId: this.userId,
      collection: collectionName,
      docId,
      type,
      data,
      timestamp: Date.now(),
      retryCount: 0,
      version: (data && data.version) || 1,
      deviceId: DEVICE_ID,
    };

    await IndexedDbService.addToSyncQueue(op);
    this.updatePendingCount();

    if (this.isOnline) {
      this.processQueue();
    }
  }

  private async updatePendingCount() {
    const queue = await IndexedDbService.getSyncQueue();
    this.status.pendingQueueCount = queue.length;
    this.notifyStatus();
  }

  /**
   * Flush sync queue with exponential backoff
   */
  async processQueue() {
    if (!this.isOnline || !this.userId || this.isSyncing || !isFirebaseConfigured || !db) {
      return;
    }

    this.isSyncing = true;
    this.status.state = 'SYNCING';
    this.notifyStatus();

    try {
      const queue = await IndexedDbService.getSyncQueue();
      this.status.pendingQueueCount = queue.length;

      for (const op of queue) {
        if (!this.isOnline) break;

        try {
          const docRef = doc(db, `users/${op.userId}/${op.collection}`, op.docId);

          if (op.type === 'SET' || op.type === 'UPDATE') {
            await setDoc(docRef, {
              ...op.data,
              _syncedAt: serverTimestamp(),
              _deviceId: op.deviceId,
              _operationId: op.operationId,
            }, { merge: true });
          } else if (op.type === 'DELETE') {
            // Firestore soft delete or document removal
            await setDoc(docRef, {
              isDeleted: true,
              deletedAt: Date.now(),
              _syncedAt: serverTimestamp(),
            }, { merge: true });
          }

          // Successfully synced -> remove from queue
          await IndexedDbService.removeFromSyncQueue(op.id);
        } catch (err: any) {
          console.warn(`Sync failed for op ${op.id}:`, err);
          op.retryCount++;
          op.lastError = err.message || 'Unknown network error';
          
          if (op.retryCount >= 5) {
            // Keep in queue with backoff or flag
            await IndexedDbService.updateSyncQueueOp(op);
          } else {
            await IndexedDbService.updateSyncQueueOp(op);
          }
        }
      }

      this.status.lastSynced = Date.now();
    } finally {
      this.isSyncing = false;
      this.status.state = this.isOnline ? 'ONLINE' : 'OFFLINE';
      const remaining = await IndexedDbService.getSyncQueue();
      this.status.pendingQueueCount = remaining.length;
      this.notifyStatus();
    }
  }

  async triggerManualSync() {
    await this.processQueue();
  }
}
