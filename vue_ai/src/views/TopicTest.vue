<template>
  <div>
    <!-- 当没有查询参数时显示引导页面 -->
    <TopicTestGuide v-if="!hasQueryParams" @start-test="handleStartTest" />
    
    <!-- 有查询参数时显示测试内容 -->
    <div v-else class="container">
      <div class="test-header">
    <h2 class="title">章节检测</h2>
        <div class="test-controls">
          <el-button type="primary" size="small" @click="showSelectionDialog">
            更换测试内容
          </el-button>
        </div>
      </div>
      
    <ul class="topic-list">
      <li v-for="topic in topics" :key="topic.id" class="topic-item">
        <div class="topic-card">
          <strong class="topic-title" v-html="formatTopic(topic.topic)"></strong>
          
          <!-- 选项区域 -->
          <div class="options-section">
            <div v-if="type === '1'" class="multiple-choice">
              <button 
                v-for="(opt, index) in ['A', 'B', 'C', 'D']"
                :key="index"
                class="option-button choice"
                :class="{ 
                  'correct': buttonStates[topic.id]?.correct === opt,
                  'incorrect': buttonStates[topic.id]?.incorrect.includes(opt)
                }"
                @click="selectAnswer(topic.id, opt)"
              >
                {{ opt }} {{ topic[`option${opt}`] }}
              </button>
            </div>
            
            <!-- 其他类型题目结构保持不变，仅添加样式类名 -->
            <div v-else-if="type === '2'" class="judgement-buttons">
              <button 
                v-for="choice in ['正确', '错误']"
                :key="choice"
                class="option-button judgement"
                :class="{ 
                  'correct': buttonStates[topic.id]?.correct === choice,
                  'incorrect': buttonStates[topic.id]?.incorrect.includes(choice)
                }"
                @click="selectAnswer(topic.id, choice)"
              >
                {{ choice }}
              </button>
            </div>
            
            <!-- 填空题部分 -->
            <div v-else-if="type === '3'" class="fill-blank">
              <!-- 多个输入框的情况 -->
              <template v-if="(topic.topic.match(/_{2,}/g) || []).length > 1">
                <div v-for="(_, index) in topic.answer.split(',')" :key="index" class="fill-blank-item">
                  <el-input 
                    v-model="selectedAnswers[topic.id][index]" 
                    :placeholder="`请输入第${index + 1}空答案`"
                    class="answer-input"
                    @input="handleInputChange(topic.id, index, $event)"
                  />
                </div>
                <button 
                  class="option-button submit-btn" 
                  @click="submitAnswer(topic.id, combineAnswers(selectedAnswers[topic.id]))"
                >
                  提交
                </button>
              </template>
              <!-- 单个输入框的情况 -->
              <template v-else>
                <el-input 
                  v-model="selectedAnswers[topic.id]" 
                  placeholder="请输入答案"
                  class="answer-input"
                />
                <button class="option-button submit-btn" @click="submitAnswer(topic.id)">提交</button>
              </template>
            </div>
            
            <!-- 提示信息添加动画效果 -->
            <transition name="slide-fade">
              <div v-if="submitted.includes(topic.id)" class="feedback-section">
                <el-alert
                  :type="isCorrectAnswer(topic.id, selectedAnswers[topic.id]) ? 'success' : 'error'"
                  :title="isCorrectAnswer(topic.id, selectedAnswers[topic.id]) ? '回答正确！' : '回答错误'"
                  :description="!isCorrectAnswer(topic.id, selectedAnswers[topic.id]) ? `正确答案是：${topic.answer}` : ''"
                  show-icon
                  :closable="false"
                />
              </div>
            </transition>
          </div>
          
          <!-- 虚拟人讲解按钮样式更新 -->
          <button class="option-button virtual-btn" @click="triggerVirtualExplanation(topic)">
            <i class="icon icon-virtual"></i>
            虚拟讲解
          </button>
        </div>
      </li>
    </ul>
      
      <!-- 无题目时显示提示 -->
      <div v-if="topics.length === 0 && hasQueryParams" class="no-topics">
        <div class="no-topics-icon">📚</div>
        <h3>暂无题目</h3>
        <p>当前章节暂无{{ getQuestionTypeName() }}题目</p>
        <el-button type="primary" @click="showSelectionDialog">选择其他章节或题型</el-button>
      </div>
    </div>
  </div>
  
  <!-- 新增：挂载 App.tsx虚拟人部分 -->
  <div id="react-app" class="xnr" style="position: fixed; bottom: 0; right: 0; width: 720px; height: 1280px; z-index: 1000;"></div>

  <!-- 选择对话框 -->
  <el-dialog
    v-model="selectionDialogVisible"
    title="选择测试内容"
    width="500px"
    destroy-on-close
  >
    <TopicTestGuide @start-test="handleStartTest" />
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { mountReactApp } from '@/ReactWrapper';
import { ElMessageBox, ElMessage } from 'element-plus';
import TopicTestGuide from '@/components/TopicTestGuide.vue';
import { BASE_URL } from '@/config/api'

