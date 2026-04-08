<template>
  <div class="resume-builder">
    <el-row :gutter="0">
      <el-col :span="12">
        <div class="builder-section">
          <h2>创建您的简历</h2>
          
          <!-- 模板选择 -->
          <div class="template-selection">
            <h3>选择模板</h3>
            <div class="template-grid">
              <div 
                v-for="template in templates" 
                :key="template.id"
                class="template-item"
                :class="{ active: selectedTemplate === template.id }"
                @click="selectTemplate(template.id)"
              >
                <img :src="template.previewUrl" alt="模板预览">
                <span class="template-name">{{ template.name }}</span>
              </div>
            </div>
          </div>
          
          <!-- 内容编辑区 -->
          <el-form :model="resumeForm" label-position="top">
            <!-- 基本信息 -->
            <div class="section-container">
              <div class="section-header">
                <h3>基本信息</h3>
              </div>
              <div class="section-content">
                <!-- 头像上传 -->
                <div class="avatar-upload">
                  <el-upload
                    class="avatar-uploader"
                    action="#"
                    :show-file-list="false"
                    :auto-upload="false"
                    :on-change="handleAvatarChange"
                  >
                    <img v-if="resumeForm.avatar" :src="resumeForm.avatar" class="avatar" />
                    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                  </el-upload>
                  <div class="avatar-tip">点击上传头像</div>
                </div>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="姓名">
                      <el-input v-model="resumeForm.name" placeholder="请输入姓名"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="性别">
                      <el-input v-model="resumeForm.gender" placeholder="请输入性别"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="年龄">
                      <el-input v-model="resumeForm.age" placeholder="请输入年龄"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="电话">
                      <el-input v-model="resumeForm.phone" placeholder="请输入电话"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="24">
                    <el-form-item label="邮箱">
                      <el-input v-model="resumeForm.email" placeholder="请输入邮箱"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>
            </div>
            
            <!-- 求职意向 -->
            <div class="section-container">
              <div class="section-header">
                <h3>求职意向</h3>
              </div>
              <div class="section-content">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="意向岗位">
                      <el-input v-model="resumeForm.jobIntension" placeholder="请输入意向岗位"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="意向城市">
                      <el-input v-model="resumeForm.city" placeholder="请输入意向城市"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="20">
                  <el-col :span="12">
                    <el-form-item label="期望薪资">
                      <el-input v-model="resumeForm.salary" placeholder="请输入期望薪资"></el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="求职类型">
                      <el-input v-model="resumeForm.jobType" placeholder="请输入求职类型"></el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>
            </div>
            
            <!-- 自我评价 -->
            <div class="section-container">
              <div class="section-header">
                <h3>自我评价</h3>
              </div>
              <div class="section-content">
                <quill-editor
                  v-model:content="resumeForm.profile"
                  contentType="html"
                  theme="snow"
                  style="min-height:120px"
                  :toolbar="quillToolbar"
                />
                <div class="ai-optimize-btn">
                  <el-button 
                    size="small" 
                    type="primary" 
                    :icon="Edit" 
                    @click="showAiOptimize('profile', resumeForm.profile)"
                    :loading="optimizing.profile"
                  >
                    AI优化
                  </el-button>
                </div>
              </div>
            </div>
            
            <!-- 教育经历 -->
            <div class="section-container" v-if="showEducation">
              <div class="section-header">
                <h3>教育经历</h3>
                <el-button size="small" type="danger" @click="showEducation = false">删除模块</el-button>
                <el-button size="small" @click="addEducation">添加一条</el-button>
              </div>
              <div class="section-content">
                <div v-for="(edu, idx) in educationList" :key="idx" style="margin-bottom: 18px; border-bottom: 1px dashed #eee; padding-bottom: 10px;">
                  <el-form-item label="学校">
                    <el-input v-model="edu.school" placeholder="请输入学校名称"></el-input>
                  </el-form-item>
                  <el-form-item label="专业">
                    <el-input v-model="edu.major" placeholder="请输入专业"></el-input>
                  </el-form-item>
                  <el-form-item label="学历">
                    <el-input v-model="edu.degree" placeholder="请输入学历"></el-input>
                  </el-form-item>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="开始时间">
                        <el-input v-model="edu.start" placeholder="请输入开始时间"></el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="结束时间">
                        <el-input v-model="edu.end" placeholder="请输入结束时间"></el-input>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="描述">
                    <quill-editor
                      v-model:content="edu.desc"
                      contentType="html"
                      theme="snow"
                      style="min-height:80px"
                      :toolbar="quillToolbar"
                    />
                    <div class="ai-optimize-btn">
                      <el-button 
                        size="small" 
                        type="primary" 
                        :icon="Edit" 
                        @click="showAiOptimize('education', edu.desc, idx)"
                        :loading="optimizing.education === idx"
                      >
                        AI优化
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-button size="small" type="danger" @click="removeEducation(idx)" v-if="educationList.length > 1">删除</el-button>
                </div>
              </div>
            </div>
            
            <!-- 工作经历 -->
            <div class="section-container" v-if="showWork">
              <div class="section-header">
                <h3>工作经历</h3>
                <el-button size="small" type="danger" @click="showWork = false">删除模块</el-button>
                <el-button size="small" @click="addWork">添加一条</el-button>
              </div>
              <div class="section-content">
                <div v-for="(work, idx) in workList" :key="idx" style="margin-bottom: 18px; border-bottom: 1px dashed #eee; padding-bottom: 10px;">
                  <el-form-item label="公司">
                    <el-input v-model="work.company" placeholder="请输入公司名称"></el-input>
                  </el-form-item>
                  <el-form-item label="职位">
                    <el-input v-model="work.job" placeholder="请输入职位名称"></el-input>
                  </el-form-item>
                  <el-form-item label="行业">
                    <el-input v-model="work.industry" placeholder="请输入行业"></el-input>
                  </el-form-item>
                  <el-form-item label="月薪">
                    <el-input v-model="work.salary" placeholder="请输入月薪"></el-input>
                  </el-form-item>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="开始时间">
                        <el-input v-model="work.start" placeholder="请输入开始时间"></el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="结束时间">
                        <el-input v-model="work.end" placeholder="请输入结束时间"></el-input>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="描述">
                    <quill-editor
                      v-model:content="work.desc"
                      contentType="html"
                      theme="snow"
                      style="min-height:80px"
                      :toolbar="quillToolbar"
                    />
                    <div class="ai-optimize-btn">
                      <el-button 
                        size="small" 
                        type="primary" 
                        :icon="Edit" 
                        @click="showAiOptimize('work', work.desc, idx)"
                        :loading="optimizing.work === idx"
                      >
                        AI优化
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-button size="small" type="danger" @click="removeWork(idx)" v-if="workList.length > 1">删除</el-button>
                </div>
              </div>
            </div>
            
            <!-- 项目经历 -->
            <div class="section-container" v-if="showProjects">
              <div class="section-header">
                <h3>项目经历</h3>
                <el-button size="small" type="danger" @click="showProjects = false">删除模块</el-button>
                <el-button size="small" @click="addProject">添加一条</el-button>
              </div>
              <div class="section-content">
                <div v-for="(proj, idx) in projectList" :key="idx" style="margin-bottom: 18px; border-bottom: 1px dashed #eee; padding-bottom: 10px;">
                  <el-form-item label="项目名称">
                    <el-input v-model="proj.name" placeholder="请输入项目名称"></el-input>
                  </el-form-item>
                  <el-form-item label="职位">
                    <el-input v-model="proj.role" placeholder="请输入职位"></el-input>
                  </el-form-item>
                  <el-row :gutter="20">
                    <el-col :span="12">
                      <el-form-item label="开始时间">
                        <el-input v-model="proj.start" placeholder="请输入开始时间"></el-input>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="结束时间">
                        <el-input v-model="proj.end" placeholder="请输入结束时间"></el-input>
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item label="描述">
                    <quill-editor
                      v-model:content="proj.desc"
                      contentType="html"
                      theme="snow"
                      style="min-height:80px"
                      :toolbar="quillToolbar"
                    />
                    <div class="ai-optimize-btn">
                      <el-button 
                        size="small" 
                        type="primary" 
                        :icon="Edit" 
                        @click="showAiOptimize('project', proj.desc, idx)"
                        :loading="optimizing.project === idx"
                      >
                        AI优化
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-button size="small" type="danger" @click="removeProject(idx)" v-if="projectList.length > 1">删除</el-button>
                </div>
              </div>
            </div>
            
            <!-- 相关技能 -->
            <div class="section-container" v-if="showSkills">
              <div class="section-header">
                <h3>相关技能</h3>
                <el-button size="small" type="danger" @click="showSkills = false">删除模块</el-button>
                <el-button size="small" @click="addSkill">添加一条</el-button>
              </div>
              <div class="section-content">
                <div v-for="(skill, idx) in skillsList" :key="idx" style="margin-bottom: 18px;">
                  <quill-editor
                    v-model:content="skill.content"
                    contentType="html"
                    theme="snow"
                    style="min-height:60px"
                    :toolbar="quillToolbar"
                  />
                  <div class="ai-optimize-btn">
                    <el-button 
                      size="small" 
                      type="primary" 
                      :icon="Edit" 
                      @click="showAiOptimize('skill', skill.content, idx)"
                      :loading="optimizing.skill === idx"
                    >
                      AI优化
                    </el-button>
                  </div>
                  <el-button size="small" type="danger" @click="removeSkill(idx)" v-if="skillsList.length > 1">删除</el-button>
                </div>
              </div>
            </div>
            
            <!-- 自定义模块 -->
            <div class="section-container">
              <div class="section-header">
                <h3>自定义模块</h3>
                <el-button size="small" @click="addCustomSection">添加自定义模块</el-button>
              </div>
              <div class="section-content">
                <div v-for="(section, idx) in customSections" :key="idx" style="margin-bottom: 18px;">
                  <el-form-item label="模块标题">
                    <el-input v-model="section.title" placeholder="请输入模块标题"></el-input>
                  </el-form-item>
                  <el-form-item label="模块内容">
                    <quill-editor
                      v-model:content="section.content"
                      contentType="html"
                      theme="snow"
                      style="min-height:80px"
                      :toolbar="quillToolbar"
                    />
                    <div class="ai-optimize-btn">
                      <el-button 
                        size="small" 
                        type="primary" 
                        :icon="Edit" 
                        @click="showAiOptimize('custom', section.content, idx)"
                        :loading="optimizing.custom === idx"
                      >
                        AI优化
                      </el-button>
                    </div>
                  </el-form-item>
                  <el-button size="small" type="danger" @click="removeCustomSection(idx)">删除</el-button>
                </div>
              </div>
            </div>
          </el-form>
        </div>
      </el-col>
      <el-col :span="12">
        <!-- 这里留空，预览区用fixed，不占用实际空间 -->
      </el-col>
    </el-row>
    <div class="preview-section">
      <div class="preview-header">
        <h3>实时预览</h3>
        <div class="export-btns">
          <el-button size="small" @click="showTutorial">
            <el-icon><QuestionFilled /></el-icon> 使用教程
          </el-button>
          <el-button size="small" type="primary" @click="exportPDF">导出PDF</el-button>
        </div>
      </div>
      <div class="resume-preview-container">
        <div id="resume-preview">
          <div class="resume-main">
            <component :is="currentTemplate" :resume="resumeData" />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 优化结果对话框 -->
    <el-dialog
      v-model="optimizationDialog.visible"
      :title="`AI优化建议 - ${getSectionName(optimizationDialog.section)}`"
      width="70%"
    >
      <div v-if="optimizationDialog.visible" class="optimization-comparison">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="comparison-panel">
              <h4>原始内容</h4>
              <div class="content-box original">
                <pre>{{ optimizationDialog.originalContent }}</pre>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="comparison-panel">
              <h4>AI优化内容</h4>
              <div class="content-box optimized">
                <pre>{{ optimizationDialog.optimizedContent }}</pre>
              </div>
              <div class="optimization-input" v-if="optimizationDialog.showCustom">
                <el-input 
                  v-model="optimizationDialog.customPrompt" 
                  type="textarea" 
                  rows="3"
                  placeholder="请输入优化需求，例如：更专业的语言、突出技术能力、强调团队协作等"
                />
                <el-button 
                  type="primary" 
                  @click="requestCustomOptimization" 
                  :loading="optimizationDialog.loading"
                  style="margin-top: 10px;"
                >继续优化</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="optimizationDialog.visible = false">取消</el-button>
          <el-button @click="toggleCustomOptimization">
            {{ optimizationDialog.showCustom ? '隐藏自定义' : '自定义优化' }}
          </el-button>
          <el-button type="primary" @click="applyOptimization">应用优化</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 恢复模块入口 -->
    <div class="section-container">
      <div class="section-header"><h3>恢复模块</h3></div>
      <div class="section-content">
        <el-button v-if="!showEducation" @click="showEducation = true">恢复教育经历</el-button>
        <el-button v-if="!showWork" @click="showWork = true">恢复工作经历</el-button>
        <el-button v-if="!showProjects" @click="showProjects = true">恢复项目经历</el-button>
        <el-button v-if="!showSkills" @click="showSkills = true">恢复相关技能</el-button>
      </div>
    </div>
    
    <!-- 裁剪头像对话框 -->
    <el-dialog v-model="cropperDialogVisible" title="裁剪头像" width="400px" append-to-body>
      <Cropper
        ref="cropperRef"
        :src="cropperImg"
        :stencil-props="{ aspectRatio: 3 / 4 }"
        style="width:320px;height:320px;"
      />
      <template #footer>
        <el-button @click="cropperDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCropConfirm">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 隐藏导出用的DOM -->
    <div id="resume-export">
      <div class="resume-main" style="width: 900px; margin: 0 auto; background: #fff;">
        <component :is="currentTemplate" :resume="resumeData" />
      </div>
    </div>

    <!-- 添加使用教程对话框 -->
    <el-dialog
      v-model="tutorialVisible"
      title="简历制作使用教程"
      width="70%"
      class="tutorial-dialog"
    >
      <div class="tutorial-content">
        <div class="tutorial-section">
          <h3>基本操作</h3>
          <ul>
            <li><strong>选择模板：</strong> 在左侧"选择模板"区域点击喜欢的模板风格。</li>
            <li><strong>填写信息：</strong> 依次填写个人基本信息、求职意向、自我评价等内容。</li>
            <li><strong>实时预览：</strong> 右侧会实时显示最终的简历效果，可滑动查看完整内容。</li>
            <li><strong>导出PDF：</strong> 编辑完成后，点击"导出PDF"按钮保存您的简历。</li>
          </ul>
        </div>
        
        <div class="tutorial-section">
          <h3>特色功能</h3>
          <ul>
            <li><strong>AI优化：</strong> 每个内容区域都配备"AI优化"按钮，可以智能优化您的描述。</li>
            <li><strong>自定义优化：</strong> AI优化后，您还可以根据自己的需求向AI提出更具针对性的优化要求。</li>
            <li><strong>模块管理：</strong> 可以添加、删除简历的不同模块，根据需要灵活调整。</li>
            <li><strong>头像上传：</strong> 支持上传并裁剪您的头像照片，增强简历的个人识别度。</li>
          </ul>
        </div>
        
        <div class="tutorial-section">
          <h3>使用技巧</h3>
          <ul>
            <li><strong>针对性优化：</strong> 在AI优化中指定行业和目标职位，获得更加精准的优化建议。</li>
            <li><strong>定期保存：</strong> 完成重要内容后，及时导出PDF保存，避免数据丢失。</li>
            <li><strong>控制内容长度：</strong> 简历内容应简洁明了，过长的内容可能影响整体排版效果。</li>
            <li><strong>格式检查：</strong> 导出前在预览区查看完整效果，确保没有内容被截断。</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="tutorialVisible = false">关闭</el-button>
          <el-button type="primary" @click="tutorialVisible = false">开始使用</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue';
