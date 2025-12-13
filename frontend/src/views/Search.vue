<template>
  <div class="search">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>搜索</h1>
      <p class="subtitle">搜索技术文章和资讯</p>
    </div>

    <!-- 搜索输入框 -->
    <el-card class="search-card">
      <div class="search-input-container">
        <el-input
          v-model="searchKeyword"
          placeholder="请输入关键词搜索..."
          size="large"
          clearable
          @input="handleSearchInput"
          @keyup.enter="triggerSearch"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
          <template #append>
            <el-button @click="triggerSearch" :loading="loading">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 快速筛选标签 -->
      <div class="quick-filters" v-if="!searchKeyword">
        <span class="filter-label">热门搜索：</span>
        <el-tag
          v-for="tag in popularTags"
          :key="tag"
          class="quick-tag"
          @click="selectQuickTag(tag)"
        >
          {{ tag }}
        </el-tag>
      </div>
    </el-card>

    <!-- 高级筛选 -->
    <el-card class="filter-card" v-if="showFilters">
      <el-collapse v-model="activeFilterNames">
        <el-collapse-item title="筛选条件" name="filters">
          <el-row :gutter="16">
            <el-col :xs="24" :sm="12" :md="6">
              <div class="filter-item">
                <span class="filter-label">分类：</span>
                <el-select v-model="filters.category" placeholder="全部分类" clearable>
                  <el-option label="AI" value="AI" />
                  <el-option label="自动驾驶" value="自动驾驶" />
                  <el-option label="嵌入式Linux" value="嵌入式Linux" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </div>
            </el-col>

            <el-col :xs="24" :sm="12" :md="6">
              <div class="filter-item">
                <span class="filter-label">来源：</span>
                <el-select v-model="filters.source" placeholder="全部来源" clearable>
                  <el-option label="GitHub" value="github" />
                  <el-option label="HackerNews" value="hackernews" />
                  <el-option label="Reddit" value="reddit" />
                  <el-option label="RSS" value="rss" />
                </el-select>
              </div>
            </el-col>

            <el-col :xs="24" :sm="12" :md="6">
              <div class="filter-item">
                <span class="filter-label">深度：</span>
                <el-select v-model="filters.depthLevel" placeholder="全部深度" clearable>
                  <el-option label="新闻" value="新闻" />
                  <el-option label="工程实践" value="工程实践" />
                  <el-option label="学术" value="学术" />
                </el-select>
              </div>
            </el-col>

            <el-col :xs="24" :sm="12" :md="6">
              <div class="filter-item">
                <span class="filter-label">时间范围：</span>
                <el-select v-model="filters.timeRange" placeholder="不限时间" clearable>
                  <el-option label="过去24小时" value="24h" />
                  <el-option label="过去7天" value="7d" />
                  <el-option label="过去30天" value="30d" />
                  <el-option label="过去90天" value="90d" />
                </el-select>
              </div>
            </el-col>
          </el-row>

          <el-row :gutter="16" style="margin-top: 16px">
            <el-col :xs="24" :sm="12" :md="8">
              <div class="filter-item">
                <span class="filter-label">排序：</span>
                <el-select v-model="sortBy" placeholder="按相关度排序">
                  <el-option label="相关度" value="relevance" />
                  <el-option label="最新发布" value="publish_time" />
                  <el-option label="最近更新" value="update_time" />
                </el-select>
              </div>
            </el-col>

            <el-col :xs="24" :sm="12" :md="8">
              <div class="filter-item">
                <span class="filter-label">每页显示：</span>
                <el-select v-model="pageSize" placeholder="20条/页">
                  <el-option label="10条/页" :value="10" />
                  <el-option label="20条/页" :value="20" />
                  <el-option label="50条/页" :value="50" />
                  <el-option label="100条/页" :value="100" />
                </el-select>
              </div>
            </el-col>

            <el-col :xs="24" :sm="24" :md="8" class="filter-actions">
              <el-button @click="resetFilters">重置</el-button>
              <el-button type="primary" @click="applyFilters">应用筛选</el-button>
            </el-col>
          </el-row>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- 搜索结果统计和操作栏 -->
    <div class="results-header" v-if="hasSearched">
      <div class="results-info">
        <span class="results-count">
          找到 <strong>{{ total }}</strong> 条相关结果
          <span v-if="searchKeyword">（关键词： "{{ searchKeyword }}"）</span>
        </span>
      </div>
      <div class="results-actions">
        <el-button text @click="toggleFilters">
          <el-icon><Filter /></el-icon>
          {{ showFilters ? '收起筛选' : '展开筛选' }}
        </el-button>
        <el-button text @click="clearSearch">
          <el-icon><Close /></el-icon>
          清除搜索
        </el-button>
      </div>
    </div>

    <!-- 活跃筛选标签 -->
    <div class="active-filters" v-if="hasActiveFilters">
      <span class="filter-label">当前筛选：</span>
      <el-tag
        v-if="filters.category"
        closable
        @close="removeFilter('category')"
      >
        分类：{{ filters.category }}
      </el-tag>
      <el-tag
        v-if="filters.source"
        closable
        @close="removeFilter('source')"
      >
        来源：{{ filters.source }}
      </el-tag>
      <el-tag
        v-if="filters.depthLevel"
        closable
        @close="removeFilter('depthLevel')"
      >
        深度：{{ filters.depthLevel }}
      </el-tag>
      <el-tag
        v-if="filters.timeRange"
        closable
        @close="removeFilter('timeRange')"
      >
        时间：{{ getTimeRangeLabel(filters.timeRange) }}
      </el-tag>
    </div>

    <!-- 搜索结果列表 -->
    <div class="results-container" v-loading="loading">
      <template v-if="searchResults.length > 0">
        <ArticleCard
          v-for="article in searchResults"
          :key="article.id"
          :article="article"
          @click="goToDetail(article.id)"
        />
      </template>

      <el-empty
        v-else-if="!loading && hasSearched"
        description="没有找到相关文章"
      >
        <template #description>
          <p>请尝试：</p>
          <ul style="text-align: left; margin-top: 8px">
            <li>检查拼写是否正确</li>
            <li>尝试使用更通用的关键词</li>
            <li>减少筛选条件</li>
            <li>尝试使用同义词</li>
          </ul>
        </template>
      </el-empty>

      <el-empty
        v-else-if="!loading && !hasSearched"
        description="请输入关键词开始搜索"
      />
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="searchResults.length > 0">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Filter, Close } from '@element-plus/icons-vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { articleApi } from '@/api'