const router = useRouter();
const route = useRoute();

// 接收路由props
const props = defineProps({
  chaptersId: String,
  type: String
});

const topics = ref([]);
const selectedAnswers = ref({}); // 用于存储用户选择的答案
const type = ref(route.query.type || props.type); // 获取题目类型，优先使用路由查询参数
const submitted = ref([]); // 用于记录已提交的题目ID
const buttonStates = ref({}); // 新增：用于存储每个题目的按钮状态
const selectionDialogVisible = ref(false); // 选择对话框可见性

// 检查是否有查询参数
const hasQueryParams = computed(() => {
  const hasChapterId = !!route.query.chaptersId || !!props.chaptersId;
  const hasType = !!route.query.type || !!props.type;
  
  console.log('查询参数检查:', {
    chaptersId: route.query.chaptersId || props.chaptersId,
    type: route.query.type || props.type,
    hasChapterId,
    hasType
  });
  
  // 只有同时有章节ID和题型参数才显示测试内容
  return hasChapterId && hasType;
});

// 获取题目类型名称
const getQuestionTypeName = () => {
  const typeMap = {
    '1': '单选',
    '2': '判断',
    '3': '填空'
  };
  return typeMap[type.value] || '';
};

// 显示选择对话框
const showSelectionDialog = () => {
  selectionDialogVisible.value = true;
};

// 挂载 React 组件和初始化数据
onMounted(async () => {
  console.log('TopicTest组件挂载，URL:', window.location.href);
  console.log('路由参数:', route.query);
  console.log('Props参数:', props);
  
  // 检查URL参数，如果有必要，手动解析
  const urlParams = new URLSearchParams(window.location.search);
  const chaptersIdFromUrl = urlParams.get('chaptersId');
  const typeFromUrl = urlParams.get('type');
  
  console.log('从URL直接解析的参数:', {
    chaptersId: chaptersIdFromUrl,
    type: typeFromUrl
  });
  
  // 如果路由参数没有正确传递，但URL中有参数，则手动设置
  if ((!route.query.chaptersId && chaptersIdFromUrl) || (!route.query.type && typeFromUrl)) {
    console.log('使用URL直接解析的参数');
    // 强制刷新数据
    if (chaptersIdFromUrl) {
      type.value = typeFromUrl || '1';
      await loadTopicsWithParams(chaptersIdFromUrl, type.value);
    }
  } else {
    // 正常加载题目
    loadTopics();
  }
  
  // 挂载React组件
  await nextTick(); // 确保 Vue 组件完全挂载后再进行操作
  initReactComponent();
});