import { Loading, Download, Plus, Edit, QuestionFilled } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import TemplateBlueSidebar from '@/components/resume-templates/TemplateBlueSidebar.vue'
import TemplateBlackGold from '@/components/resume-templates/TemplateBlackGold.vue'
import TemplateLightCard from '@/components/resume-templates/TemplateLightCard.vue'
import TemplateSimplePurple from '@/components/resume-templates/TemplateSimplePurple.vue'
import TemplateSimpleOrange from '@/components/resume-templates/TemplateSimpleOrange.vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

import { Cropper } from 'vue-advanced-cropper'
import 'vue-advanced-cropper/dist/style.css'

import html2pdf from 'html2pdf.js'
import { BASE_URL } from '@/config/api'

// 模板数据
const templates = [
  { 
    id: 1, 
    name: '蓝色侧边栏', 
    previewUrl: '蓝色侧边栏.png',
    component: TemplateBlueSidebar
  },
  { 
    id: 2, 
    name: '黑金风格', 
    previewUrl: '黑金.png',
    component: TemplateBlackGold
  },
  {
    id: 3,
    name: '浅蓝卡片',
    previewUrl: '浅蓝.png',
    component: TemplateLightCard
  },
  {
    id: 4,
    name: '紫色简约',
    previewUrl: '紫色简约.png',
    component: TemplateSimplePurple
  },
  {
    id: 5,
    name: '橙色简约',
    previewUrl: '橙色简约.png',
    component: TemplateSimpleOrange
  }
];
const selectedTemplate = ref(1);

