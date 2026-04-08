<template>
  <el-dialog
    v-model="dialogVisible"
    :title="job?.jobName"
    width="65%"
    class="job-detail-dialog"
    destroy-on-close
    :append-to-body="true"
    :modal="true"
    :close-on-click-modal="true"
    :lock-scroll="true"
    :center="false"
    :fullscreen="false"
    :show-close="true"
    top="5vh"
  >
    <div v-if="job" class="job-detail-content">
      <div class="job-header">
        <h2>{{ job.jobName }}</h2>
        <div class="job-meta">
          <span class="salary">{{ job.salary }}</span>
          <span class="location">{{ job.location }}</span>
        </div>
      </div>

      <div class="job-info">
        <div class="info-item">
          <span class="label">公司：</span>
          <span class="value">{{ job.company }}</span>
        </div>
        <div class="info-item">
          <span class="label">学历要求：</span>
          <span class="value">{{ job.degree }}</span>
        </div>
        <div class="info-item">
          <span class="label">工作经验：</span>
          <span class="value">{{ job.experience }}</span>
        </div>
        <div class="info-item">
          <span class="label">技能要求：</span>
          <span class="value">{{ job.skills }}</span>
        </div>
      </div>

      <div class="job-description">
        <h3>职位描述</h3>
        <div class="description-content">{{ job.jobDesc }}</div>
      </div>

      <div class="job-actions">
        <el-button type="primary" @click="handleApply" :icon="Check">立即申请</el-button>
        <el-button 
          :type="isFavorite ? 'warning' : 'default'"
          @click="handleFavorite"
        >
          <el-icon><Star /></el-icon>
          {{ isFavorite ? '取消收藏' : '收藏' }}
        </el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue';
import { Star, Check } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  job: {
    type: Object,
    default: () => ({})
  },
  isFavorite: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:modelValue', 'apply', 'favorite']);

const dialogVisible = ref(props.modelValue);

watch(() => props.modelValue, (val) => {
  dialogVisible.value = val;
});

watch(dialogVisible, (val) => {
  emit('update:modelValue', val);
});

const handleApply = () => {
  emit('apply', props.job);
  ElMessage({
    message: '申请已提交',
    type: 'success',
    customClass: 'ai-message'
  });
};

const handleFavorite = () => {
  emit('favorite', props.job);
};
</script>

<style scoped>
.job-detail-dialog {
  :deep(.el-dialog__body) {
    padding: 20px;
    background-color: #181c24;
    color: #e6faff;
    max-height: 70vh;
    overflow-y: auto;
  }
  :deep(.el-dialog__header) {
    background-color: #232b3a;
    padding: 16px 20px;
    border-bottom: 1px solid #4c5a7a;
    position: sticky;
    top: 0;
    z-index: 10;
  }
  :deep(.el-dialog__title) {
    color: #00ffe7;
    font-weight: 600;
    text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  }
  :deep(.el-dialog__headerbtn .el-dialog__close) {
    color: #e6faff;
  }
  :deep(.el-dialog) {
    background-color: #181c24;
    border: 2px solid #4c5a7a;
    box-shadow: 0 0 30px rgba(0, 255, 231, 0.3);
    border-radius: 12px;
    overflow: hidden;
    margin: 0 auto !important;
    position: relative;
    top: 0 !important;
  }
  :deep(.el-dialog__footer) {
    background-color: #232b3a;
    border-top: 1px solid #4c5a7a;
    padding: 16px 20px;
    position: sticky;
    bottom: 0;
    z-index: 10;
  }
  :deep(.el-overlay) {
    background-color: rgba(0, 0, 0, 0.8) !important;
    backdrop-filter: blur(5px);
  }
}

.job-detail-content {
  padding: 20px;
  background-color: #181c24;
  color: #e6faff;
}

.job-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #4c5a7a;
}

.job-header h2 {
  margin: 0 0 12px;
  font-size: 24px;
  color: #00ffe7;
  font-weight: 600;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
}

.job-meta {
  display: flex;
  gap: 16px;
  color: #e6faff;
}

.salary {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 500;
  text-shadow: 0 0 10px rgba(245, 108, 108, 0.5);
}

.location {
  background-color: #232b3a;
  padding: 4px 12px;
  border-radius: 16px;
  font-weight: 500;
  border: 1px solid #4c5a7a;
}

.job-info {
  background: #232b3a;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 24px;
  border: 1px solid #4c5a7a;
}

.info-item {
  display: flex;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px dashed rgba(76, 90, 122, 0.5);
}

.info-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.label {
  color: #00ffe7;
  width: 100px;
  flex-shrink: 0;
  font-weight: 500;
}

.value {
  color: #e6faff;
  flex: 1;
}

.job-description {
  margin-bottom: 24px;
  background-color: #232b3a;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #4c5a7a;
}

.job-description h3 {
  margin: 0 0 12px;
  font-size: 18px;
  color: #00ffe7;
  font-weight: 600;
  text-shadow: 0 0 10px rgba(0, 255, 231, 0.5);
  padding-bottom: 8px;
  border-bottom: 1px solid #4c5a7a;
}

.description-content {
  color: #e6faff;
  line-height: 1.8;
  white-space: pre-line;
  font-size: 15px;
  padding: 8px;
  background-color: rgba(24, 28, 36, 0.5);
  border-radius: 4px;
}

.job-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #4c5a7a;
}

.job-actions :deep(.el-button) {
  background: linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%);
  border: none;
  color: #181c24;
  font-weight: bold;
  box-shadow: 0 0 15px rgba(0, 255, 231, 0.5);
}

.job-actions :deep(.el-button:hover) {
  box-shadow: 0 0 25px rgba(0, 255, 231, 0.7);
  transform: translateY(-2px);
}

.job-actions :deep(.el-button.is-plain) {
  background: transparent;
  border: 1px solid #00ffe7;
  color: #00ffe7;
}

.job-actions :deep(.el-button.el-button--warning) {
  background: linear-gradient(90deg, #f56c6c 0%, #e6a23c 100%);
  box-shadow: 0 0 15px rgba(245, 108, 108, 0.5);
}
</style> 