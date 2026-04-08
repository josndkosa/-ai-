<template>
  <div class="resume-blue-sidebar">
    <!-- 左侧蓝色栏 -->
    <div class="sidebar">
      <div class="resume-header">
        <div class="avatar-container">
          <img :src="resume.avatar || defaultAvatar" class="avatar" />
        </div>
        <div class="name">{{ resume.name || '姓名' }}</div>
      </div>
      <div class="info-list">
        <div class="info-item" v-if="resume.phone">
          <span class="icon">📞</span> {{ resume.phone }}
        </div>
        <div class="info-item" v-if="resume.email">
          <span class="icon">✉️</span> {{ resume.email }}
        </div>
        <div class="info-item" v-if="resume.gender">
          <span class="icon">👤</span> 性别：{{ resume.gender }}
        </div>
        <div class="info-item" v-if="resume.age">
          <span class="icon">🎂</span> 年龄：{{ resume.age }}
        </div>
      </div>
      <div class="section-group">
        <div class="section-title"><span class="icon">💼</span> 求职意向</div>
        <div class="section-content" v-if="resume.jobIntension">意向岗位：{{ resume.jobIntension }}</div>
        <div class="section-content" v-if="resume.city">意向城市：{{ resume.city }}</div>
        <div class="section-content" v-if="resume.salary">期望薪资：{{ resume.salary }}</div>
        <div class="section-content" v-if="resume.jobType">求职类型：{{ resume.jobType }}</div>
      </div>
      <div class="section-group">
        <div class="section-title"><span class="icon">📝</span> 自我评价</div>
        <div class="section-content" v-html="resume.profile || '自我评价内容'"></div>
      </div>
    </div>
    <!-- 右侧内容区 -->
    <div class="main">
      <!-- 教育经历 -->
      <div class="block" v-if="resume.showEducation">
        <div class="block-title"><span class="icon">🎓</span> 教育经历</div>
        <div v-for="(edu, idx) in resume.education || [{}]" :key="idx" class="block-item">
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
      <!-- 工作经历 -->
      <div class="block" v-if="resume.showWork">
        <div class="block-title"><span class="icon">💼</span> 工作经历</div>
        <div v-for="(work, idx) in resume.work || [{}]" :key="idx" class="block-item">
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
      <!-- 项目经历 -->
      <div class="block" v-if="resume.showProjects">
        <div class="block-title"><span class="icon">📁</span> 项目经历</div>
        <div v-for="(proj, idx) in resume.projects || [{}]" :key="idx" class="block-item">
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
      <!-- 相关技能 -->
      <div class="block" v-if="resume.showSkills">
        <div class="block-title"><span class="icon">🔧</span> 相关技能</div>
        <div class="desc" v-html="resume.skills || '相关技能描述'"></div>
      </div>
      <!-- 自定义模块 -->
      <div v-if="resume.customSections && resume.customSections.length">
        <div v-for="(section, idx) in resume.customSections" :key="idx" class="block">
          <div class="block-title"><span class="icon">📝</span>{{ section.title }}</div>
          <div class="desc" v-html="section.content"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({ resume: Object })
const defaultAvatar = 'https://cdn.jsdelivr.net/gh/saodiyang/static@master/avatar/avatar-boy-1.png'
</script>

<style scoped>
.resume-blue-sidebar {
  display: flex;
  width: 900px;
  min-height: 1200px;
  background: #fff;
  box-shadow: 0 0 12px #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
}
.sidebar {
  width: 300px;
  background: #2566cf;
  color: #fff;
  padding: 36px 24px 24px 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  border-radius: 24px 0 0 24px;
  min-height: 100vh;
}
.resume-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18px;
  margin-bottom: 24px;
}
.avatar-container {
  flex-shrink: 0;
  margin-bottom: 10px;
}
.avatar {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #fff;
  box-shadow: 0 0 12px rgba(52, 152, 219, 0.18);
  background: none;
}
.name {
  font-size: 1.5em;
  font-weight: bold;
  color: #fff;
  margin-bottom: 8px;
  text-align: center;
}
.info-list {
  width: 100%;
  margin-bottom: 18px;
}
.info-item {
  display: flex;
  align-items: center;
  font-size: 1em;
  margin-bottom: 6px;
}
.info-item .icon {
  margin-right: 8px;
  font-size: 1.1em;
}
.section-group {
  width: 100%;
  margin-bottom: 24px;
}
.section-title {
  font-weight: bold;
  font-size: 1.08em;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}
.section-title .icon {
  margin-right: 8px;
  font-size: 1.2em;
}
.section-content {
  font-size: 0.98em;
  margin-bottom: 6px;
  word-break: break-all;
}
.main {
  flex: 1;
  padding: 36px 36px 36px 36px;
  background: #fff;
}
.block {
  margin-bottom: 36px;
}
.block-title {
  color: #2566cf;
  font-size: 1.18em;
  font-weight: bold;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}
.block-title .icon {
  margin-right: 8px;
  font-size: 1.2em;
}
.block-item {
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
  color: #2566cf;
  font-size: 0.98em;
}
.desc {
  color: #444;
  font-size: 0.98em;
  margin-top: 2px;
  margin-bottom: 2px;
  line-height: 1.7;
}
</style> 