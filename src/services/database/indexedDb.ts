import { openDB, DBSchema, IDBPDatabase } from 'idb';
import {
  TableItem,
  RecordItem,
  FolderItem,
  FileHistoryItem,
  SyncQueueOperation,
} from '../../types';

interface MiyawaDBSchema extends DBSchema {
  tables: {
    key: string;
    value: TableItem;
    indexes: {
      'by-user': string;
      'by-folder': string;
      'by-deleted': number;
    };
  };
  records: {
    key: string;
    value: RecordItem;
    indexes: {
      'by-table': string;
      'by-user': string;
      'by-deleted': number;
    };
  };
  folders: {
    key: string;
    value: FolderItem;
    indexes: {
      'by-user': string;
      'by-deleted': number;
    };
  };
  recycleBin: {
    key: string;
    value: any;
    indexes: {
      'by-user': string;
      'by-type': string;
    };
  };
  fileHistory: {
    key: string;
    value: FileHistoryItem;
    indexes: {
      'by-table': string;
      'by-user': string;
    };
  };
  backups: {
    key: string;
    value: any;
    indexes: {
      'by-user': string;
    };
  };
  syncQueue: {
    key: string;
    value: SyncQueueOperation;
    indexes: {
      'by-user': string;
      'by-timestamp': number;
    };
  };
  settings: {
    key: string;
    value: any;
  };
}

const DB_NAME = 'miyawa_db_v2';
const DB_VERSION = 1;

let dbPromise: Promise<IDBPDatabase<MiyawaDBSchema>> | null = null;

export function getLocalDb(): Promise<IDBPDatabase<MiyawaDBSchema>> {
  if (!dbPromise) {
    dbPromise = openDB<MiyawaDBSchema>(DB_NAME, DB_VERSION, {
      upgrade(db) {
        // Tables Store
        if (!db.objectStoreNames.contains('tables')) {
          const tableStore = db.createObjectStore('tables', { keyPath: 'id' });
          tableStore.createIndex('by-user', 'userId');
          tableStore.createIndex('by-folder', 'folderId');
          tableStore.createIndex('by-deleted', 'isDeleted');
        }

        // Records Store
        if (!db.objectStoreNames.contains('records')) {
          const recordStore = db.createObjectStore('records', { keyPath: 'id' });
          recordStore.createIndex('by-table', 'tableId');
          recordStore.createIndex('by-user', 'userId');
          recordStore.createIndex('by-deleted', 'isDeleted');
        }

        // Folders Store
        if (!db.objectStoreNames.contains('folders')) {
          const folderStore = db.createObjectStore('folders', { keyPath: 'id' });
          folderStore.createIndex('by-user', 'userId');
          folderStore.createIndex('by-deleted', 'isDeleted');
        }

        // Recycle Bin Store
        if (!db.objectStoreNames.contains('recycleBin')) {
          const binStore = db.createObjectStore('recycleBin', { keyPath: 'id' });
          binStore.createIndex('by-user', 'userId');
          binStore.createIndex('by-type', 'itemType');
        }

        // File History Store
        if (!db.objectStoreNames.contains('fileHistory')) {
          const histStore = db.createObjectStore('fileHistory', { keyPath: 'id' });
          histStore.createIndex('by-table', 'tableId');
          histStore.createIndex('by-user', 'userId');
        }

        // Backups Store
        if (!db.objectStoreNames.contains('backups')) {
          const backupStore = db.createObjectStore('backups', { keyPath: 'id' });
          backupStore.createIndex('by-user', 'userId');
        }

        // Sync Queue Store
        if (!db.objectStoreNames.contains('syncQueue')) {
          const syncStore = db.createObjectStore('syncQueue', { keyPath: 'id' });
          syncStore.createIndex('by-user', 'userId');
          syncStore.createIndex('by-timestamp', 'timestamp');
        }

        // Settings Store
        if (!db.objectStoreNames.contains('settings')) {
          db.createObjectStore('settings', { keyPath: 'key' });
        }
      },
    });
  }
  return dbPromise;
}

export class IndexedDbService {
  // === TABLES ===
  static async getTables(userId: string): Promise<TableItem[]> {
    const db = await getLocalDb();
    const all = await db.getAllFromIndex('tables', 'by-user', userId);
    return all.filter((t) => !t.isDeleted);
  }

  static async getArchivedTables(userId: string): Promise<TableItem[]> {
    const db = await getLocalDb();
    const all = await db.getAllFromIndex('tables', 'by-user', userId);
    return all.filter((t) => !t.isDeleted && t.isArchived);
  }

