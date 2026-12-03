import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Pages from 'vite-plugin-pages'
// https://vitejs.dev/config/
export default defineConfig({
  server: {
    host: '0.0.0.0',
    port: 31480, // 可以选择你希望的端口号
    cors: true, // 如果需要支持跨域请求，可以设置为true
    proxy: {
      '/druid': {
        target: `http://10.9.106.35:9090/api/druid`,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/druid/, '')
      }
    },
  },

  base:'/',
  plugins: [
    vue(),

  ],

  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),

    }
  },
  build: {
    chunkSizeWarningLimit: Infinity
  },
  rollupOptions:{
    output:{
      // 最小化拆分包
      manualChunks(id) {
        // 将 node_modules 中的依赖打包
        if (id.includes('node_modules')) {
          return id.toString().split('node_modules/')[1].split('/')[0].toString()
        }
      }
    }
  },
})
