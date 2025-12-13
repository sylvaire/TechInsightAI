<template>
  <div class="daily-digest">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>今日技术概览</h1>
      <p class="subtitle">{{ currentDate }}</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="32" color="#409eff">
              <Document />
            </el-icon>
            <div class="stat-info">
              <div class="stat-number">{{ stats.todayCount || 0 }}</div>
              <div class="stat-label">今日文章</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="32" color="#67c23a">
              <Cpu />
            </el-icon>
            <div class="stat-info">
              <div class="stat-number">{{ stats.aiCount || 0 }}</div>
              <div class="stat-label">AI 相关</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="32" color="#e6a23c">
              <Van />
            </el-icon>
            <div class="stat-info">
              <div class="stat-number">{{ stats.autonomousDrivingCount || 0 }}</div>
              <div class="stat-label">自动驾驶</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon" :size="32" color="#f56c6c">
              <Monitor />
            </el-icon>
            <div class="stat-info">
              <div class="stat-number">{{ stats.embeddedLinuxCount || 0 }}</div>
              <div class="stat-label">嵌入式Linux</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日文章列表 -->
    <el-card class="articles-card">
      <template #header>
        <div class="card-header">
          <span>今日热门文章</span>
          <el-button type="primary" size="small" @click="refreshArticles" :loading="loading">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <div v-loading="loading" class="articles-container">
        <template v-if="articles.length > 0">
          <ArticleCard
            v-for="article in articles"
            :key="article.id"
            :article="article"
            @click="goToDetail(article.id)"
          />
        </template>
        <el-empty v-else-if="!loading" description="暂无今日文章" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document,
  Cpu,
  Van,
  Monitor,
  Refresh
} from '@element-plus/icons-vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { articleApi } from '@/api'

const router = useRouter()
const loading = ref(false)
const articles = ref([])
const stats = ref({
  todayCount: 0,
  aiCount: 0,
  autonomousDrivingCount: 0,
  embeddedLinuxCount: 0
})

const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const fetchTodayArticles = async () => {
  loading.value = true
  try {
    const response = await articleApi.getTodayDigest()

    if (response.data) {
      const { hotArticles, categories } = response.data

      // 设置文章列表
      articles.value = hotArticles || []

      // 计算统计数据
      const categoryStats = categories || []
      stats.value = {
        todayCount: articles.value.length,
        aiCount: categoryStats.find(c => c.category === 'AI')?.count || 0,
        autonomousDrivingCount: categoryStats.find(c => c.category === '自动驾驶')?.count || 0,
        embeddedLinuxCount: categoryStats.find(c => c.category === '嵌入式Linux')?.count || 0
      }
    }

  } catch (error) {
    console.error('获取今日文章失败:', error)
    ElMessage.error('获取今日文章失败')

    // 使用本地模拟数据作为降级方案
    articles.value = [
      {
        id: 1,
        title: 'OpenAI 发布 GPT-4 Turbo 最新版本，性能大幅提升',
        summary: 'OpenAI 宣布 GPT-4 Turbo 迎来重大更新，在推理速度、准确性和成本控制方面均有显著改进...',
        category: 'AI',
        source: 'github',
        publishTime: new Date().toISOString(),
        keywords: 'GPT-4, OpenAI, 人工智能',
        depthLevel: '新闻'
      },
      {
        id: 2,
        title: 'Tesla FSD Beta v12.3 正式发布，全面采用神经网络端到端架构',
        summary: 'Tesla 发布了完全自动驾驶系统 FSD Beta v12.3 版本，标志着从规则驱动向神经网络端到端架构的重大转变...',
        category: '自动驾驶',
        source: 'hackernews',
        publishTime: new Date().toISOString(),
        keywords: 'Tesla, FSD, 自动驾驶',
        depthLevel: '工程实践'
      }
    ]

    stats.value = {
      todayCount: articles.value.length,
      aiCount: 1,
      autonomousDrivingCount: 1,
      embeddedLinuxCount: 0
    }
  } finally {
    loading.value = false
  }
}

const refreshArticles = () => {
  fetchTodayArticles()
  ElMessage.success('刷新成功')
}

const goToDetail = (id: number) => {
  router.push(`/article/${id}`)
}

onMounted(() => {
  fetchTodayArticles()
})
</script>

<style scoped>
.daily-digest {
  padding: 0;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 14px;
  color: #909399;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.articles-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.articles-container {
  min-height: 200px;
}
</style>
