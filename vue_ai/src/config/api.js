// API基础URL配置
const API_BASE_URL = '/api';

// 根据环境变量自动判断是使用相对路径还是绝对路径
// 在开发环境中使用localhost:8080，生产环境使用相对路径
const isDevelopment = process.env.NODE_ENV === 'development';
// 生产环境使用空字符串，这样API请求会发送到当前域名下
// 由Nginx的location /api/ 区块负责将请求代理到后端8080端口
const BASE_URL = isDevelopment ? 'http://localhost:8080' : '';

export {
  API_BASE_URL,
  BASE_URL
}; 