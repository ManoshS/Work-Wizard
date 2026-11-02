import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// Proxy /api to the Spring Boot backend so the browser stays same-origin
// (the backend has no CORS config).
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
