import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    // 配置代理，将/api请求代理到后端服务
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
        // 移除/api前缀，以便与后端控制器路径匹配
        rewrite: (path) => path.replace(/^\/api/, ''),
        // 确保请求头正确传递
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            // 确保Authorization头被正确传递
            if (req.headers.authorization) {
              proxyReq.setHeader('Authorization', req.headers.authorization);
            }
          });
        }
      },
      // 添加对头像文件的代理
      '/avatar': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      '/default-avatar': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      // 添加对文档文件的代理
      '/document': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      // 添加对image/upload路径的代理
      '/image': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      }
    }
  }
})
