<template>
  <div class="resume-simple-purple">
    <div class="header-bg">
      <div class="header-main">
        <div class="header-left">
          <div class="name">{{ resume.name || '姓名' }}</div>
          <div class="base-info">
            <span v-if="resume.phone" class="field"><span class="icon">📞</span> {{ resume.phone }}</span>
            <span v-if="resume.email" class="field"><span class="icon">✉️</span> {{ resume.email }}</span>
            <span v-if="resume.gender" class="field"><span class="icon">👤</span> {{ resume.gender }}</span>
          </div>
        </div>
        <div class="header-avatar">
          <img :src="resume.avatar || defaultAvatar" class="avatar" />
        </div>
      </div>
    </div>
    <div class="main">
      <div class="block">
        <div class="block-title purple"><span class="icon">💬</span> 自我评价</div>
        <div class="block-content" v-html="resume.profile || '自我评价内容'"></div>
      </div>
      <div class="block">
        <div class="block-title purple"><span class="icon">🛠️</span> 相关技能</div>
        <div class="block-content" v-html="resume.skills || '相关技能描述'"></div>
      </div>
      <div class="block" v-if="resume.showEducation">
        <div class="block-title purple"><span class="icon">🎓</span> 教育经历</div>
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
        <div class="block-title purple"><span class="icon">💼</span> 工作经历</div>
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
        <div class="block-title purple"><span class="icon">📁</span> 项目经历</div>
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
      <div class="block">
        <div class="block-title purple"><span class="icon">🏅</span> 荣誉证书</div>
        <div class="block-content" v-html="resume.cert || '荣誉证书描述'"></div>
      </div>
      <!-- 自定义模块 -->
      <div v-if="resume.customSections && resume.customSections.length">
        <div v-for="(section, idx) in resume.customSections" :key="idx" class="block">
          <div class="block-title purple"><span class="icon">📝</span>{{ section.title }}</div>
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
.resume-simple-purple {
  width: 900px;
  min-height: 1200px;
  background: #f7f7fa;
  border-radius: 12px;
  box-shadow: 0 0 18px #e0e0e0;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
}
.header-bg {
  background: #eceaf6;
  padding: 48px 48px 24px 48px;
  border-radius: 12px 12px 0 0;
}
.header-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.header-left {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 18px;
}
.name {
  font-size: 2.1em;
  font-weight: bold;
  color: #444366;
  margin-bottom: 12px;
}
.base-info {
  display: flex;
  gap: 32px;
  font-size: 1.08em;
  color: #444366;
}
.field {
  display: flex;
  align-items: center;
  gap: 4px;
}
.field .icon {
  margin-right: 4px;
  font-size: 1.1em;
}
.header-avatar {
  width: 110px;
  height: 140px;
  border-radius: 12px;
  overflow: hidden;
  border: 3px solid #fff;
  background: #fff;
  box-shadow: 0 0 8px #b3aee7;
}
.header-avatar img.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}
.main {
  padding: 36px 48px 0 48px;
  background: #f7f7fa;
}
.block {
  margin-bottom: 32px;
}
.block-title.purple {
  background: #6c63b5;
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
  color: #6c63b5;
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