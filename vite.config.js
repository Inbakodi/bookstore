import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In dev the browser talks only to Vite (same origin), which forwards /api to the Spring Boot backend.
// Override with VITE_API_PROXY_TARGET if the backend runs elsewhere.
const apiTarget = process.env.VITE_API_PROXY_TARGET || 'http://localhost:8081';

// The browser is same-origin with Vite, so the backend should see a plain (non-CORS) request.
// Without this the forwarded Origin header (e.g. http://localhost:4173 for `vite preview`) would be
// checked against the backend's CORS allow-list and rejected with 403.
const apiProxy = {
  '/api': {
    target: apiTarget,
    changeOrigin: true,
    configure: (proxy) => proxy.on('proxyReq', (proxyReq) => proxyReq.removeHeader('origin')),
  },
};

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, open: true, proxy: apiProxy },
  preview: { proxy: apiProxy },
});