// 简历表单数据
const resumeForm = reactive({
  name: '',
  avatar: '',
  phone: '',
  email: '',
  gender: '',
  age: '',
  jobIntension: '',
  city: '',
  salary: '',
  jobType: '',
  profile: '',
  skills: ''
});

// 多条教育、工作、项目经历
const educationList = ref([
  { school: '', major: '', degree: '', start: '', end: '', desc: '' }
]);
const workList = ref([
  { company: '', job: '', industry: '', salary: '', start: '', end: '', desc: '' }
]);
const projectList = ref([
  { name: '', role: '', start: '', end: '', desc: '' }
]);

// 多条相关技能
const skillsList = ref([{ content: '' }]);

// 优化状态
const optimizing = reactive({
  profile: false,
  education: null,
  work: null,
  project: null,
  skill: null,
  custom: null
});

// 优化对话框
const optimizationDialog = reactive({
  visible: false,
  section: '',
  originalContent: '',
  optimizedContent: '',
  index: null,
  showCustom: false,
  customPrompt: '',
  loading: false
});

// 预览相关
const previewFrame = ref(null);
const previewHtml = ref('');

// 模块显示控制
const showEducation = ref(true);
const showWork = ref(true);
const showProjects = ref(true);
const showSkills = ref(true);

// 裁剪相关
const cropperDialogVisible = ref(false);
const cropperImg = ref('');
const cropperRef = ref(null);

