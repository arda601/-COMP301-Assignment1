import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  return {
    plugins: [react()],
    server: {
      port: 5173,
      // During development the browser calls /api on the Vite server, which forwards the request
      // to station-service. Point API_PROXY_TARGET at the API gateway once it is available.
      proxy: {
        '/api': {
          target: env.API_PROXY_TARGET ?? 'http://localhost:8082',
          changeOrigin: true,
        },
      },
    },
  }
})
