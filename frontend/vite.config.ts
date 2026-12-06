import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // /api へのリクエストを Spring Boot（8080）へ転送する
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