// 自定义模块
const customSections = ref([]);

// 数据适配：将字符串转为模板所需数组对象
function parseSection(str, fields) {
  if (!str) return [];
  return str.split('\n').map(line => {
    const arr = line.split('|').map(s => s.trim());
    const obj = {};
    fields.forEach((f, i) => obj[f] = arr[i] || '');
    return obj;
  });
}

const resumeData = computed(() => ({
  ...resumeForm,
  education: educationList.value,
  work: workList.value,
  projects: projectList.value,
  skills: skillsList.value.map(s => s.content),
  showEducation: showEducation.value,
  showWork: showWork.value,
  showProjects: showProjects.value,
  showSkills: showSkills.value,
  customSections: customSections.value
}));

const currentTemplate = computed(() => {
  return templates.find(t => t.id === selectedTemplate.value).component;
});

// 选择模板
function selectTemplate(id) {
  selectedTemplate.value = id;
}

// 显示AI优化对话框
const showAiOptimize = async (section, content, index = null) => {
  // 设置加载状态
  if (index !== null) {
    optimizing[section] = index;
  } else {
    optimizing[section] = true;
  }
  
  try {
    // 从HTML内容中提取纯文本
    const plainText = content.replace(/<[^>]*>/g, '');
    
    // 获取本地存储的token
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    
    // 调用后端AI优化API
    const response = await fetch(`${BASE_URL}/api/ai/optimize`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': token, // 添加token到请求头
        "userId": userId
      },
      body: JSON.stringify({
        content: plainText,
        section: section
      })
    });
    
    if (!response.ok) {
      throw new Error('优化请求失败');
    }
    
    const result = await response.json();
    console.log('AI优化返回结果:', result);
    
    // 显示优化对话框
    optimizationDialog.visible = true;
    optimizationDialog.section = section;
    optimizationDialog.originalContent = plainText;
    
    // 正确处理返回的数据结构
    // 检查result.data是否存在，这是Spring Boot返回的标准格式
    if (result.data && result.data.optimizedContent) {
      optimizationDialog.optimizedContent = result.data.optimizedContent;
    } else if (result.optimizedContent) {
      // 直接从结果中获取
      optimizationDialog.optimizedContent = result.optimizedContent;
    } else {
      // 如果都不存在，使用整个结果作为内容（可能是纯文本）
      optimizationDialog.optimizedContent = typeof result === 'string' ? result : JSON.stringify(result);
    }
    
    optimizationDialog.index = index;
    optimizationDialog.showCustom = false;
    optimizationDialog.customPrompt = '';
  } catch (error) {
    console.error('AI优化失败:', error);
    ElMessage.error('AI优化失败: ' + error.message);
  } finally {
    // 重置加载状态
    if (index !== null) {
      optimizing[section] = null;
    } else {
    optimizing[section] = false;
  }
}
};

