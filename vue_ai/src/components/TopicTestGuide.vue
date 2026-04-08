<template>
  <div class="topic-test-guide">
    <div class="guide-container">
      <div class="guide-header">
        <h2>主题测试</h2>
        <div class="guide-subtitle">选择课程章节和题型开始测试</div>
      </div>
      
      <!-- 简化界面 - 只使用可点击的元素 -->
      <div class="simple-interface">
        <!-- 课程选择 -->
        <div class="selection-section">
          <h3>第一步：选择课程</h3>
          <div class="dropdown-container">
            <select id="course-select" v-model="selectedCourse" @change="handleCourseChange">
              <option value="" disabled>请选择课程</option>
              <option v-for="course in courses" :key="course.id" :value="course.id">
                {{ course.bookName }}
              </option>
            </select>
          </div>
        </div>
        
        <!-- 章节选择 -->
        <div class="selection-section">
          <h3>第二步：选择章节</h3>
          <div class="dropdown-container">
            <select id="chapter-select" v-model="selectedChapter" :disabled="!chapters.length">
              <option value="" disabled>请选择章节</option>
              <option v-for="chapter in chapters" :key="chapter.id" :value="chapter.id">
                {{ chapter.chapters || chapter.title }}
              </option>
            </select>
          </div>
        </div>
        
        <!-- 题型选择 - 使用最基本的HTML按钮 -->
        <div class="selection-section">
          <h3>第三步：选择题型</h3>
          <div class="question-type-section">
            <div class="question-type-text">当前选择的题型: <span class="selected-type">{{ getQuestionTypeName }}</span></div>
            
            <div class="question-type-buttons">
              <div class="question-type-row">
                <button type="button" onclick="document.querySelector('#type-1').click()" class="simple-button">单选题</button>
                <button type="button" onclick="document.querySelector('#type-2').click()" class="simple-button">判断题</button>
                <button type="button" onclick="document.querySelector('#type-3').click()" class="simple-button">填空题</button>
              </div>
              
              <!-- 隐藏的单选按钮用于存储状态 -->
              <div style="display: none;">
                <input type="radio" id="type-1" name="question-type" value="1" v-model="selectedType">
                <input type="radio" id="type-2" name="question-type" value="2" v-model="selectedType">
                <input type="radio" id="type-3" name="question-type" value="3" v-model="selectedType">
              </div>
            </div>
          </div>
        </div>
        
        <!-- 开始测试 -->
        <div class="selection-section">
          <h3>第四步：开始测试</h3>
          <div class="start-container">
            <button 
              type="button"
              onclick="if(!this.disabled) window.location.href=document.querySelector('#direct-link').href"
              class="start-button" 
              :disabled="!isFormValid"
            >
              开始测试
            </button>
            
            <div v-if="isFormValid" class="direct-link">
              <p>或者直接点击链接：</p>
              <a :href="directTestUrl" id="direct-link" target="_blank">{{ directTestUrl }}</a>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="guide-tips">
      <h4>测试小贴士</h4>
      <ul>
        <li>完成测试后可以查看详细解析</li>
        <li>支持虚拟人AI讲解题目</li>
        <li>系统会记录您的答题情况，帮助您查漏补缺</li>
      </ul>
      
      <!-- 调试信息 -->
      <div class="debug-info">
        <div>课程ID: {{ selectedCourse }}</div>
        <div>章节ID: {{ selectedChapter }}</div>
        <div>题型: {{ selectedType }}</div>
        <div>表单有效: {{ isFormValid }}</div>
        
        <!-- 手动选择题型的按钮 -->
        <div class="manual-type-selection">
          <h4>手动选择题型</h4>
          <button @click="manualSetType('1')">设置为单选题</button>
          <button @click="manualSetType('2')">设置为判断题</button>
          <button @click="manualSetType('3')">设置为填空题</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { BASE_URL } from '@/config/api'

const route = useRoute();
const emit = defineEmits(['start-test']);

const courses = ref([]);
const chapters = ref([]);
const selectedCourse = ref('');
const selectedChapter = ref('');
const selectedType = ref('1'); // 默认选择单选题

// 获取题型名称
const getQuestionTypeName = computed(() => {
  switch (selectedType.value) {
    case '1': return '单选题';
    case '2': return '判断题';
    case '3': return '填空题';
    default: return '未选择';
  }
});

// 获取预选章节ID（如果有）
const preselectedChapterId = computed(() => {
  const id = route.query.preselectedChapterId;
  console.log('预选章节ID:', id);
  return id;
});

// 检查表单是否有效
const isFormValid = computed(() => {
  return selectedCourse.value && selectedChapter.value && selectedType.value;
});

