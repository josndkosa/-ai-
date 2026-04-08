import ReactDOM from 'react-dom/client';
import App from './App.tsx';
import { createApp } from 'vue';
import AppVue from './App.vue';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import router from './router';
import 'core-js/stable';
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 初始化 React 应用
ReactDOM.createRoot(document.querySelector('#app') as Element).render(
  <>
    <App />
  </>
);

// 初始化 Vue 应用
const vueApp = createApp(AppVue);
vueApp.use(ElementPlus, {
  locale: zhCn,
});
vueApp.use(router);
vueApp.mount('#app');