// 获取区域名称
const getSectionName = (section) => {
  const sectionMap = {
    'profile': '自我评价',
    'education': '教育经历',
    'work': '工作经历',
    'project': '项目经历',
    'skill': '相关技能',
    'custom': '自定义模块'
  };
  return sectionMap[section] || '内容';
};

// 应用优化内容
const applyOptimization = () => {
  const { section, optimizedContent, index } = optimizationDialog;
  
  // 更严格地检查optimizedContent是否存在且是字符串
  if (!optimizedContent || typeof optimizedContent !== 'string') {
    console.error('优化内容无效:', optimizedContent);
    ElMessage.error('优化内容无效，无法应用');
    return;
  }
  
  try {
    // 将纯文本转换为HTML，添加try-catch以防止异常
    const htmlContent = `<p>${optimizedContent.replace(/\n/g, '</p><p>')}</p>`;
    
    // 根据不同的区域应用优化内容
    if (section === 'profile') {
      resumeForm.profile = htmlContent;
    } else if (section === 'education' && index !== null) {
      educationList.value[index].desc = htmlContent;
    } else if (section === 'work' && index !== null) {
      workList.value[index].desc = htmlContent;
    } else if (section === 'project' && index !== null) {
      projectList.value[index].desc = htmlContent;
    } else if (section === 'skill' && index !== null) {
      skillsList.value[index].content = htmlContent;
    } else if (section === 'custom' && index !== null) {
      customSections.value[index].content = htmlContent;
    }
    
  optimizationDialog.visible = false;
    ElMessage.success('成功应用AI优化内容');
  } catch (error) {
    console.error('应用优化内容时出错:', error);
    ElMessage.error('应用优化内容失败: ' + error.message);
  }
};

// 切换自定义优化显示状态
const toggleCustomOptimization = () => {
  optimizationDialog.showCustom = !optimizationDialog.showCustom;
};

// 请求自定义优化
const requestCustomOptimization = async () => {
  if (!optimizationDialog.customPrompt) {
    ElMessage.warning('请输入优化需求');
    return;
  }
  
  optimizationDialog.loading = true;
  
  try {
    // 获取本地存储的token
    const token = localStorage.getItem('token');
    const userId = localStorage.getItem('userId');
    
    // 调用后端自定义优化API
    const response = await fetch(`${BASE_URL}/api/ai/customize-optimize`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'token': token ,// 添加token到请求头
        "userId": userId
      },
      body: JSON.stringify({
        content: optimizationDialog.originalContent,
        customPrompt: optimizationDialog.customPrompt,
        section: optimizationDialog.section
      })
    });
    
    if (!response.ok) {
      throw new Error('自定义优化请求失败');
    }
    
    const result = await response.json();
    console.log('自定义优化返回结果:', result);
    
    // 正确处理返回的数据结构
    if (result.data && result.data.optimizedContent) {
      optimizationDialog.optimizedContent = result.data.optimizedContent;
    } else if (result.optimizedContent) {
      optimizationDialog.optimizedContent = result.optimizedContent;
    } else if (result.data) {
      // 如果data存在但没有optimizedContent字段，可能是直接返回的字符串
      optimizationDialog.optimizedContent = typeof result.data === 'string' ? result.data : JSON.stringify(result.data);
    } else {
      // 如果都不存在，使用整个结果作为内容
      optimizationDialog.optimizedContent = typeof result === 'string' ? result : JSON.stringify(result);
    }
    
    ElMessage.success('自定义优化成功');
  } catch (error) {
    console.error('自定义优化失败:', error);
    ElMessage.error('自定义优化失败: ' + error.message);
  } finally {
    optimizationDialog.loading = false;
}
};