  static async getTableById(id: string): Promise<TableItem | undefined> {
    const db = await getLocalDb();
    return db.get('tables', id);
  }

  static async saveTable(table: TableItem): Promise<void> {
    const db = await getLocalDb();
    await db.put('tables', table);
  }

  static async deleteTable(id: string): Promise<void> {
    const db = await getLocalDb();
    const table = await db.get('tables', id);
    if (table) {
      table.isDeleted = true;
      table.deletedAt = Date.now();
      table.updatedAt = Date.now();
      await db.put('tables', table);
    }
  }

  // === RECORDS ===
  static async getRecordsForTable(tableId: string): Promise<RecordItem[]> {
    const db = await getLocalDb();
    const records = await db.getAllFromIndex('records', 'by-table', tableId);
    return records.filter((r) => !r.isDeleted);
  }

  static async saveRecord(record: RecordItem): Promise<void> {
    const db = await getLocalDb();
    await db.put('records', record);
  }

  static async saveRecordsBatch(records: RecordItem[]): Promise<void> {
    const db = await getLocalDb();
    const tx = db.transaction('records', 'readwrite');
    for (const r of records) {
      await tx.store.put(r);
    }
    await tx.done;
  }

  static async deleteRecord(id: string): Promise<void> {
    const db = await getLocalDb();
    const record = await db.get('records', id);
    if (record) {
      record.isDeleted = true;
      record.updatedAt = Date.now();
      await db.put('records', record);
    }
  }

  // === FOLDERS ===
  static async getFolders(userId: string): Promise<FolderItem[]> {
    const db = await getLocalDb();
    const all = await db.getAllFromIndex('folders', 'by-user', userId);
    return all.filter((f) => !f.isDeleted);
  }

  static async saveFolder(folder: FolderItem): Promise<void> {
    const db = await getLocalDb();
    await db.put('folders', folder);
  }

  // === RECYCLE BIN ===
  static async getRecycleBinItems(userId: string): Promise<any[]> {
    const db = await getLocalDb();
    return db.getAllFromIndex('recycleBin', 'by-user', userId);
  }

  static async saveRecycleBinItem(item: any): Promise<void> {
    const db = await getLocalDb();
    await db.put('recycleBin', item);
  }

  static async removeRecycleBinItem(id: string): Promise<void> {
    const db = await getLocalDb();
    await db.delete('recycleBin', id);
  }

  // === FILE HISTORY ===
  static async getFileHistory(tableId: string): Promise<FileHistoryItem[]> {
    const db = await getLocalDb();
    const history = await db.getAllFromIndex('fileHistory', 'by-table', tableId);
    return history.sort((a, b) => b.timestamp - a.timestamp);
  }

  static async addFileHistory(item: FileHistoryItem): Promise<void> {
    const db = await getLocalDb();
    await db.put('fileHistory', item);
  }

  // === SYNC QUEUE ===
  static async getSyncQueue(): Promise<SyncQueueOperation[]> {
    const db = await getLocalDb();
    const items = await db.getAll('syncQueue');
    return items.sort((a, b) => a.timestamp - b.timestamp);
  }

  static async addToSyncQueue(op: SyncQueueOperation): Promise<void> {
    const db = await getLocalDb();
    await db.put('syncQueue', op);
  }

  static async removeFromSyncQueue(id: string): Promise<void> {
    const db = await getLocalDb();
    await db.delete('syncQueue', id);
  }

  static async updateSyncQueueOp(op: SyncQueueOperation): Promise<void> {
    const db = await getLocalDb();
    await db.put('syncQueue', op);
  }

  // === SETTINGS ===
  static async getSetting<T>(key: string, defaultValue: T): Promise<T> {
    try {
      const db = await getLocalDb();
      const val = await db.get('settings', key);
      return val ? val.value : defaultValue;
    } catch {
      return defaultValue;
    }
  }

  static async setSetting<T>(key: string, value: T): Promise<void> {
    const db = await getLocalDb();
    await db.put('settings', { key, value });
  }

  // Clear all local data on explicit user logout
  static async clearUserData(userId: string): Promise<void> {
    const db = await getLocalDb();
    const tx = db.transaction(
      ['tables', 'records', 'folders', 'recycleBin', 'fileHistory', 'syncQueue'],
      'readwrite'
    );
    // Clear stores
    await Promise.all([
      tx.objectStore('tables').clear(),
      tx.objectStore('records').clear(),
      tx.objectStore('folders').clear(),
      tx.objectStore('recycleBin').clear(),
      tx.objectStore('fileHistory').clear(),
      tx.objectStore('syncQueue').clear(),
    ]);
    await tx.done;
  }
}