const route = useRoute()
const router = useRouter()

const searchKeyword = ref('')
const searchResults = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)
const sortBy = ref('relevance')
const showFilters = ref(false)
const activeFilterNames = ref(['filters'])
const hasSearched = ref(false)

const filters = ref({
  category: '',
  source: '',
  depthLevel: '',
  timeRange: ''
})

const popularTags = [
  'GPT-4', '自动驾驶', 'Linux内核', '机器学习',
  '深度学习', 'Tesla', 'OpenAI', '嵌入式系统'
]

const hasActiveFilters = computed(() => {
  return !!(filters.value.category || filters.value.source ||
           filters.value.depthLevel || filters.value.timeRange)
})

// 防抖搜索
let searchTimeout: NodeJS.Timeout | null = null

const handleSearchInput = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout)
  }
  searchTimeout = setTimeout(() => {
    if (searchKeyword.value.trim()) {
      triggerSearch()
    }
  }, 500)
}

const triggerSearch = () => {
  currentPage.value = 1
  performSearch()
}

const performSearch = async () => {
  if (!searchKeyword.value.trim() && !hasActiveFilters.value) {
    ElMessage.warning('请输入搜索关键词或选择筛选条件')
    return
  }

  loading.value = true
  hasSearched.value = true
  try {
    // 构建搜索参数
    const params: any = {
      keyword: searchKeyword.value.trim(),
      category: filters.value.category || undefined,
      source: filters.value.source || undefined,
      depthLevel: filters.value.depthLevel || undefined,
      timeRange: filters.value.timeRange || undefined,
      sort: sortBy.value !== 'relevance' ? sortBy.value : undefined,
      page: currentPage.value,
      size: pageSize.value
    }

    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (params[key] === undefined || params[key] === '') {
        delete params[key]
      }
    })

    const response = await articleApi.searchArticles(params)

    if (response.data) {
      searchResults.value = response.data.articles || []
      total.value = response.data.total || 0
    }

  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败，请重试')

    // 使用本地模拟数据作为降级方案
    if (searchKeyword.value.includes('GPT') || searchKeyword.value.includes('OpenAI')) {
      searchResults.value = [
        {
          id: 1,
          title: 'OpenAI 发布 GPT-4 Turbo 最新版本，性能大幅提升',
          summary: 'OpenAI 宣布 GPT-4 Turbo 迎来重大更新，在推理速度、准确性和成本控制方面均有显著改进...',
          category: 'AI',
          source: 'github',
          publishTime: new Date().toISOString(),
          keywords: 'GPT-4, OpenAI, 人工智能, 大语言模型',
          depthLevel: '新闻'
        },
        {
          id: 5,
          title: 'OpenAI API 定价调整：成本降低 50%',
          summary: 'OpenAI 宣布调整 API 定价策略，GPT-3.5-turbo 的使用成本降低 50%，使更多开发者能够负担...',
          category: 'AI',
          source: 'hackernews',
          publishTime: new Date().toISOString(),
          keywords: 'OpenAI, API, 定价, 成本',
          depthLevel: '新闻'
        }
      ]
    } else {
      searchResults.value = []
    }
    total.value = searchResults.value.length
  } finally {
    loading.value = false
  }
}

