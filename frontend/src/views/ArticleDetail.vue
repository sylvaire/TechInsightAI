<template>
  <div class="article-detail" v-loading="loading">
    <!-- 返回按钮 -->
    <el-button @click="goBack" class="back-button" text>
      <el-icon><ArrowLeft /></el-icon>
      返回
    </el-button>

    <!-- 文章内容 -->
    <el-card v-if="article" class="article-card">
      <template #header>
        <div class="article-header">
          <div class="article-title">{{ article.title }}</div>
          <div class="article-meta">
            <el-tag :type="getCategoryTagType(article.category)" size="small">
              {{ article.category }}
            </el-tag>
            <el-tag v-if="article.depthLevel" :type="getDepthTagType(article.depthLevel)" size="small">
              {{ article.depthLevel }}
            </el-tag>
          </div>
        </div>
      </template>

      <div class="article-content">
        <!-- 基本信息 -->
        <div class="info-section">
          <div class="info-row">
            <span class="info-label">
              <el-icon><User /></el-icon>
              来源：
            </span>
            <span class="info-value">{{ article.source }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">
              <el-icon><Calendar /></el-icon>
              发布时间：
            </span>
            <span class="info-value">{{ formatDate(article.publishTime) }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">
              <el-icon><Link /></el-icon>
              原文链接：
            </span>
            <a :href="article.url" target="_blank" class="info-link">{{ article.url }}</a>
          </div>
        </div>

        <!-- AI 摘要 -->
        <el-divider content-position="left">
          <span class="divider-text">
            <el-icon><Document /></el-icon>
            AI 摘要
          </span>
        </el-divider>
        <div class="summary-section">
          <p>{{ article.summary || '暂无摘要' }}</p>
        </div>

        <!-- 关键词 -->
        <el-divider v-if="article.keywords" content-position="left">
          <span class="divider-text">
            <el-icon><PriceTag /></el-icon>
            关键词
          </span>
        </el-divider>
        <div v-if="article.keywords" class="keywords-section">
          <el-tag
            v-for="(keyword, index) in parseKeywords(article.keywords)"
            :key="index"
            size="small"
            effect="plain"
          >
            {{ keyword }}
          </el-tag>
        </div>

        <!-- 操作按钮 -->
        <el-divider />
        <div class="actions">
          <el-button type="primary" @click="openOriginalUrl" :icon="Link">
            查看原文
          </el-button>
          <el-button @click="shareArticle" :icon="Share">
            分享
          </el-button>
          <el-button @click="copyLink" :icon="DocumentCopy">
            复制链接
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 相关文章推荐 -->
    <el-card v-if="relatedArticles.length > 0" class="related-card">
      <template #header>
        <span class="card-title">相关文章推荐</span>
      </template>
      <div class="related-articles">
        <div
          v-for="related in relatedArticles"
          :key="related.id"
          class="related-item"
          @click="goToArticle(related.id)"
        >
          <div class="related-title">{{ related.title }}</div>
          <div class="related-meta">
            <el-tag size="small">{{ related.category }}</el-tag>
            <span class="related-date">{{ formatDate(related.publishTime) }}</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  User,
  Calendar,
  Link,
  Document,
  PriceTag,
  Share,
  DocumentCopy
} from '@element-plus/icons-vue'
import { articleApi } from '@/api'

interface Article {
  id: number
  title: string
  summary: string
  category: string
  source: string
  publishTime: string
  url: string
  keywords?: string
  depthLevel?: string
}

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const article = ref<Article | null>(null)
const relatedArticles = ref<Article[]>([])

const fetchArticle = async () => {
  const id = route.params.id as string
  loading.value = true
  try {
    // 获取文章详情
    const articleResponse = await articleApi.getArticleDetail(parseInt(id))

    if (articleResponse.data) {
      article.value = articleResponse.data
    }

    // 获取相关文章
    try {
      const relatedResponse = await articleApi.getRelatedArticles(parseInt(id))
      if (relatedResponse.data) {
        relatedArticles.value = relatedResponse.data
      }
    } catch (relatedError) {
      console.warn('获取相关文章失败:', relatedError)
      // 相关文章失败不影响主流程
    }

  } catch (error) {
    console.error('获取文章失败:', error)
    ElMessage.error('获取文章失败')

    // 使用本地模拟数据作为降级方案
    article.value = {
      id: parseInt(id),
      title: 'OpenAI 发布 GPT-4 Turbo 最新版本，性能大幅提升',
      summary: 'OpenAI 宣布 GPT-4 Turbo 迎来重大更新，在推理速度、准确性和成本控制方面均有显著改进。本次更新主要包含以下几个方面的优化：首先，模型在处理复杂推理任务时的速度提升了约 30%，这得益于新的注意力机制优化和模型压缩技术。其次，在代码生成和数学问题求解方面，准确性提高了约 15%。此外，OpenAI 还优化了模型的成本结构，使得开发者可以以更低的价格使用 GPT-4 Turbo。这一更新将使得更多开发者和企业能够负担得起高性能的 AI 服务，推动人工智能技术的普及和应用。',
      category: 'AI',
      source: 'github',
      publishTime: new Date().toISOString(),
      url: 'https://github.com/openai/gpt-4-turbo',
      keywords: 'GPT-4, OpenAI, 人工智能, 大语言模型',
      depthLevel: '新闻'
    }

    relatedArticles.value = [
      {
        id: 2,
        title: 'Tesla FSD Beta v12.3 正式发布',
        category: '自动驾驶',
        publishTime: new Date().toISOString(),
        url: '#'
      },
      {
        id: 3,
        title: 'DeepMind 发布 Gemini Ultra',
        category: 'AI',
        publishTime: new Date().toISOString(),
        url: '#'
      }
    ]
  } finally {
    loading.value = false
  }
}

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
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const parseKeywords = (keywords: string) => {
  if (!keywords) return []
  return keywords.split(',').map(k => k.trim()).filter(k => k)
}

const goBack = () => {
  router.back()
}

const openOriginalUrl = () => {
  if (article.value?.url) {
    window.open(article.value.url, '_blank')
  }
}

const shareArticle = () => {
  ElMessage.success('分享功能开发中')
}

const copyLink = async () => {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('链接已复制到剪贴板')
  } catch {
    ElMessage.error('复制失败')
  }
}

const goToArticle = (id: number) => {
  router.push(`/article/${id}`)
}

onMounted(() => {
  fetchArticle()
})
</script>

<style scoped>
.article-detail {
  padding: 0;
}

.back-button {
  margin-bottom: 16px;
}

.article-card {
  margin-bottom: 20px;
}

.article-header {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.article-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  line-height: 1.5;
}

.article-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.article-content {
  padding: 20px 0;
}

.info-section {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 24px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-label {
  color: #606266;
  font-weight: 500;
  min-width: 100px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.info-value {
  color: #303133;
}

.info-link {
  color: #409eff;
  text-decoration: none;
}

.info-link:hover {
  text-decoration: underline;
}

.summary-section {
  padding: 16px;
  background-color: #ecf5ff;
  border-left: 4px solid #409eff;
  border-radius: 4px;
  line-height: 1.8;
  color: #606266;
}

.divider-text {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 600;
  color: #303133;
}

.keywords-section {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.related-card {
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.related-articles {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.related-item {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.related-item:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.related-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.related-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.related-date {
  font-size: 12px;
  color: #909399;
}
</style>