// 直接测试链接
const directTestUrl = computed(() => {
  if (!isFormValid.value) return '';
  const baseUrl = window.location.origin;
  return `${baseUrl}/aiindex/topic-test?chaptersId=${selectedChapter.value}&type=${selectedType.value}`;
});

// 当课程选择改变时，加载该课程的章节
const handleCourseChange = async () => {
  if (!selectedCourse.value) {
    chapters.value = [];
    selectedChapter.value = '';
    return;
  }
  
  try {
    // 获取章节列表
    const response = await fetch(`${BASE_URL}/api/course/chapter?courseId=${selectedCourse.value}`, {
      headers: {
        'token': localStorage.getItem('token'),
        'userId': localStorage.getItem('userId')
      }
    });
    
    if (!response.ok) {
      throw new Error('获取章节失败');
    }
    
    const data = await response.json();
    if (data.code === 0) {
      chapters.value = data.data || [];
    } else {
      chapters.value = [];
      throw new Error(data.msg || '获取章节失败');
    }
    
    // 如果有章节，默认选择第一个
    if (chapters.value.length > 0) {
      selectedChapter.value = chapters.value[0].id;
    } else {
      selectedChapter.value = '';
    }
  } catch (error) {
    console.error('加载章节失败:', error);
  }
};

// 组件挂载时加载课程列表和上次的选择
onMounted(async () => {
  try {
    // 加载课程列表
    const response = await fetch(`${BASE_URL}/api/course/all`, {
      headers: {
        'token': localStorage.getItem('token'),
        'userId': localStorage.getItem('userId')
      }
    });
    
    if (!response.ok) {
      throw new Error('获取课程列表失败');
    }
    
    const data = await response.json();
    if (data.code === 0) {
      courses.value = data.data || [];
    } else {
      courses.value = [];
      throw new Error(data.msg || '获取课程列表失败');
    }
    
    // 优先处理：如果URL中直接有chaptersId参数，则直接使用它
    if (route.query.chaptersId) {
      console.log('从URL获取到章节ID:', route.query.chaptersId);
      // 需要找到对应章节所属的课程
      await findChapterById(route.query.chaptersId);
      // 如果有题型参数，也设置它
      if (route.query.type) {
        selectedType.value = route.query.type;
      }
      return;
    }
    
    // 其次处理：检查是否有预选章节ID
    if (route.query.preselectedChapterId) {
      console.log('从URL获取到预选章节ID:', route.query.preselectedChapterId);
      await findChapterById(route.query.preselectedChapterId);
      return;
    }
    
    // 最后处理：尝试加载上次的选择
    const savedSelection = localStorage.getItem('lastTopicTestSelection');
    if (savedSelection) {
      const lastSelection = JSON.parse(savedSelection);
      selectedCourse.value = lastSelection.courseId;
      selectedType.value = lastSelection.type;
      
      // 加载章节后再设置上次选择的章节
      await handleCourseChange();
      selectedChapter.value = lastSelection.chapterId;
    }
  } catch (error) {
    console.error('加载课程列表失败:', error);
    ElMessage.error(error.message || '获取课程列表失败');
  }
});

// 统一的根据章节ID查找章节的方法
const findChapterById = async (chapterId) => {
  console.log('开始查找章节ID:', chapterId, '类型:', typeof chapterId);
  
  if (!chapterId) {
    console.error('章节ID为空，无法查找');
    return;
  }
  
  try {
    // 由于没有直接获取单个章节信息的API，我们需要遍历所有课程的章节
    if (courses.value.length === 0) {
      console.warn('课程列表为空，无法查找章节');
      return;
    }
    
    console.log(`开始在${courses.value.length}个课程中查找章节`);
    
    for (const course of courses.value) {
      console.log('检查课程:', course.id, course.bookName);
      
      // 获取该课程的所有章节
      const response = await fetch(`${BASE_URL}/api/course/chapter?courseId=${course.id}`, {
        headers: {
          'token': localStorage.getItem('token'),
          'userId': localStorage.getItem('userId')
        }
      });
      
      if (!response.ok) {
        console.log('获取课程章节失败:', course.id);
        continue;
      }
      
      const data = await response.json();
      if (data.code !== 0) {
        console.log('获取课程章节失败:', data.msg);
        continue;
      }
      
      const chaptersData = data.data;
      console.log(`课程 ${course.bookName} 有 ${chaptersData?.length || 0} 个章节`);
      
      // 检查这个课程的章节中是否包含我们要找的章节ID
      if (chaptersData && Array.isArray(chaptersData)) {
        // 尝试多种方式匹配章节ID
        const foundChapter = chaptersData.find(chapter => {
          const matches = 
            String(chapter.id) === String(chapterId) || 
            String(chapter.bookId) === String(chapterId) ||
            String(chapter.chapterId) === String(chapterId);
          
          if (matches) {
            console.log('匹配成功:', chapter);
          }
          
          return matches;
        });
        
        if (foundChapter) {
          console.log('找到匹配章节:', foundChapter);
          // 找到了对应的课程和章节
          selectedCourse.value = course.id;
          await handleCourseChange(); // 加载该课程的所有章节
          
          // 设置选中的章节 - 使用API返回的章节ID
          selectedChapter.value = foundChapter.id;
          selectedType.value = '1'; // 默认选择单选题
          
          console.log('已设置选中课程:', selectedCourse.value);
          console.log('已设置选中章节:', selectedChapter.value);
          return;
        }
      }
    }
    
    console.warn('在所有课程中未找到对应章节ID:', chapterId);
  } catch (error) {
    console.error('根据章节ID查找章节失败:', error);
  }
};