// 组件挂载时初始化
onMounted(() => {
  // 不需要调用updatePreview，因为现在使用的是响应式的resumeData
});

function addEducation() {
  educationList.value.push({ school: '', major: '', degree: '', start: '', end: '', desc: '' });
}
function removeEducation(idx) {
  if (educationList.value.length > 1) educationList.value.splice(idx, 1);
}
function addWork() {
  workList.value.push({ company: '', job: '', industry: '', salary: '', start: '', end: '', desc: '' });
}
function removeWork(idx) {
  if (workList.value.length > 1) workList.value.splice(idx, 1);
}
function addProject() {
  projectList.value.push({ name: '', role: '', start: '', end: '', desc: '' });
}
function removeProject(idx) {
  if (projectList.value.length > 1) projectList.value.splice(idx, 1);
}
function addSkill() {
  skillsList.value.push({ content: '' });
}
function removeSkill(idx) {
  if (skillsList.value.length > 1) skillsList.value.splice(idx, 1);
}

// 在 <script setup> 里添加如下内容：
const quillToolbar = [
  [{ 'header': [1, 2, 3, false] }],
  ['bold', 'italic', 'underline', 'strike'],
  [{ 'color': [] }, { 'background': [] }],
  [{ 'list': 'ordered'}, { 'list': 'bullet' }],
  ['link'],
  ['clean']
];

// 处理头像上传
function handleAvatarChange(file) {
  const reader = new FileReader();
  reader.onload = (e) => {
    cropperImg.value = e.target.result;
    cropperDialogVisible.value = true;
  };
  reader.readAsDataURL(file.raw);
}

function handleCropConfirm() {
  const cropper = cropperRef.value;
  if (cropper && cropper.getResult) {
    const result = cropper.getResult();
    if (result && result.canvas) {
      resumeForm.avatar = result.canvas.toDataURL('image/png');
      cropperDialogVisible.value = false;
    } else {
      ElMessage.error('请调整裁剪区域后再确认');
    }
  }
}

function exportPDF() {
  const exportDom = document.getElementById('resume-export')
  exportDom.classList.add('exporting')
  window.scrollTo(0, 0)
  html2pdf()
    .set({
      margin: 0,
      filename: '简历.pdf',
      html2canvas: { scale: 2, useCORS: true },
      jsPDF: { unit: 'px', format: [900, 1273], orientation: 'portrait' },
      pagebreak: { mode: ['avoid-all', 'css', 'legacy'] }
    })
    .from(exportDom)
    .save()
    .then(() => {
      exportDom.classList.remove('exporting')
    })
    .catch(() => {
      exportDom.classList.remove('exporting')
    })
}

function addCustomSection() {
  customSections.value.push({ title: '', content: '' });
}
function removeCustomSection(idx) {
  customSections.value.splice(idx, 1);
}

// 添加使用教程对话框
const tutorialVisible = ref(false);

function showTutorial() {
  tutorialVisible.value = true;
}
</script>

<style scoped>
.resume-builder {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--ai-bg-dark, #050b17);
  box-sizing: border-box;
  padding: 0;
  overflow: visible;
  color: #e6faff;
}

.el-row {
  width: 100%;
  margin: 0;
}

.el-col {
  padding: 0;
}

.builder-section {
  padding: 40px 40px 40px 60px;
  background: rgba(24, 28, 36, 0.88);
  min-height: 100vh;
  border-radius: 0;
  box-shadow: none;
  border-right: 2px solid #00ffe7;
}

.builder-section h2 {
  margin-top: 0;
  margin-bottom: 30px;
  color: #00ffe7;
  font-size: 28px;
  text-shadow: 0 0 16px rgba(0, 255, 231, 0.5);
  font-weight: bold;
  letter-spacing: 1px;
}

.template-selection {
  margin-bottom: 24px;
  max-width: 280px;
  border-radius: 12px;
  padding: 16px;
  background: rgba(24, 28, 36, 0.95);
  border: 1px solid rgba(0, 255, 231, 0.3);
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.1);
}

.template-selection h3 {
  margin-bottom: 16px;
  font-size: 18px;
  color: #00ffe7;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.4);
  letter-spacing: 0.5px;
}

.template-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  justify-content: flex-start;
}

.template-item {
  border: 2px solid rgba(0, 255, 231, 0.2);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  background: rgba(35, 43, 58, 0.8);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px;
  width: 110px;
}

.template-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 255, 231, 0.3);
  border-color: #00ffe7;
}

.template-item.active {
  border-color: #00ffe7;
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.4);
  background: rgba(0, 255, 231, 0.1);
}

.template-item img {
  width: 90px;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
  background: #fff;
  border: 1px solid #4c5a7a;
  margin-bottom: 8px;
  transition: all 0.3s;
}

.template-item:hover img {
  transform: scale(1.05);
}

.template-name {
  display: block;
  text-align: center;
  padding: 4px 0;
  font-size: 14px;
  color: #e6faff;
  font-weight: 500;
}

.section-container {
  background: rgba(35, 43, 58, 0.7);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  border: 1px solid rgba(0, 255, 231, 0.2);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: all 0.3s;
}

