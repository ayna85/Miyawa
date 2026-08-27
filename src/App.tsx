import React, { useState, useEffect } from 'react';
import { useAuth } from './hooks/useAuth';
import { useMiyawaStore } from './hooks/useMiyawaStore';
import { Header } from './components/layout/Header';
import { Sidebar } from './components/layout/Sidebar';
import { DashboardPage } from './pages/DashboardPage';
import { SpreadsheetPage } from './pages/SpreadsheetPage';
import { AuthModal } from './components/auth/AuthModal';
import { SessionLockModal } from './components/auth/SessionLockModal';
import { WalkthroughModal } from './components/walkthrough/WalkthroughModal';
import { RecycleBinModal } from './components/recyclebin/RecycleBinModal';
import { Loader2 } from 'lucide-react';
import { safeLocalStorage } from './utils/safeStorage';

export const App: React.FC = () => {
  const { user, isLocked, isLoading: isAuthLoading, logout } = useAuth();
  const store = useMiyawaStore(user);

  const [isDark, setIsDark] = useState<boolean>(() => {
    return safeLocalStorage.getItem('miyawa_theme') === 'dark';
  });

  const [isTourOpen, setIsTourOpen] = useState<boolean>(() => {
    // Show tour on first visit
    return !safeLocalStorage.getItem('miyawa_tour_seen');
  });

  const [isRecycleBinOpen, setIsRecycleBinOpen] = useState<boolean>(false);
  const [selectedFolderId, setSelectedFolderId] = useState<string | null>(null);
  const [isMobileSidebarOpen, setIsMobileSidebarOpen] = useState<boolean>(false);

  // Sync dark theme class to document root
  useEffect(() => {
    if (isDark) {
      document.documentElement.classList.add('dark');
      safeLocalStorage.setItem('miyawa_theme', 'dark');
    } else {
      document.documentElement.classList.remove('dark');
      safeLocalStorage.setItem('miyawa_theme', 'light');
    }
  }, [isDark]);

  const handleCloseTour = () => {
    setIsTourOpen(false);
    safeLocalStorage.setItem('miyawa_tour_seen', 'true');
  };

  const handleToggleDark = () => {
    setIsDark((prev) => !prev);
  };

  if (isAuthLoading) {
    return (
      <div className="flex h-screen w-screen items-center justify-center bg-slate-900 text-white">
        <div className="flex flex-col items-center gap-3">
          <Loader2 className="w-8 h-8 animate-spin text-emerald-500" />
          <p className="text-sm font-semibold tracking-wide text-slate-300">
            Loading Miyawa Workspace...
          </p>
        </div>
      </div>
    );
  }

  // Filter tables by folder if selected
  const displayedTables = selectedFolderId
    ? store.tables.filter((t) => t.folderId === selectedFolderId)
    : store.tables;

  return (
    <div className="flex flex-col h-screen w-screen overflow-hidden bg-slate-100 dark:bg-slate-950 text-slate-900 dark:text-slate-100 font-sans selection:bg-emerald-500 selection:text-white">
      {/* Top Header */}
      <Header
        user={user}
        onOpenTour={() => setIsTourOpen(true)}
        onLogout={logout}
        onToggleSidebar={() => setIsMobileSidebarOpen(!isMobileSidebarOpen)}
        isDark={isDark}
        onToggleDark={handleToggleDark}
      />

      {/* Main Container */}
      <div className="flex-1 flex overflow-hidden relative">
        {/* Sidebar Desktop */}
        <div className="hidden md:block">
          <Sidebar
            activeTab={store.activeTab}
            onSelectTab={store.setActiveTab}
            folders={store.folders}
            selectedFolderId={selectedFolderId}
            onSelectFolder={setSelectedFolderId}
            tables={store.tables}
            activeTableId={store.activeTableId}
            onSelectTable={(id) => store.setActiveTableId(id)}
            onCreateTable={() => store.createTable('New Spreadsheet')}
            onCreateSaltTable={() => store.createSaltTable()}
            onOpenRecycleBin={() => setIsRecycleBinOpen(true)}
            recycleBinCount={store.recycleBin.length}
          />
        </div>

        {/* Sidebar Mobile Overlay Drawer */}
        {isMobileSidebarOpen && (
          <div className="fixed inset-0 z-40 flex md:hidden">
            <div
              className="fixed inset-0 bg-slate-950/60 backdrop-blur-sm"
              onClick={() => setIsMobileSidebarOpen(false)}
            />
            <div className="relative z-50 w-72 max-w-xs h-full bg-white dark:bg-slate-900 shadow-2xl">
              <Sidebar
                activeTab={store.activeTab}
                onSelectTab={(tab) => {
                  store.setActiveTab(tab);
                  setIsMobileSidebarOpen(false);
                }}
                folders={store.folders}
                selectedFolderId={selectedFolderId}
                onSelectFolder={(f) => {
                  setSelectedFolderId(f);
                  setIsMobileSidebarOpen(false);
                }}
                tables={store.tables}
                activeTableId={store.activeTableId}
                onSelectTable={(id) => {
                  store.setActiveTableId(id);
                  setIsMobileSidebarOpen(false);
                }}
                onCreateTable={() => {
                  store.createTable('New Spreadsheet');
                  setIsMobileSidebarOpen(false);
                }}
                onCreateSaltTable={() => {
                  store.createSaltTable();
                  setIsMobileSidebarOpen(false);
                }}
                onOpenRecycleBin={() => {
                  setIsRecycleBinOpen(true);
                  setIsMobileSidebarOpen(false);
                }}
                recycleBinCount={store.recycleBin.length}
              />
            </div>
          </div>
        )}

        {/* Main Body: Dashboard or Active Spreadsheet */}
        <main className="flex-1 flex flex-col overflow-hidden">
          {store.activeTable ? (
            <SpreadsheetPage
              table={store.activeTable}
              records={store.records}
              fileHistory={store.fileHistory}
              searchQuery={store.searchQuery}
              onSearchChange={store.setSearchQuery}
              onUpdateTable={store.updateTable}
              onAddRow={() => store.addRow()}
              onAddColumn={store.addColumn}
              onUpdateColumn={store.updateColumn}
              onDeleteColumn={store.deleteColumn}
              onRestoreColumn={store.restoreColumn}
              onUpdateCell={store.updateCell}
              onDeleteRow={store.deleteRow}
              onDeleteTable={() => store.softDeleteTable(store.activeTable!.id)}
              onImportCsv={(importedRows) => {
                // Batch add imported rows
                for (const rowVal of importedRows) {
                  store.addRow(rowVal);
                }
              }}
            />
          ) : (
            <DashboardPage
              user={user}
              tables={displayedTables}
              onSelectTable={(id) => store.setActiveTableId(id)}
              onCreateTable={() => store.createTable('New Spreadsheet')}
              onCreateSaltTable={() => store.createSaltTable()}
              onOpenTour={() => setIsTourOpen(true)}
            />
          )}
        </main>
      </div>

      {/* Auth Modal (Login / Sign Up / Forgot Password) */}
      <AuthModal isOpen={!user} onSuccess={() => store.loadData()} />

      {/* Inactivity Session Lock Screen */}
      <SessionLockModal isOpen={Boolean(user && isLocked)} />

      {/* Introductory 3-Slide Tour */}
      <WalkthroughModal isOpen={isTourOpen} onClose={handleCloseTour} />

      {/* Recycle Bin & Safe Recovery Modal */}
      <RecycleBinModal
        isOpen={isRecycleBinOpen}
        onClose={() => setIsRecycleBinOpen(false)}
        items={store.recycleBin}
        onRestore={store.restoreFromRecycleBin}
      />
    </div>
  );
};
