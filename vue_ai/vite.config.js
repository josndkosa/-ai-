import { fileURLToPath, URL } from 'node:url';
import path from 'path';
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import react from '@vitejs/plugin-react';
import vueDevTools from 'vite-plugin-vue-devtools';

const BUILD_ID = process.env.BUILD_ID ?? 1001;

// https://vite.dev/config/
export default defineConfig({
  base: '/',
  plugins: [
    vue(),
    react(),
    vueDevTools(),
  ],
  server: {
    port: 3000,
    open: true,
    host: '0.0.0.0',
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
    extensions: ['.js', '.ts', '.jsx', '.tsx', '.vue', '.json', '.scss', '.css'],
  },
  define: {
    'process.env': {
      version: `${process.env.npm_package_version}.${BUILD_ID}`,
      buildTime: new Date().toISOString(),
    },
  },
  worker: {
    format: 'es',
    plugins: []
  },
  optimizeDeps: {
    include: ['monaco-editor/esm/vs/language/json/json.worker',
              'monaco-editor/esm/vs/language/css/css.worker',
              'monaco-editor/esm/vs/language/html/html.worker',
              'monaco-editor/esm/vs/language/typescript/ts.worker',
              'monaco-editor/esm/vs/editor/editor.worker'
    ]
  }
});
