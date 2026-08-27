import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// https://vitejs.dev/config/
export default defineConfig(({ command, mode }) => {
  // Use '/Miyawa/' for GitHub Pages builds, and '/' for Google AI Studio / local development
  const isGitHubPages = process.env.GITHUB_ACTIONS === 'true' || process.env.DEPLOY_TARGET === 'gh-pages';
  const base = isGitHubPages ? '/Miyawa/' : (process.env.VITE_BASE || '/');

  return {
    plugins: [react()],
    base,
    build: {
      outDir: 'dist',
      sourcemap: false,
      rollupOptions: {
        output: {
          manualChunks: {
            vendor: ['react', 'react-dom'],
            firebase: ['firebase/app', 'firebase/auth', 'firebase/firestore'],
            icons: ['lucide-react']
          }
        }
      }
    },
    server: {
      port: 3000,
      host: true
    }
  };
});
