import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App'; // 用于章节测试的虚拟人
import InterviewVirtualModal from './components/InterviewVirtualModal'; // 用于模拟面试的虚拟人

// 确保全局方法可用
export const mountReactApp = (container: HTMLElement, mode: 'test' | 'interview' = 'test') => {
  console.log(`检查认证状态，准备挂载React应用... 模式: ${mode}`);
  
  // 首先严格检查认证状态
  const token = localStorage.getItem('token');
  const userId = localStorage.getItem('userId');
  
  // 如果是面试模式，必须登录
  if (mode === 'interview') {
    if (!token || !userId) {
      console.error('未登录状态！重定向到登录页面');
      // 使用window.location.href直接重定向，绕过Vue Router
      window.location.href = '/login';
      // 显示一个错误信息在容器中
      if (container) {
        container.innerHTML = `
          <div style="padding: 20px; text-align: center; color: #f56c6c; background: #fef0f0; border: 1px solid #fbc4c4; border-radius: 4px;">
            <h3>访问受限</h3>
            <p>您需要登录后才能访问此页面</p>
            <p>正在重定向到登录页面...</p>
          </div>
        `;
      }
      return;
    }
  }
  
  // 正常挂载逻辑
  try {
    // 确保全局对象存在
    if (typeof window.handleTopicExplanation !== 'function') {
      console.log('注册临时的全局handleTopicExplanation方法');
      window.handleTopicExplanation = (text: string) => {
        console.log('临时handleTopicExplanation被调用，内容:', text);
        alert('正在准备虚拟人讲解...');
      };
    }
    
    const root = ReactDOM.createRoot(container);
    // 根据不同场景渲染不同组件
    if (mode === 'interview') {
      root.render(<InterviewVirtualModal />);
      console.log('面试虚拟人组件挂载成功');
    } else {
      root.render(<App />);
      console.log('章节测试虚拟人组件挂载成功');
    }
    
    // 检查方法是否被正确暴露
    setTimeout(() => {
      if (typeof window.handleTopicExplanation === 'function') {
        console.log('全局handleTopicExplanation方法已可用');
      } else {
        console.error('全局handleTopicExplanation方法未正确暴露');
      }
    }, 1000);
    
    return () => {
      console.log('卸载React应用');
      root.unmount();
    };
  } catch (error) {
    console.error('挂载React应用失败:', error);
    throw error;
  }
};

// 确保TypeScript类型定义
declare global {
  interface Window {
    handleTopicExplanation: (text: string) => void;
  }
}
