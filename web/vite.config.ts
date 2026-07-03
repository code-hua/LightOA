import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import UnoCSS from 'unocss/vite'
import { resolve } from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  console.log(`\n🚀 启动环境: ${env.VITE_APP_ENV}`)
  console.log(`📡 API 地址: ${env.VITE_API_BASE_URL}\n`)

  return {
    plugins: [vue(), UnoCSS()],
    resolve: {
      alias: {
        '@': resolve(__dirname, './src')
      }
    },
    build: {
      chunkSizeWarningLimit: 2000,
    },
    server: {
      host: '0.0.0.0',
      port: 33001,
      open: false,
      cors: true,
      allowedHosts: true,
      proxy: {
        '/api': {
          target: 'http://127.0.0.1:32001',
          changeOrigin: true,
        },
        '/auth': {
          target: 'http://127.0.0.1:32001',
          changeOrigin: true,
        },
      },
    },
  }
})
