// WHAT: Vite config. WHY: fast dev server + React plugin.
// HOW: /api is proxied to the backend so the browser avoids CORS in dev;
//      set VITE_API_BASE_URL in .env to call a different host directly.
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  // Relative base so the build works under the GitHub Pages repo sub-path.
  base: './',
  plugins: [react()],
  server: {
    port: 5174,
    proxy: {
      '/api': {
        target: process.env.VITE_PROXY_TARGET || 'http://localhost:8082',
        changeOrigin: true,
      },
    },
  },
});
