<template>
  <div class="code-editor-container">
    <div class="editor-header">
      <el-select v-model="selectedLanguage" placeholder="选择编程语言" @change="handleLanguageChange">
        <el-option
          v-for="lang in languages"
          :key="lang.name"
          :label="`${lang.name} (${lang.version})`"
          :value="lang.name"
        />
      </el-select>
      <el-button type="primary" @click="runCode" :loading="isRunning">运行代码</el-button>
    </div>

    <div class="editor-body">
      <div class="code-area">
        <MonacoEditor
          v-model="code"
          :language="monacoLanguage"
          theme="vs-dark"
          :options="editorOptions"
          @change="onChange"
        />
      </div>
      <div class="input-output-area">
        <el-tabs v-model="activeTab">
          <el-tab-pane :label="selectedLanguage === 'HTML' ? '预览' : '输出'" name="output">
            <div class="output-container" v-loading="isRunning">
              <template v-if="selectedLanguage === 'HTML'">
                <iframe
                  v-if="!isRunning && output"
                  :srcdoc="output"
                  class="html-preview"
                  sandbox="allow-scripts"
                ></iframe>
              </template>
              <template v-else>
                <div class="output-content">
                  <pre v-if="errorMessage" class="error-message">{{ errorMessage }}</pre>
                  <pre v-else>{{ output || (isWaitingForInput ? '程序正在等待输入...' : '') }}</pre>
                  <div v-if="isWaitingForInput" class="input-area">
                    <el-input
                      v-model="currentInput"
                      type="text"
                      placeholder="请输入..."
                      :disabled="isRunning"
                      @keyup.enter="sendInput"
                    >
                      <template #append>
                        <el-button @click="sendInput" :loading="isRunning" :disabled="isRunning">发送</el-button>
                      </template>
                    </el-input>
                  </div>
                </div>
                <div v-if="executionMetrics && (executionMetrics.time || executionMetrics.memory)" class="metrics">
                  <span v-if="executionMetrics.time">⏱ 执行时间: {{ executionMetrics.time }}</span>
                  <span v-if="executionMetrics.memory" style="margin-left: 24px;">💾 内存使用: {{ executionMetrics.memory }}</span>
                </div>
              </template>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import MonacoEditor from '@/components/MonacoEditor.vue'
import request from '@/utils/request'

const languages = ref([
  { name: 'Java', version: '17' },
  { name: 'Python', version: '3.9' },
  { name: 'C++', version: '17' },
  { name: 'JavaScript', version: 'ES6+' },
  { name: 'HTML', version: '5' }
])
const selectedLanguage = ref('')
const code = ref('')
const output = ref('')
const isRunning = ref(false)
const activeTab = ref('output')
const executionMetrics = ref(null)
const errorMessage = ref('')
const monacoLanguage = ref('java')
const editorOptions = {
  fontSize: 14,
  minimap: { enabled: false },
  scrollBeyondLastLine: false,
  automaticLayout: true,
}

const currentInput = ref('')
const isWaitingForInput = ref(false)
const executionId = ref(null)

const languageMap = {
  'Java': 'java',
  'Python': 'python',
  'C++': 'cpp',
  'JavaScript': 'javascript',
  'HTML': 'html'
}
const backendLanguageMap = {
  'Java': 'JAVA',
  'Python': 'PYTHON',
  'C++': 'CPP',
  'JavaScript': 'JAVASCRIPT',
  'HTML': 'HTML'
}

const codeTemplates = {
  'Java': `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}`,
  'Python': `# Python示例代码\nprint("Hello, World!")\na = input("请输入你的名字：")\nprint(f"你的名字是{a}")`,
  'C++': `#include <iostream>\nusing namespace std;\n\nint main() {\n    cout << "Hello, World!" << endl;\n    return 0;\n}`,
  'JavaScript': `// JavaScript示例代码\nconsole.log("Hello, World!");`,
  'HTML': `<!DOCTYPE html>\n<html>\n<head>\n    <title>Hello World</title>\n</head>\n<body>\n    <h1>Hello, World!</h1>\n    <p>This is a sample HTML page.</p>\n</body>\n</html>`
}

const handleLanguageChange = (lang) => {
  monacoLanguage.value = languageMap[lang] || 'plaintext'
  code.value = codeTemplates[lang] || ''
}