// 手动设置题型的方法
const manualSetType = (type) => {
  console.log('手动设置题型:', type);
  selectedType.value = type;
};
</script>

<style scoped>
.topic-test-guide {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2rem;
  max-width: 1000px;
  margin: 0 auto;
}

.guide-container {
  width: 100%;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  margin-bottom: 2rem;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.guide-header {
  text-align: center;
  margin-bottom: 2rem;
}

.guide-header h2 {
  font-size: 2rem;
  color: #00e4ff;
  margin-bottom: 0.5rem;
  text-shadow: 0 0 10px rgba(0, 228, 255, 0.5);
}

.guide-subtitle {
  color: #a0a0a0;
  font-size: 1rem;
}

/* 简化界面样式 */
.simple-interface {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.selection-section {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  padding: 1.5rem;
  border: 1px solid rgba(0, 228, 255, 0.1);
}

.selection-section h3 {
  color: #00e4ff;
  margin-top: 0;
  margin-bottom: 1rem;
  font-size: 1.2rem;
  border-bottom: 1px solid rgba(0, 228, 255, 0.2);
  padding-bottom: 0.5rem;
}

.dropdown-container {
  width: 100%;
}

.dropdown-container select {
  width: 100%;
  padding: 0.8rem;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 228, 255, 0.3);
  border-radius: 4px;
  color: #fff;
  font-size: 1rem;
}

.dropdown-container select:focus {
  border-color: #00e4ff;
  outline: none;
}

/* 题型选择部分 */
.question-type-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.question-type-text {
  font-size: 1.1rem;
  color: #a0a0a0;
}

.selected-type {
  color: #00e4ff;
  font-weight: bold;
}

.question-type-buttons {
  margin-top: 1rem;
}

.question-type-row {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.simple-button {
  flex: 1;
  min-width: 100px;
  padding: 1rem;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(0, 228, 255, 0.2);
  border-radius: 8px;
  color: #a0a0a0;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.simple-button:hover {
  border-color: rgba(0, 228, 255, 0.5);
  color: #fff;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 228, 255, 0.2);
}

.start-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.start-button {
  width: 100%;
  max-width: 300px;
  padding: 1rem;
  font-size: 1.2rem;
  font-weight: bold;
  background: linear-gradient(135deg, #00e4ff, #00a0e4);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 1rem;
}

.start-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #00c4ff, #0090d4);
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 228, 255, 0.3);
}

.start-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #666;
}

.direct-link {
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  text-align: center;
  width: 100%;
}

.direct-link p {
  margin-bottom: 0.5rem;
  color: #a0a0a0;
}

.direct-link a {
  color: #00e4ff;
  word-break: break-all;
}

.guide-tips {
  width: 100%;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 12px;
  padding: 1.5rem;
  border: 1px solid rgba(64, 158, 255, 0.1);
}

.guide-tips h4 {
  color: #00e4ff;
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.guide-tips ul {
  padding-left: 1.5rem;
  color: #a0a0a0;
}

.guide-tips li {
  margin-bottom: 0.5rem;
}

.debug-info {
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  border: 1px solid rgba(64, 158, 255, 0.2);
}

.debug-info div {
  margin-bottom: 0.5rem;
  color: rgba(0, 228, 255, 0.7);
}

.manual-type-selection {
  margin-top: 1.5rem;
  padding: 1rem;
  background: rgba(255, 0, 0, 0.1);
  border-radius: 8px;
  border: 1px solid rgba(255, 0, 0, 0.3);
}

.manual-type-selection h4 {
  color: #ff5555;
  margin-bottom: 1rem;
}

.manual-type-selection button {
  margin-right: 0.5rem;
  margin-bottom: 0.5rem;
  padding: 0.5rem 1rem;
  background: linear-gradient(135deg, #ff5555, #cc3333);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.manual-type-selection button:hover {
  background: linear-gradient(135deg, #ff7777, #ee5555);
}
</style> 