// 初始化React组件
const initReactComponent = async () => {
  try {
  const container = document.getElementById('react-app');
  if (!container) {
    console.error('React 容器未找到，请检查 DOM 结构是否正确');
    return;
  }

    // 确保全局方法已注册
    if (typeof window.handleTopicExplanation !== 'function') {
      console.log('注册全局handleTopicExplanation方法');
      
      // 先注册一个临时方法
      window.handleTopicExplanation = (text) => {
        console.log('临时handleTopicExplanation被调用，内容:', text);
        ElMessage({
          message: '正在准备虚拟人讲解...',
          type: 'info'
        });
      };
    }

  try {
      // 使用'test'模式挂载React组件
      await mountReactApp(container, 'test');
    console.log('React 组件挂载成功');
      
      // 延迟检查方法是否被正确覆盖
      setTimeout(() => {
        if (typeof window.handleTopicExplanation === 'function') {
          console.log('全局handleTopicExplanation方法已可用');
        } else {
          console.error('全局handleTopicExplanation方法仍然不可用');
        }
      }, 1000);
    } catch (error) {
      console.error('React 组件挂载失败:', error.message || error);
    }
  } catch (error) {
    console.error('初始化React组件失败:', error);
  }
};

// 卸载 React 组件
onUnmounted(() => {
  const container = document.getElementById('react-app');
  if (container) {
    container.innerHTML = ''; // 清理 React 组件
  }
  
  // 清理全局方法
  if (window.handleTopicExplanation) {
    console.log('清理全局handleTopicExplanation方法');
    // 不直接删除，而是设置为空函数，避免其他地方调用时出错
    window.handleTopicExplanation = function() {
      console.warn('虚拟人组件已卸载，无法使用讲解功能');
    };
  }
});

