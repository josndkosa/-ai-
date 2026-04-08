<template>
  <div class="resume-black-gold">
    <div class="bg-decor"></div>
    <div class="resume-header">
      <div class="avatar-container">
        <img :src="resume.avatar || defaultAvatar" class="avatar" />
      </div>
      <div class="header-info">
        <div class="name">{{ resume.name || '姓名' }}</div>
        <div class="header-fields">
          <div class="field-row">
            <span v-if="resume.phone" class="field"><span class="icon">📞</span> 电话：{{ resume.phone }}</span>
            <span v-if="resume.email" class="field"><span class="icon">✉️</span> 邮箱：{{ resume.email }}</span>
          </div>
          <div class="field-row">
            <span v-if="resume.gender" class="field"><span class="icon">👤</span> 性别：{{ resume.gender }}</span>
            <span v-if="resume.age" class="field"><span class="icon">🎂</span> 年龄：{{ resume.age }}</span>
          </div>
        </div>
      </div>
    </div>
    <div class="section job-intension">
      <div class="section-title">求职意向</div>
      <div class="job-intension-fields">
        <div class="job-row">
          <span v-if="resume.jobIntension" class="field"><span class="icon">💼</span> 意向岗位：{{ resume.jobIntension }}</span>
          <span v-if="resume.city" class="field"><span class="icon">📍</span> 意向城市：{{ resume.city }}</span>
        </div>
        <div class="job-row">
          <span v-if="resume.salary" class="field"><span class="icon">💰</span> 期望薪资：{{ resume.salary }}</span>
          <span v-if="resume.jobType" class="field"><span class="icon">📄</span> 求职类型：{{ resume.jobType }}</span>
        </div>
      </div>
    </div>
    <div class="sections">
      <!-- 教育经历 -->
      <div class="section" v-if="resume.showEducation">
        <div class="section-title">教育经历</div>
        <div class="section-content">
          <div v-for="(edu, idx) in resume.education || [{}]" :key="idx" class="item">
            <div class="row">
              <span class="bold">{{ edu.school || '学校名称' }}</span>
              <span class="right">{{ edu.start || '开始时间' }} - {{ edu.end || '结束时间' }}</span>
            </div>
            <div class="row">
              <span>{{ edu.major || '专业' }} | {{ edu.degree || '学历' }}</span>
            </div>
            <div class="desc" v-html="edu.desc || '教育经历描述'"></div>
          </div>
        </div>
      </div>
      <!-- 工作经历 -->
      <div class="section" v-if="resume.showWork">
        <div class="section-title">工作经历</div>
        <div class="section-content">
          <div v-for="(work, idx) in resume.work || [{}]" :key="idx" class="item">
            <div class="row">
              <span class="bold">{{ work.company || '公司名称' }}</span>
              <span class="right">{{ work.start || '开始时间' }} - {{ work.end || '结束时间' }}</span>
            </div>
            <div class="row">
              <span>{{ work.job || '职位名称' }} | {{ work.industry || '行业' }} | {{ work.salary || '月薪' }}</span>
            </div>
            <div class="desc" v-html="work.desc || '工作内容描述'"></div>
          </div>
        </div>
      </div>
      <!-- 项目经历 -->
      <div class="section" v-if="resume.showProjects">
        <div class="section-title">项目经历</div>
        <div class="section-content">
          <div v-for="(proj, idx) in resume.projects || [{}]" :key="idx" class="item">
            <div class="row">
              <span class="bold">{{ proj.name || '项目名称' }}</span>
              <span class="right">{{ proj.start || '开始时间' }} - {{ proj.end || '结束时间' }}</span>
            </div>
            <div class="row">
              <span>{{ proj.role || '职位' }}</span>
            </div>
            <div class="desc" v-html="proj.desc || '项目内容描述'"></div>
          </div>
        </div>
      </div>
      <!-- 自定义模块 -->
      <div v-if="resume.customSections && resume.customSections.length">
        <div v-for="(section, idx) in resume.customSections" :key="idx" class="section">
          <div class="section-title">{{ section.title }}</div>
          <div class="desc" v-html="section.content"></div>
        </div>
      </div>
    </div>
    <div class="vertical-title">PERSONAL RESUME</div>
  </div>
</template>

<script setup>
const props = defineProps({ resume: Object })
const defaultAvatar = 'https://cdn.jsdelivr.net/gh/saodiyang/static@master/avatar/avatar-boy-1.png'
</script>

<style scoped>
.resume-black-gold {
  width: 900px;
  min-height: 1200px;
  background: linear-gradient(135deg, #232323 60%, #2d2d2d 100%);
  color: #fff;
  border-radius: 10px;
  box-shadow: 0 0 18px #111;
  padding: 48px 48px 32px 48px;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  position: relative;
  overflow: hidden;
}
.bg-decor {
  position: absolute;
  top: 0; right: 0;
  width: 340px; height: 140px;
  background: repeating-linear-gradient(120deg, transparent 0 60px, #bfa76a 60px 64px, transparent 64px 120px);
  opacity: 0.22;
  z-index: 1;
  pointer-events: none;
}
.vertical-title {
  position: absolute;
  left: 0; bottom: 60px;
  writing-mode: vertical-rl;
  text-orientation: mixed;
  font-size: 1.1em;
  letter-spacing: 0.2em;
  color: #bfa76a;
  opacity: 0.85;
  font-weight: bold;
  z-index: 2;
  user-select: none;
}
.resume-header {
  display: flex;
  align-items: center;
  gap: 32px;
  margin-bottom: 36px;
}
.avatar-container {
  flex-shrink: 0;
}
.avatar {
  width: 120px;
  height: 160px;
  border-radius: 12px;
  object-fit: cover;
  border: 3px solid #bfa76a;
  box-shadow: 0 0 20px rgba(191, 167, 106, 0.18);
}
.header-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.name {
  font-size: 2.1em;
  font-weight: bold;
  color: #bfa76a;
  margin-bottom: 12px;
}
.header-fields {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.field-row {
  display: flex;
  gap: 32px;
  margin-bottom: 2px;
}
.field {
  color: #e0e0e0;
  font-size: 1.08em;
  display: flex;
  align-items: center;
  gap: 4px;
}
.field .icon {
  margin-right: 4px;
  font-size: 1.1em;
}
.section.job-intension {
  margin-bottom: 28px;
}
.job-intension-fields {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin-top: 8px;
}
.job-row {
  display: flex;
  gap: 32px;
  margin-bottom: 2px;
}
.sections {
  margin-top: 10px;
}
.section {
  margin-bottom: 32px;
}
.section-title {
  background: #bfa76a;
  color: #fff;
  font-size: 1.18em;
  font-weight: bold;
  padding: 8px 18px;
  border-radius: 4px 4px 0 0;
  letter-spacing: 2px;
}
.section-content {
  background: rgba(255,255,255,0.03);
  padding: 18px 18px 8px 18px;
  border-radius: 0 0 4px 4px;
  font-size: 1.05em;
}
.item {
  margin-bottom: 18px;
}
.row {
  display: flex;
  justify-content: space-between;
  font-size: 1em;
  margin-bottom: 2px;
}
.bold {
  font-weight: bold;
}
.right {
  color: #bfa76a;
  font-size: 0.98em;
}
.desc {
  color: #e0e0e0;
  font-size: 0.98em;
  margin-top: 2px;
  margin-bottom: 2px;
  line-height: 1.7;
}
</style> 