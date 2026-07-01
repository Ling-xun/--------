import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite 开发配置：启用 Vue 插件，并把 /api 请求代理到 Spring Boot 后端。
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
