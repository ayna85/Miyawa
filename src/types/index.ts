export type ColumnType =
  | 'TEXT'
  | 'NUMBER'
  | 'AMOUNT'
  | 'DATE'
  | 'IMAGE'
  | 'FORMULA'
  | 'SELECTABLE'
  | 'CHECKBOX';

export type TextAlign = 'LEFT' | 'CENTER' | 'RIGHT';
export type CalendarType = 'GREGORIAN' | 'ETHIOPIAN';
export type SummaryMethod = 'SUM' | 'AVG' | 'COUNT' | 'MIN' | 'MAX';

export type RowTheme =
  | 'DEFAULT'
  | 'ZEBRA'
  | 'MINT'
  | 'AZURE'
  | 'CREAM'
  | 'SLATE'
  | 'LAVENDER'
  | 'SUNSET'
  | 'HIGH_CONTRAST';

export interface SelectableOption {
  id: string;
  label: string;
  colorHex: string;
}

export interface DeletedColumnBackup {
  id: string;
  column: ColumnDef;
  deletedAt: number;
  rowValues: Record<string, string>; // recordId -> cell value
}

export interface ColumnDef {
  id: string;
  name: string;
  type: ColumnType;
  widthDp: number;
  textAlign?: TextAlign;
  isBold?: boolean;
  isItalic?: boolean;
  textColorHex?: string | null;
  bgColorHex?: string | null;
  numberDecimals?: number;
  thousandSeparator?: boolean;
  currencySymbol?: string;
  calendarType?: CalendarType;
  dateFormat?: string;
  formula?: string;
  aggregationType?: SummaryMethod | null;
  options?: SelectableOption[];
}

export interface TableItem {
  id: string;
  userId: string;
  folderId?: string | null;
  name: string;
  description: string;
  colorHex: string;
  icon: string;
  columns: ColumnDef[];
  rowHeightDp: number;
  rowTheme: RowTheme;
  hideAddRowButton: boolean;
  showFooterSummary: boolean;
  summaryMethod: SummaryMethod;
  deletedColumns: DeletedColumnBackup[];
  isArchived: boolean;
  isDeleted: boolean;
  deletedAt?: number | null;
  createdAt: number;
  updatedAt: number;
  recordCount: number;
  version?: number;
}

export interface RecordItem {
  id: string;
  tableId: string;
  userId: string;
  values: Record<string, string>; // colId -> raw string value
  createdAt: number;
  updatedAt: number;
  isDeleted: boolean;
  version?: number;
}

export interface FolderItem {
  id: string;
  userId: string;
  name: string;
  colorHex: string;
  icon: string;
  isProtected?: boolean; // e.g. Backups folder
  createdAt: number;
  updatedAt: number;
  isDeleted: boolean;
}

export interface FileHistoryItem {
  id: string;
  tableId: string;
  userId: string;
  action: 'CREATE' | 'UPDATE' | 'DELETE' | 'RESTORE' | 'COLUMN_EDIT' | 'IMPORT';
  description: string;
  snapshotData?: string; // JSON snapshot of table + records
  timestamp: number;
  version: number;
  deviceId: string;
}

export interface UserAccount {
  uid: string;
  email: string;
  displayName: string;
  createdAt: number;
  lastLoginAt?: number;
}

export type SyncState = 'ONLINE' | 'SYNCING' | 'OFFLINE';

export interface SyncStatus {
  state: SyncState;
  lastSynced: number;
  pendingQueueCount: number;
  isOnline: boolean;
}

export interface SyncQueueOperation {
  id: string;
  operationId: string;
  userId: string;
  collection: 'files' | 'records' | 'folders' | 'recycleBin' | 'backups' | 'fileHistory';
  docId: string;
  type: 'SET' | 'UPDATE' | 'DELETE';
  data: any;
  timestamp: number;
  retryCount: number;
  lastError?: string;
  version: number;
  deviceId: string;
}

export interface EthiopianDate {
  year: number;
  month: number;
  day: number;
}

export interface GregorianDate {
  year: number;
  month: number;
  day: number;
}
