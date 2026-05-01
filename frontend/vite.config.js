import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/user': 'http://localhost:8080',
      '/doctor': 'http://localhost:8080',
      '/appointment': 'http://localhost:8080',
      '/records': 'http://localhost:8080',
    },
  },
})