.section-container:hover {
  border-color: rgba(0, 255, 231, 0.4);
  box-shadow: 0 8px 24px rgba(0, 255, 231, 0.15);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2);
}

.section-header h3 {
  margin: 0;
  color: #00ffe7;
  font-size: 18px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
  letter-spacing: 0.5px;
}

.section-content {
  padding: 10px 0;
}

.input-hints {
  font-size: 12px;
  color: #b9d3db;
  margin-top: 5px;
}

.input-hints p {
  margin: 2px 0;
}

.preview-section {
  position: fixed;
  top: 0;
  right: 0;
  width: 50%;
  height: 100vh;
  z-index: 100;
  background: var(--ai-bg-dark, #050b17);
  box-shadow: -5px 0 20px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  padding: 20px;
  box-sizing: border-box;
  border-left: 2px solid #00ffe7;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  margin-bottom: 20px;
  padding: 10px 20px;
  background: rgba(35, 43, 58, 0.8);
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.preview-header h3 {
  margin: 0;
  font-size: 22px;
  color: #00ffe7;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  padding: 15px 0;
}

.export-btns {
  display: flex;
  gap: 12px;
}

.export-btns .el-button {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-weight: bold;
  padding: 8px 20px;
  box-shadow: 0 4px 10px rgba(0, 255, 231, 0.3);
  transition: all 0.3s;
}

.export-btns .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(0, 255, 231, 0.5);
}

.resume-preview-container {
  flex: 1;
  width: 100%;
  overflow-y: auto !important;
  padding: 10px;
  background: rgba(24, 28, 36, 0.5);
  border-radius: 8px;
  display: block;
  height: calc(100vh - 100px) !important;
  max-height: none;
}

#resume-preview {
  height: auto;
  box-shadow: none;
  overflow: visible;
  width: 100%;
}

.resume-main {
  background: #fff;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.2);
  position: relative;
  color: #000 !important;
  font-family: Arial, sans-serif;
  height: auto;
  min-height: 1000px;
  overflow: visible;
}

/* 确保预览内容的文字为黑色 */
.resume-main * {
  color: #000 !important;
}

/* 自定义滚动条样式 */
.resume-preview-container::-webkit-scrollbar {
  width: 10px;
  height: 10px;
}

.resume-preview-container::-webkit-scrollbar-track {
  background: rgba(24, 28, 36, 0.5);
  border-radius: 5px;
}

.resume-preview-container::-webkit-scrollbar-thumb {
  background: rgba(0, 255, 231, 0.4);
  border-radius: 5px;
}

.resume-preview-container::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 255, 231, 0.6);
}

.optimization-comparison {
  padding: 15px;
}

.comparison-panel {
  margin-bottom: 20px;
}

.comparison-panel h4 {
  margin-bottom: 15px;
  color: #00ffe7;
  font-size: 16px;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4);
}

.content-box {
  padding: 15px;
  border-radius: 8px;
  min-height: 200px;
  max-height: 400px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-word;
  background: rgba(35, 43, 58, 0.8);
  border: 1px solid rgba(0, 255, 231, 0.3);
  color: #e6faff;
  font-size: 14px;
  line-height: 1.6;
}

.content-box.original {
  background: rgba(35, 43, 58, 0.7);
  border: 1px solid rgba(0, 255, 231, 0.2);
}

.content-box.optimized {
  background: rgba(0, 255, 231, 0.05);
  border: 1px solid rgba(0, 255, 231, 0.4);
}

.content-box pre {
  white-space: pre-wrap;
  font-family: inherit;
  margin: 0;
}

/* 表单元素样式重设 */
.section-container :deep(.el-form-item__label) {
  color: #e6faff;
  font-size: 14px;
  font-weight: 500;
}

.section-container :deep(.el-input__wrapper),
.section-container :deep(.el-input__inner) {
  background: rgba(24, 28, 36, 0.9) !important;
  border-radius: 8px !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.1) !important;
  color: #e6faff !important;
  font-size: 14px !important;
  transition: all 0.3s;
}

.section-container :deep(.el-input__wrapper:focus-within),
.section-container :deep(.el-input__inner:focus) {
  border-color: #00ffe7 !important;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.3) !important;
}

/* 富文本编辑器样式 */
.section-container :deep(.el-form-item__content) {
  background: transparent !important;
  border-radius: 8px !important;
  border: none !important;
  box-shadow: none !important;
  color: #e6faff !important;
  padding: 0 !important;
}

/* 修改 quill-editor 外观 */
.section-container :deep(.quill-editor),
.section-container :deep(.ql-container) {
  width: 100% !important;
  box-sizing: border-box !important;
  background: rgba(24, 28, 36, 0.9) !important;
  border-radius: 0 0 8px 8px !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  border-top: none !important;
  color: #e6faff !important;
}

.section-container :deep(.ql-toolbar) {
  background: rgba(35, 43, 58, 0.9) !important;
  border-radius: 8px 8px 0 0 !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2) !important;
}

.section-container :deep(.ql-container) {
  border-radius: 0 0 8px 8px !important;
  min-height: 100px;
}

.section-container :deep(.ql-toolbar .ql-stroke) {
  stroke: #e6faff !important;
}