// 加载题目数据
const loadTopics = async () => {
  if (!hasQueryParams.value) {
    console.log('没有查询参数，不加载题目');
    return;
  }
  
  try {
    const chaptersId = route.query.chaptersId || props.chaptersId;
    const questionType = route.query.type || props.type;

    console.log('开始加载题目，章节ID:', chaptersId, '题型:', questionType);

    const response = await fetch(`${BASE_URL}/api/topics`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': localStorage.getItem('token'),
        'userId': localStorage.getItem('userId')
      },
      body: JSON.stringify({
        chaptersId,
        type: questionType
      })
    });

    if (!response.ok) {
      throw new Error(`网络响应错误: ${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    console.log(`成功获取到 ${data.length} 个题目`);
    
    topics.value = data.map(topic => ({
      ...topic,
      topic: formatTopic(topic.topic) // 处理 topic 中的换行符
    }));
    
    // 初始化答案存储
    topics.value.forEach(topic => {
      if (questionType === '3' && (topic.topic.match(/_{2,}/g) || []).length > 1) {
        selectedAnswers.value[topic.id] = [];
      } else {
        selectedAnswers.value[topic.id] = '';
      }
    });
    
    if (topics.value.length === 0) {
      console.log('未找到任何题目');
      ElMessage.warning('当前章节没有可用的题目');
    }
  } catch (error) {
    console.error('获取题目失败:', error);
    ElMessage.error(`获取题目失败: ${error.message}`);
  }
};

// 添加一个直接使用参数加载题目的方法
const loadTopicsWithParams = async (chaptersId, questionType) => {
  if (!chaptersId || !questionType) {
    console.error('缺少必要参数');
    return;
  }
  
  console.log('使用指定参数加载题目:', {chaptersId, questionType});
  
  try {
    const response = await fetch(`${BASE_URL}/api/topics`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': localStorage.getItem('token'),
        'userId': localStorage.getItem('userId')
      },
      body: JSON.stringify({
        chaptersId,
        type: questionType
      })
    });

    if (!response.ok) {
      throw new Error(`网络响应错误: ${response.status} ${response.statusText}`);
    }

    const data = await response.json();
    console.log(`成功获取到 ${data.length} 个题目`);
    
    topics.value = data.map(topic => ({
      ...topic,
      topic: formatTopic(topic.topic) // 处理 topic 中的换行符
    }));
    
    // 初始化答案存储
    topics.value.forEach(topic => {
      if (questionType === '3' && (topic.topic.match(/_{2,}/g) || []).length > 1) {
        selectedAnswers.value[topic.id] = [];
      } else {
        selectedAnswers.value[topic.id] = '';
      }
    });
    
    if (topics.value.length === 0) {
      console.log('未找到任何题目');
      ElMessage.warning('当前章节没有可用的题目');
    }
  } catch (error) {
    console.error('获取题目失败:', error);
    ElMessage.error(`获取题目失败: ${error.message}`);
  }
};

// 监听路由参数变化
watch(() => [route.query.chaptersId, route.query.type], ([newChapterId, newType]) => {
  console.log('路由参数变化:', { chaptersId: newChapterId, type: newType });
  if (newChapterId && newType) {
    // 清空之前的状态
    topics.value = [];
    selectedAnswers.value = {};
    submitted.value = [];
    buttonStates.value = {};
    
    // 更新类型
    type.value = newType;
    
    // 重新加载题目
    loadTopics();
  }
}, { immediate: false });

// 新增：格式化 topic 方法，将换行符转换为 <br>
const formatTopic = (text) => {
  // 计算下划线的数量来确定需要几个输入框
  const underlineCount = (text.match(/_{2,}/g) || []).length;
  if (underlineCount > 1) {
    // 如果有多个空，替换为编号的下划线
    let count = 1;
    return text.replace(/_{2,}/g, () => `(空${count++})`);
  }
  return text.replace(/\n/g, '<br>');
};

const selectAnswer = (topicId, answer) => {
  selectedAnswers.value[topicId] = answer;
  // 对于选择题和判断题，点击后立即进行正确性判断
  if (type.value === '1' || type.value === '2') {
    const topic = topics.value.find(topic => topic.id === topicId);
    const isCorrect = isCorrectAnswer(topicId, answer);
    
    if (isCorrect) {
      // 答案正确时，只标记正确答案
      buttonStates.value[topicId] = { correct: answer, incorrect: [] };
    } else {
      // 答案错误时，标记错误答案并显示正确答案
      buttonStates.value[topicId] = { 
        correct: topic.answer, 
        incorrect: [answer] 
      };
    }
    // 记录已提交的题目ID
    submitted.value.push(topicId);
  }
};

const submitAnswer = (topicId, userAnswer) => {
  const topic = topics.value.find(topic => topic.id === topicId);
  if (type.value === '3') {
    // 对于填空题，提交时进行正确性判断并更新状态
    const isCorrect = isCorrectAnswer(topicId, userAnswer);
    
    if (isCorrect) {
      buttonStates.value[topicId] = { correct: userAnswer, incorrect: [] };
    } else {
      buttonStates.value[topicId] = { 
        correct: topic.answer, 
        incorrect: [userAnswer] 
      };
    }
    // 记录已提交的题目ID
    submitted.value.push(topicId);
  }
};

const isCorrectAnswer = (topicId, userAnswer) => {
  const topic = topics.value.find(topic => topic.id === topicId);
  if (!topic || !userAnswer) return false;

  // 对于填空题，需要处理多个空的情况
  if (type.value === '3') {
    // 将用户答案和正确答案按逗号分割
    const userAnswers = userAnswer.split(',').map(ans => ans.toLowerCase().trim());
    const correctAnswers = topic.answer.split(',').map(ans => ans.toLowerCase().trim());

    // 如果空的数量不匹配，直接返回false
    if (userAnswers.length !== correctAnswers.length) return false;

    // 逐个比较每个空的答案
    return userAnswers.every((ans, index) => ans === correctAnswers[index]);
  }

  // 对于选择题和判断题，统一使用大写进行比较
  if (type.value === '1' || type.value === '2') {
    const normalizedUserAnswer = userAnswer.trim().toUpperCase();
    const normalizedCorrectAnswer = topic.answer.trim().toUpperCase();
    return normalizedUserAnswer === normalizedCorrectAnswer;
  }

  return false;
};

// 新增：触发虚拟人讲解的方法
const triggerVirtualExplanation = (topic) => {
  let fullContent = `题目: ${topic.topic}\n`;
  if (type.value === '1') {
    fullContent += `选项A: ${topic.optionA}\n选项B: ${topic.optionB}\n选项C: ${topic.optionC}\n选项D: ${topic.optionD}`;
  } else if (type.value === '2') {
    fullContent += `选项: 正确 / 错误`;
  } else if (type.value === '3') {
    fullContent += `填空题，请输入答案。`;
  }

  console.log('准备调用虚拟人讲解，内容:', fullContent);

  try {
  // 调用 React 组件的方法
  const reactApp = document.getElementById('react-app');
  if (!reactApp) {
    console.error('React 容器未找到，请检查 DOM 结构是否正确');
      ElMessage.warning('虚拟人组件未准备好，请稍后再试');
    return;
  }

    // 直接调用全局方法
    if (typeof window.handleTopicExplanation === 'function') {
      console.log('调用全局handleTopicExplanation方法');
      window.handleTopicExplanation(fullContent);
  } else {
      console.error('全局方法handleTopicExplanation未定义');
      
      // 尝试手动注册全局方法
      window.handleTopicExplanation = (text) => {
        console.log('手动注册的handleTopicExplanation被调用，内容:', text);
        // 显示一个弹窗，让用户知道虚拟人功能不可用
        ElMessageBox.alert(
          '虚拟人讲解功能暂时不可用，请刷新页面后重试。',
          '功能提示',
          { confirmButtonText: '确定' }
        );
      };
      
      // 尝试调用手动注册的方法
      window.handleTopicExplanation(fullContent);
    }
  } catch (error) {
    console.error('调用虚拟人讲解失败:', error);
    ElMessage.error('虚拟人讲解功能出现错误');
  }
};

// 添加处理多个输入框的逻辑
const handleInputChange = (topicId, index, value) => {
  // 确保 selectedAnswers[topicId] 是一个数组
  if (!Array.isArray(selectedAnswers.value[topicId])) {
    selectedAnswers.value[topicId] = [];
  }
  // 更新对应位置的答案
  selectedAnswers.value[topicId][index] = value;
};

// 在提交时合并多个答案
const combineAnswers = (answers) => {
  if (!Array.isArray(answers)) return answers;
  return answers.join(',');
};

// 处理TopicTestGuide组件的开始测试事件
const handleStartTest = (data) => {
  console.log('收到开始测试事件，参数:', data);
  
  if (data && data.chaptersId && data.type) {
    selectionDialogVisible.value = false;
    
    // 清空之前的状态
    topics.value = [];
    selectedAnswers.value = {};
    submitted.value = [];
    buttonStates.value = {};
    
    // 更新类型
    type.value = data.type;
    
    // 使用window.location.href强制页面完全刷新
    const baseUrl = window.location.origin;
    window.location.href = `${baseUrl}/aiindex/topic-test?chaptersId=${data.chaptersId}&type=${data.type}`;
  }
};
</script>

<style scoped>
/* 优化容器样式 */
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
  background: rgba(0, 0, 0, 0.2);
  min-height: 100vh;
  border-radius: 12px;
}

.test-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.title {
  color: #00e4ff;
  margin: 0;
  font-size: 2rem;
  position: relative;
  text-shadow: 0 0 10px rgba(0, 228, 255, 0.5);
}

.topic-list {
  list-style: none;
  padding: 0;
}

.topic-item {
  margin-bottom: 2rem;
  transition: transform 0.3s ease;
}

.topic-item:hover {
  transform: translateY(-3px);
}

.topic-card {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 228, 255, 0.2);
}

.topic-card:hover {
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.3);
  border-color: rgba(0, 228, 255, 0.4);
}

.topic-title {
  display: block;
  color: #fff;
  font-size: 1.1rem;
  line-height: 1.6;
  margin-bottom: 1.2rem;
  padding-bottom: 0.8rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

/* 优化选项按钮样式 */
.options-section {
  margin: 1rem 0;
}

.option-button {
  display: inline-flex;
  align-items: center;
  padding: 0.8rem 1.2rem;
  margin: 0.4rem;
  border-radius: 8px;
  font-size: 0.95rem;
  transition: all 0.2s ease;
  border: 1px solid transparent;
  cursor: pointer;
  min-width: 120px;
  justify-content: center;
}

.choice {
  background: rgba(0, 0, 0, 0.3);
  color: #a0a0a0;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.choice:hover {
  background: rgba(0, 228, 255, 0.1);
  border-color: rgba(0, 228, 255, 0.3);
  color: #fff;
}

.judgement {
  min-width: 90px;
  background: rgba(0, 0, 0, 0.3);
  color: #a0a0a0;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.judgement:hover {
  background: rgba(0, 228, 255, 0.1);
  border-color: rgba(0, 228, 255, 0.3);
  color: #fff;
}

/* 优化正确/错误状态样式 */
.correct {
  background: rgba(40, 167, 69, 0.2) !important;
  border-color: #28a745 !important;
  color: #28a745;
  animation: correct-pulse 0.5s ease;
}

.incorrect {
  background: rgba(220, 53, 69, 0.2) !important;
  border-color: #dc3545 !important;
  color: #dc3545;
  animation: incorrect-shake 0.5s ease;
}

/* 添加动画效果 */
@keyframes correct-pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}

@keyframes incorrect-shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

/* 优化填空题样式 */
.fill-blank {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 1rem;
  margin: 1rem 0;
}

.fill-blank-item {
  flex: 1;
  min-width: 200px;
  max-width: 300px;
}

.answer-input {
  width: 100%;
}

.submit-btn {
  background: linear-gradient(135deg, #00e4ff, #00a0e4);
  color: white;
  border: none;
  padding: 0.8rem 1.5rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #00c4ff, #0090d4);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 228, 255, 0.3);
}

/* 优化虚拟讲解按钮样式 */
.virtual-btn {
  background: rgba(0, 228, 255, 0.1);
  color: #00e4ff;
  margin-top: 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.2rem;
  border-radius: 8px;
  border: 1px solid rgba(0, 228, 255, 0.3);
  transition: all 0.3s ease;
}

.virtual-btn:hover {
  background: rgba(0, 228, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 0 15px rgba(0, 228, 255, 0.2);
}

.icon-virtual {
  width: 18px;
  height: 18px;
  background: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%2300e4ff"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm-1-13h2v6h-2zm0 8h2v2h-2z"/></svg>') no-repeat;
}

/* 优化反馈信息样式 */
.feedback-section {
  margin-top: 1rem;
  padding: 1rem;
  border-radius: 8px;
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
  animation: feedback-fade-in 0.3s ease;
}

@keyframes feedback-fade-in {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 优化 el-alert 样式 */
:deep(.el-alert) {
  margin: 0;
  padding: 12px 16px;
  border-radius: 6px;
  background-color: transparent;
}

:deep(.el-alert--success) {
  background-color: rgba(40, 167, 69, 0.1);
  border: 1px solid rgba(40, 167, 69, 0.3);
}

:deep(.el-alert--error) {
  background-color: rgba(220, 53, 69, 0.1);
  border: 1px solid rgba(220, 53, 69, 0.3);
}

:deep(.el-alert__title) {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
}

:deep(.el-alert__description) {
  margin-top: 4px;
  font-size: 13px;
  color: #a0a0a0;
}

/* 优化过渡动画 */
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(10px);
  opacity: 0;
}

/* 无题目时的样式 */
.no-topics {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  text-align: center;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 12px;
  border: 1px dashed rgba(0, 228, 255, 0.3);
  margin: 2rem 0;
}

.no-topics-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.no-topics h3 {
  color: #00e4ff;
  margin-bottom: 0.5rem;
}

.no-topics p {
  color: #a0a0a0;
  margin-bottom: 1.5rem;
}
</style>