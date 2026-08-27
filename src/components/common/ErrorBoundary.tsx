import React, { Component, ErrorInfo, ReactNode } from 'react';
import { RefreshCw, AlertTriangle, Home } from 'lucide-react';

interface Props {
  children: ReactNode;
}

interface State {
  hasError: boolean;
  error: Error | null;
}

export class ErrorBoundary extends Component<Props, State> {
  public state: State = {
    hasError: false,
    error: null,
  };

  public static getDerivedStateFromError(error: Error): State {
    return { hasError: true, error };
  }

  public componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('Uncaught Miyawa Error:', error, errorInfo);
  }

  private handleReset = () => {
    try {
      localStorage.clear();
      sessionStorage.clear();
    } catch (e) {
      // Ignore
    }
    window.location.reload();
  };

  public render() {
    if (this.state.hasError) {
      return (
        <div className="flex min-h-screen w-full flex-col items-center justify-center bg-slate-900 px-4 text-center text-white">
          <div className="max-w-md w-full rounded-2xl bg-slate-800 p-8 shadow-2xl border border-slate-700">
            <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-emerald-900/40 text-emerald-400 border border-emerald-500/30">
              <AlertTriangle className="h-8 w-8" />
            </div>
            
            <h1 className="text-2xl font-bold text-slate-100">
              Miyawa could not start
            </h1>
            <p className="mt-2 text-sm text-slate-300">
              An unexpected display issue occurred while initializing the application workspace.
            </p>

            {this.state.error && (
              <div className="mt-4 max-h-40 overflow-y-auto rounded-lg bg-slate-950 p-3 text-left font-mono text-xs text-rose-300 border border-slate-800">
                <div className="font-semibold text-rose-400 mb-1">Error Details:</div>
                {this.state.error.message || String(this.state.error)}
                {this.state.error.stack && (
                  <pre className="mt-2 whitespace-pre-wrap text-[10px] text-slate-400 opacity-80">
                    {this.state.error.stack}
                  </pre>
                )}
              </div>
            )}

            <div className="mt-6 flex flex-col gap-3">
              <button
                onClick={() => window.location.reload()}
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-emerald-600 px-4 py-3 font-semibold text-white shadow hover:bg-emerald-500 transition-colors"
              >
                <RefreshCw className="h-4 w-4" />
                Reload Page
              </button>

              <button
                onClick={this.handleReset}
                className="flex w-full items-center justify-center gap-2 rounded-xl bg-slate-700 px-4 py-3 font-medium text-slate-200 hover:bg-slate-600 transition-colors text-xs"
              >
                <Home className="h-4 w-4" />
                Reset Local Cache & Re-open
              </button>
            </div>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}