const runCode = async () => {
  if (!code.value.trim()) {
    ElMessage.warning('请输入代码')
    return
  }
  isRunning.value = true
  activeTab.value = 'output'
  output.value = ''
  errorMessage.value = ''
  isWaitingForInput.value = false
  currentInput.value = ''
  executionId.value = null
  executionMetrics.value = null

  try {
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.error('请先登录')
      isRunning.value = false
      return
    }
    const response = await request({
      url: '/api/code/execute',
      method: 'post',
      headers: {
        'Content-Type': 'application/json',
        'token': token,
        'Authorization': `Bearer ${token}`
      },
      data: {
        code: code.value,
        language: backendLanguageMap[selectedLanguage.value]
      }
    })
    if (response.code === 0) {
      const data = response.data
      if (data.success === false) {
        errorMessage.value = data.error || '执行失败'
        output.value = ''
        isWaitingForInput.value = false
        executionMetrics.value = null
        return
      }
      executionId.value = data.executionId
      output.value = data.output || ''
      errorMessage.value = ''
      isWaitingForInput.value = !!data.requiresInput
      currentInput.value = ''
      if (data.executionTime || data.memoryUsage) {
        executionMetrics.value = {
          time: data.executionTime ? `${data.executionTime}ms` : '',
          memory: data.memoryUsage || ''
        }
      } else {
        executionMetrics.value = null
      }
    } else {
      throw new Error(response.msg || '执行失败')
    }
  } catch (error) {
    errorMessage.value = error.message
    output.value = ''
    ElMessage.error('执行失败: ' + error.message)
  } finally {
    isRunning.value = false
  }
}

const sendInput = async () => {
  if (!currentInput.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  isRunning.value = true
  try {
    const token = localStorage.getItem('token')
    const response = await request({
      url: '/api/code/input',
      method: 'post',
      headers: {
        'Content-Type': 'application/json',
        'token': token,
        'Authorization': `Bearer ${token}`
      },
      data: {
        executionId: executionId.value,
        input: currentInput.value
      }
    })
    if (response.code === 0) {
      const data = response.data
      if (data.success === false) {
        errorMessage.value = data.error || '输入处理失败'
        output.value = ''
        isWaitingForInput.value = false
        executionMetrics.value = null
        return
      }
      output.value = data.output || ''
      errorMessage.value = ''
      isWaitingForInput.value = !!data.requiresInput
      currentInput.value = ''
      if (data.executionTime || data.memoryUsage) {
        executionMetrics.value = {
          time: data.executionTime ? `${data.executionTime}ms` : '',
          memory: data.memoryUsage || ''
        }
      } else {
        executionMetrics.value = null
      }
    } else {
      throw new Error(response.msg || '输入处理失败')
    }
  } catch (error) {
    errorMessage.value = error.message
    output.value = ''
    ElMessage.error('输入处理失败: ' + error.message)
  } finally {
    isRunning.value = false
  }
}

const onChange = (value) => {
  code.value = value
}

watch(selectedLanguage, (newLang) => {
  if (newLang) {
    handleLanguageChange(newLang)
  }
}, { immediate: true })
</script>

<style scoped>
.code-editor-container {
  height: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  background-color: #1e1e1e;
}
.editor-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}
.editor-body {
  flex: 1;
  display: flex;
  gap: 16px;
  min-height: 0;
}
.code-area {
  flex: 2;
  min-width: 0;
}
.input-output-area {
  flex: 1;
  min-width: 300px;
  background-color: #252525;
  border-radius: 4px;
  padding: 16px;
  display: flex;
  flex-direction: column;
}
.output-container {
  height: 100%;
  overflow: auto;
}
.output-content {
  background-color: #181c24;
  color: #e6e6e6;
  padding: 18px;
  border-radius: 6px;
  font-family: 'JetBrains Mono', 'Menlo', 'Consolas', monospace;
  white-space: pre-wrap;
  word-break: break-word;
  min-height: 120px;
  max-height: 350px;
  overflow-y: auto;
  font-size: 15px;
}
.output-content pre {
  margin: 0;
  padding: 0;
}
.error-message {
  color: #f56c6c;
  background-color: #fef0f0;
  padding: 10px;
  border-radius: 4px;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: monospace;
  margin: 0;
}
.input-area {
  margin-top: 16px;
  padding: 12px;
  background-color: #23272f;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.input-area .el-input {
  width: 100%;
}
.input-area .el-input__inner {
  background-color: #181c24;
  color: #fff;
  border: 1px solid #404040;
  font-size: 15px;
}
.input-area .el-input__inner:focus {
  border-color: #409eff;
}
.input-area .el-button {
  background-color: #409eff;
  border-color: #409eff;
  color: #fff;
}
.input-area .el-button:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}
.metrics {
  margin-top: 12px;
  padding: 10px 0 0 0;
  border-top: 1px solid #333;
  color: #a0e7e5;
  font-size: 15px;
  font-family: 'JetBrains Mono', 'Menlo', 'Consolas', monospace;
  display: flex;
  align-items: center;
  gap: 24px;
}
.html-preview {
  width: 100%;
  height: 100%;
  border: none;
  background-color: white;
}
</style> 