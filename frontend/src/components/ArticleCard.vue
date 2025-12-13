<template>
  <el-card class="article-card" @click="$emit('click')">
    <div class="card-header">
      <div class="article-title">
        {{ article.title }}
      </div>
      <el-tag :type="getCategoryTagType(article.category)" size="small">
        {{ article.category }}
      </el-tag>
    </div>

    <div class="article-summary">
      {{ article.summary }}
    </div>

    <div class="card-footer">
      <div class="article-meta">
        <span class="meta-item">
          <el-icon><Calendar /></el-icon>
          {{ formatDate(article.publishTime) }}
        </span>
        <span class="meta-item">
          <el-icon><Link /></el-icon>
          {{ article.source }}
        </span>
        <el-tag v-if="article.depthLevel" :type="getDepthTagType(article.depthLevel)" size="small">
          {{ article.depthLevel }}
        </el-tag>
      </div>

      <div v-if="article.keywords" class="article-keywords">
        <el-tag
          v-for="(keyword, index) in parseKeywords(article.keywords)"
          :key="index"
          size="small"
          effect="plain"
        >
          {{ keyword }}
        </el-tag>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { Calendar, Link } from '@element-plus/icons-vue'

interface Article {
  id: number
  title: string
  summary: string
  category: string
  source: string
  publishTime: string
  keywords?: string
  depthLevel?: string
}

defineProps<{
  article: Article
}>()

defineEmits<{
  click: []
}>()

const getCategoryTagType = (category: string) => {
  const types: Record<string, any> = {
    'AI': 'primary',
    '自动驾驶': 'warning',
    '嵌入式Linux': 'danger',
    '其他': 'info'
  }
  return types[category] || 'info'
}

const getDepthTagType = (depth: string) => {
  const types: Record<string, any> = {
    '新闻': 'info',
    '工程实践': 'success',
    '学术': 'warning'
  }
  return types[depth] || 'info'
}

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const parseKeywords = (keywords: string) => {
  if (!keywords) return []
  return keywords.split(',').map(k => k.trim()).filter(k => k)
}
</script>

<style scoped>
.article-card {
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 12px;
}

.article-title {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-item .el-icon {
  font-size: 14px;
}

.article-keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.article-keywords .el-tag {
  font-size: 12px;
}
</style>