const toggleFilters = () => {
  showFilters.value = !showFilters.value
}

const resetFilters = () => {
  filters.value = {
    category: '',
    source: '',
    depthLevel: '',
    timeRange: ''
  }
  ElMessage.success('已重置筛选条件')
}

const applyFilters = () => {
  currentPage.value = 1
  performSearch()
}

const removeFilter = (key: string) => {
  ;(filters.value as any)[key] = ''
  performSearch()
}

const selectQuickTag = (tag: string) => {
  searchKeyword.value = tag
  triggerSearch()
}

const clearSearch = () => {
  searchKeyword.value = ''
  searchResults.value = []
  hasSearched.value = false
  total.value = 0
  router.replace('/search')
}

const getTimeRangeLabel = (range: string) => {
  const labels: Record<string, string> = {
    '24h': '过去24小时',
    '7d': '过去7天',
    '30d': '过去30天',
    '90d': '过去90天'
  }
  return labels[range] || range
}

const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  performSearch()
}

const handleCurrentChange = (page: number) => {
  currentPage.value = page
  performSearch()
}

const goToDetail = (id: number) => {
  router.push(`/article/${id}`)
}

// 监听路由参数变化
watch(() => route.query, (newQuery) => {
  if (newQuery.keyword) {
    searchKeyword.value = newQuery.keyword as string
    if (newQuery.category) {
      filters.value.category = newQuery.category as string
    }
    performSearch()
  }
}, { immediate: true })

// 同步搜索参数到 URL
watch([searchKeyword, filters, sortBy, currentPage, pageSize], () => {
  const query: Record<string, any> = {}

  if (searchKeyword.value) {
    query.keyword = searchKeyword.value
  }
  if (filters.value.category) {
    query.category = filters.value.category
  }
  if (filters.value.source) {
    query.source = filters.value.source
  }
  if (filters.value.depthLevel) {
    query.depthLevel = filters.value.depthLevel
  }
  if (filters.value.timeRange) {
    query.timeRange = filters.value.timeRange
  }
  if (sortBy.value !== 'relevance') {
    query.sort = sortBy.value
  }
  if (currentPage.value !== 1) {
    query.page = currentPage.value
  }
  if (pageSize.value !== 20) {
    query.size = pageSize.value
  }

  router.replace({ path: '/search', query })
})

onMounted(() => {
  // 从 URL 参数初始化搜索
  const query = route.query
  if (query.keyword) {
    searchKeyword.value = query.keyword as string
    hasSearched.value = true
  }
  if (query.category) filters.value.category = query.category as string
  if (query.source) filters.value.source = query.source as string
  if (query.depthLevel) filters.value.depthLevel = query.depthLevel as string
  if (query.timeRange) filters.value.timeRange = query.timeRange as string
  if (query.sort) sortBy.value = query.sort as string
  if (query.page) currentPage.value = parseInt(query.page as string)
  if (query.size) pageSize.value = parseInt(query.size as string)

  if (hasSearched.value) {
    performSearch()
  }
})
</script>

<style scoped>
.search {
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

.search-card {
  margin-bottom: 20px;
}

.search-input-container {
  margin-bottom: 16px;
}

.search-input {
  width: 100%;
}

.quick-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.filter-card {
  margin-bottom: 20px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  min-width: 60px;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: flex-end;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 0 4px;
}

.results-info {
  font-size: 14px;
  color: #606266;
}

.results-count strong {
  color: #409eff;
}

.results-actions {
  display: flex;
  gap: 8px;
}

.active-filters {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.results-container {
  min-height: 400px;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
