<template>
  <div class="resume-light-card">
    <div class="sidebar">
      <div class="avatar-container">
        <img :src="resume.avatar || defaultAvatar" class="avatar" />
      </div>
      <div class="name">{{ resume.name || '姓名' }}</div>
      <div class="side-section">
        <div class="side-title"><span class="icon">📋</span> 基本信息</div>
        <div class="side-content">
          <div v-if="resume.phone"><span class="icon">📞</span> {{ resume.phone }}</div>
          <div v-if="resume.email"><span class="icon">✉️</span> {{ resume.email }}</div>
          <div v-if="resume.gender"><span class="icon">👤</span> {{ resume.gender }}</div>
        </div>
      </div>
      <div class="side-section">
        <div class="side-title"><span class="icon">🛠️</span> 相关技能</div>
        <div class="side-content" v-html="resume.skills || '相关技能描述'"></div>
      </div>
      <div class="side-section">
        <div class="side-title"><span class="icon">🏅</span> 荣誉证书</div>
        <div class="side-content" v-html="resume.cert || '荣誉证书描述'"></div>
      </div>
    </div>
    <div class="main">
      <div class="block">
        <div class="block-title blue"><span class="icon">💬</span> 自我评价</div>
        <div class="block-content" v-html="resume.profile || '自我评价内容'"></div>
      </div>
      <div class="block" v-if="resume.showEducation">
        <div class="block-title blue"><span class="icon">🎓</span> 教育经历</div>
        <div v-for="(edu, idx) in resume.education || [{}]" :key="idx" class="block-content">
          <div class="row">
            <span class="bold">{{ edu.start || '开始时间' }} - {{ edu.end || '结束时间' }}</span>
            <span class="right">学校名称</span>
          </div>
          <div class="row">
            <span>{{ edu.major || '专业' }} | {{ edu.degree || '学历' }}</span>
          </div>
          <div class="desc" v-html="edu.desc || '教育经历描述'"></div>
        </div>
      </div>
      <div class="block" v-if="resume.showWork">
        <div class="block-title blue"><span class="icon">💼</span> 工作经历</div>
        <div v-for="(work, idx) in resume.work || [{}]" :key="idx" class="block-content">
          <div class="row">
            <span class="bold">{{ work.start || '开始时间' }} - {{ work.end || '结束时间' }}</span>
            <span class="right">公司名称</span>
          </div>
          <div class="row">
            <span>{{ work.job || '职位名称' }} | {{ work.industry || '行业' }}</span>
            <span class="right">{{ work.salary || '月薪' }}</span>
          </div>
          <div class="desc" v-html="work.desc || '工作内容描述'"></div>
        </div>
      </div>
      <div class="block" v-if="resume.showProjects">
        <div class="block-title blue"><span class="icon">📁</span> 项目经历</div>
        <div v-for="(proj, idx) in resume.projects || [{}]" :key="idx" class="block-content">
          <div class="row">
            <span class="bold">{{ proj.start || '开始时间' }} - {{ proj.end || '结束时间' }}</span>
            <span class="right">项目名称</span>
          </div>
          <div class="row">
            <span>{{ proj.role || '职位' }}</span>
          </div>
          <div class="desc" v-html="proj.desc || '项目内容描述'"></div>
        </div>
      </div>
      <!-- 自定义模块 -->
      <div v-if="resume.customSections && resume.customSections.length">
        <div v-for="(section, idx) in resume.customSections" :key="idx" class="block">
          <div class="block-title blue"><span class="icon">📝</span>{{ section.title }}</div>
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
.resume-light-card {
  display: flex;
  width: 900px;
  min-height: 1200px;
  background: #f8fafc;
  border-radius: 12px;
  box-shadow: 0 0 18px #e0e0e0;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
}
.sidebar {
  width: 260px;
  background: #eaf4f9;
  padding: 36px 18px 24px 18px;
  display: flex;
  flex-direction: column;
  align-items: center;
  border-radius: 12px 0 0 12px;
}
.avatar-container {
  margin-bottom: 10px;
}
.avatar {
  width: 110px;
  height: 140px;
  border-radius: 12px;
  object-fit: cover;
  border: 3px solid #fff;
  background: #fff;
  box-shadow: 0 0 8px #b3d8ee;
}
.name {
  font-size: 1.4em;
  font-weight: bold;
  color: #333;
  margin-bottom: 18px;
  text-align: center;
}
.side-section {
  width: 100%;
  background: #d3eaf6;
  border-radius: 8px;
  margin-bottom: 18px;
  padding: 10px 14px 10px 14px;
}
.side-title {
  color: #3bb2d6;
  font-weight: bold;
  margin-bottom: 6px;
  font-size: 1.08em;
  display: flex;
  align-items: center;
}
.side-title .icon {
  margin-right: 6px;
}
.side-content {
  color: #444;
  font-size: 0.98em;
  word-break: break-all;
}
.main {
  flex: 1;
  padding: 36px 36px 36px 36px;
  background: #f8fafc;
}
.block {
  margin-bottom: 32px;
}
.block-title.blue {
  background: #3bb2d6;
  color: #fff;
  font-size: 1.08em;
  font-weight: bold;
  padding: 8px 18px;
  border-radius: 6px 6px 0 0;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
}
.block-title .icon {
  margin-right: 8px;
  font-size: 1.1em;
}
.block-content {
  background: #fff;
  padding: 14px 18px 8px 18px;
  border-radius: 0 0 6px 6px;
  font-size: 1.02em;
  margin-bottom: 10px;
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
  color: #3bb2d6;
  font-size: 0.98em;
}
.desc {
  color: #666;
  font-size: 0.98em;
  margin-top: 2px;
  margin-bottom: 2px;
  line-height: 1.7;
}
</style> 