.section-container :deep(.ql-toolbar .ql-fill) {
  fill: #e6faff !important;
}

.section-container :deep(.ql-toolbar .ql-picker) {
  color: #e6faff !important;
}

.section-container :deep(.ql-editor.ql-blank::before) {
  color: rgba(230, 250, 255, 0.6) !important;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.avatar-uploader {
  border: 2px dashed rgba(0, 255, 231, 0.4);
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(0, 255, 231, 0.05);
  transition: all 0.3s;
}

.avatar-uploader:hover {
  border-color: #00ffe7;
  background: rgba(0, 255, 231, 0.1);
  box-shadow: 0 0 20px rgba(0, 255, 231, 0.3);
}

.avatar-uploader-icon {
  font-size: 36px;
  color: rgba(0, 255, 231, 0.7);
  width: 120px;
  height: 120px;
  text-align: center;
  line-height: 120px;
}

.avatar {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 50%;
  border: 2px solid #00ffe7;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
}

.avatar-tip {
  font-size: 14px;
  color: #b9d3db;
  margin-top: 10px;
}

#resume-export {
  display: none;
  position: static !important;
  width: 900px !important;
  height: auto !important;
  overflow: visible !important;
  box-shadow: none !important;
  border-radius: 0 !important;
  background: #fff !important;
  z-index: 1 !important;
  margin: 0 auto !important;
  padding: 0 !important;
}
#resume-export.exporting {
  display: block !important;
}

.ai-optimize-btn {
  margin-top: 10px;
  margin-left: 10px;
  display: flex;
  justify-content: flex-end;
}

.ai-optimize-btn .el-button {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.1) 0%, rgba(95, 114, 189, 0.1) 100%);
  border: 1px solid #00ffe7;
  color: #00ffe7;
  border-radius: 8px;
  padding: 8px 16px;
  transition: all 0.3s;
  font-weight: 500;
  box-shadow: 0 0 10px rgba(0, 255, 231, 0.2);
}

.ai-optimize-btn .el-button:hover {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  color: #fff;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.4);
  transform: translateY(-2px);
}

.optimization-input {
  margin-top: 15px;
  padding: 12px;
  background: rgba(0, 255, 231, 0.05);
  border-radius: 8px;
  border: 1px dashed rgba(0, 255, 231, 0.4);
}

.optimization-input :deep(.el-textarea__inner) {
  background: rgba(24, 28, 36, 0.9) !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  color: #e6faff !important;
  border-radius: 8px !important;
}

/* 按钮样式统一 */
.section-container .el-button {
  background: rgba(35, 43, 58, 0.8);
  border: 1px solid rgba(0, 255, 231, 0.4);
  color: #00ffe7;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s;
}

.section-container .el-button:hover {
  background: rgba(0, 255, 231, 0.1);
  border-color: #00ffe7;
  color: #00ffe7;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.3);
  transform: translateY(-2px);
}

.section-container .el-button.el-button--danger {
  background: rgba(245, 108, 108, 0.1);
  border-color: #f56c6c;
  color: #f56c6c;
}

.section-container .el-button.el-button--danger:hover {
  background: rgba(245, 108, 108, 0.2);
  box-shadow: 0 0 15px rgba(245, 108, 108, 0.3);
}

/* 对话框样式 */
:deep(.el-dialog) {
  background: rgba(24, 28, 36, 0.95) !important;
  border-radius: 12px !important;
  border: 1px solid rgba(0, 255, 231, 0.3) !important;
  box-shadow: 0 0 30px rgba(0, 255, 231, 0.2) !important;
}

:deep(.el-dialog__header) {
  background: rgba(35, 43, 58, 0.8) !important;
  padding: 15px 20px !important;
  border-bottom: 1px solid rgba(0, 255, 231, 0.2) !important;
}

:deep(.el-dialog__title) {
  color: #00ffe7 !important;
  font-size: 18px !important;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.4) !important;
}

:deep(.el-dialog__body) {
  color: #e6faff !important;
  padding: 20px !important;
}

:deep(.el-dialog__footer) {
  border-top: 1px solid rgba(0, 255, 231, 0.2) !important;
  padding: 15px 20px !important;
}

/* 使用教程样式 */
.tutorial-dialog :deep(.el-dialog__header) {
  background: linear-gradient(90deg, rgba(0, 255, 231, 0.1), rgba(95, 114, 189, 0.1)) !important;
}

.tutorial-content {
  padding: 10px;
  color: #e6faff;
}

.tutorial-section {
  margin-bottom: 24px;
  padding: 16px;
  background: rgba(35, 43, 58, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(0, 255, 231, 0.2);
}

.tutorial-section h3 {
  color: #00ffe7;
  margin-top: 0;
  margin-bottom: 16px;
  font-size: 18px;
  font-weight: bold;
  text-shadow: 0 0 8px rgba(0, 255, 231, 0.3);
}

.tutorial-section ul {
  margin: 0;
  padding-left: 20px;
}

.tutorial-section li {
  margin-bottom: 10px;
  line-height: 1.6;
}

.tutorial-section strong {
  color: #00ffe7;
  font-weight: bold;
}
</style> 