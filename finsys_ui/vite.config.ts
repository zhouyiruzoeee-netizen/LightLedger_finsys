import { defineConfig } from "vite"
import vue from "@vitejs/plugin-vue"
import path from "path"

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "src"),
    },
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // 不进行 rewrite，直接转发到后端（后端接口路径就是 /auth/login, /ap/bills 等）
        // 前端统一使用 /api 前缀，后端接口保持原样
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
