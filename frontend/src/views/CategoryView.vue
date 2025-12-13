<template>
  <div class="category-view">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>{{ categoryTitle }}</h1>
      <p class="subtitle">{{ articles.length }} 篇文章</p>
    </div>

    <!-- 分类标签 -->
    <div class="category-tabs">
      <el-tabs v-model="activeCategory" @tab-change="handleCategoryChange">
        <el-tab-pane label="全部" name="all">
          <template #label>
            <span class="tab-label">
              <el-icon><Document /></el-icon>
              全部
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="AI" name="AI">
          <template #label>
            <span class="tab-label">
              <el-icon><Cpu /></el-icon>
              AI
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="自动驾驶" name="自动驾驶">
          <template #label>
            <span class="tab-label">
              <el-icon><Van /></el-icon>
              自动驾驶
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="嵌入式Linux" name="嵌入式Linux">
          <template #label>
            <span class="tab-label">
              <el-icon><Monitor /></el-icon>
              嵌入式Linux
            </span>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 筛选和排序 -->
    <el-card class="filter-card">
      <el-row :gutter="16" align="middle">
        <el-col :xs="24" :sm="12" :md="8">
          <div class="filter-item">
            <span class="filter-label">来源：</span>
            <el-select v-model="selectedSource" placeholder="全部来源" clearable>
              <el-option label="GitHub" value="github" />
              <el-option label="HackerNews" value="hackernews" />
              <el-option label="Reddit" value="reddit" />
              <el-option label="RSS" value="rss" />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8">
          <div class="filter-item">
            <span class="filter-label">深度：</span>
            <el-select v-model="selectedDepth" placeholder="全部深度" clearable>
              <el-option label="新闻" value="新闻" />
              <el-option label="工程实践" value="工程实践" />
              <el-option label="学术" value="学术" />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="24" :md="8">
          <div class="filter-item">
            <span class="filter-label">排序：</span>
            <el-select v-model="sortBy" placeholder="按时间排序">
              <el-option label="最新发布" value="publish_time" />
              <el-option label="最近更新" value="update_time" />
            </el-select>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 文章列表 -->
    <div class="articles-container" v-loading="loading">
      <template v-if="filteredArticles.length > 0">
        <ArticleCard
          v-for="article in filteredArticles"
          :key="article.id"
          :article="article"
          @click="goToDetail(article.id)"
        />
      </template>
      <el-empty v-else-if="!loading" description="暂无相关文章" />
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="filteredArticles.length > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document,
  Cpu,
  Van,
  Monitor
} from '@element-plus/icons-vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { articleApi } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const articles = ref([])
const activeCategory = ref('all')
const selectedSource = ref('')
const selectedDepth = ref('')
const sortBy = ref('publish_time')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const categoryTitle = computed(() => {
  const category = route.params.category as string
  return category === 'all' ? '全部分类' : category
})

const filteredArticles = computed(() => {
  let result = [...articles.value]

  // 按分类过滤
  if (activeCategory.value !== 'all') {
    result = result.filter(article => article.category === activeCategory.value)
  }

  // 按来源过滤
  if (selectedSource.value) {
    result = result.filter(article => article.source === selectedSource.value)
  }

  // 按深度过滤
  if (selectedDepth.value) {
    result = result.filter(article => article.depthLevel === selectedDepth.value)
  }

  // 排序
  result.sort((a, b) => {
    if (sortBy.value === 'publish_time') {
      return new Date(b.publishTime).getTime() - new Date(a.publishTime).getTime()
    } else {
      return new Date(b.updateTime).getTime() - new Date(a.updateTime).getTime()
    }
  })

  total.value = result.length
  return result
})

const fetchArticles = async () => {
  loading.value = true
  try {
    const category = route.params.category as string

    let response
    if (category && category !== 'all') {
      // 按分类查询
      response = await articleApi.getArticlesByCategory(category, {
        page: currentPage.value,
        size: pageSize.value,
        source: selectedSource.value || undefined,
        depthLevel: selectedDepth.value || undefined,
        sort: sortBy.value
      })
    } else {
      // 获取最新文章
      response = await articleApi.getLatestArticles({
        page: currentPage.value,
        size: pageSize.value,
        source: selectedSource.value || undefined,
        depthLevel: selectedDepth.value || undefined,
        sort: sortBy.value
      })
    }

    if (response.data) {
      articles.value = response.data
    }

  } catch (error) {
    console.error('获取文章失败:', error)
    ElMessage.error('获取文章失败')

    // 使用本地模拟数据作为降级方案
    articles.value = [
      {
        id: 3,
        title: 'DeepMind 发布 Gemini Ultra，多模态能力超越 GPT-4',
        summary: 'Google DeepMind 发布了最新的大语言模型 Gemini Ultra，在文本、图像、代码等多模态任务上表现优异...',
        category: 'AI',
        source: 'github',
        publishTime: new Date().toISOString(),
        updateTime: new Date().toISOString(),
        keywords: 'Gemini, DeepMind, GPT-4, 多模态',
        depthLevel: '新闻'
      },
      {
        id: 4,
        title: 'Waymo 宣布在凤凰城全面开放无人驾驶出租车服务',
        summary: 'Waymo 宣布其无人驾驶出租车服务 Waymo One 将在凤凰城全面开放运营，这是自动驾驶商业化迈出的重要一步...',
        category: '自动驾驶',
        source: 'hackernews',
        publishTime: new Date().toISOString(),
        updateTime: new Date().toISOString(),
        keywords: 'Waymo, 无人驾驶, 自动驾驶',
        depthLevel: '新闻'
      }
    ]
  } finally {
    loading.value = false
  }
}

const handleCategoryChange = (category: string) => {
  if (category === 'all') {
    router.push('/')
  } else {
    router.push(`/category/${category}`)
  }
  currentPage.value = 1
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
}

const goToDetail = (id: number) => {
  router.push(`/article/${id}`)
}

onMounted(() => {
  const category = route.params.category as string
  if (category && category !== 'all') {
    activeCategory.value = category
  }
  fetchArticles()
})

watch(() => route.params.category, (newCategory) => {
  if (newCategory && newCategory !== 'all') {
    activeCategory.value = newCategory as string
  }
  fetchArticles()
})
</script>

<style scoped>
.category-view {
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

.category-tabs {
  margin-bottom: 20px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 4px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.articles-container {
  min-height: 400px;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
