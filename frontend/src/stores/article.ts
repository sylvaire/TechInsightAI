import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { articleApi } from '@/api'
import type { Article, DailyDigest, CategoryStats } from '@/api/types'

// 文章状态管理
export const useArticleStore = defineStore('article', () => {
  // 状态
  const articles = ref<Article[]>([])
  const currentArticle = ref<Article | null>(null)
  const dailyDigest = ref<DailyDigest | null>(null)
  const relatedArticles = ref<Article[]>([])
  const loading = ref(false)
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(20)

  // 计算属性
  const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

  const categoryStats = computed(() => {
    if (!dailyDigest.value) return []
    return dailyDigest.value.categories || []
  })

  const hotArticles = computed(() => {
    if (!dailyDigest.value) return []
    return dailyDigest.value.hotArticles || []
  })

  const todaySummary = computed(() => {
    return dailyDigest.value?.todaySummary || ''
  })

  // 获取今日概览
  const fetchTodayDigest = async () => {
    loading.value = true
    try {
      const response = await articleApi.getTodayDigest()
      if (response.data) {
        dailyDigest.value = response.data
      }
    } catch (error) {
      console.error('获取今日概览失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取文章详情
  const fetchArticleDetail = async (id: number) => {
    loading.value = true
    try {
      const response = await articleApi.getArticleDetail(id)
      if (response.data) {
        currentArticle.value = response.data
      }
    } catch (error) {
      console.error('获取文章详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 按分类查询文章
  const fetchArticlesByCategory = async (category: string, params?: any) => {
    loading.value = true
    try {
      const response = await articleApi.getArticlesByCategory(category, params)
      if (response.data) {
        articles.value = response.data
        total.value = response.data.length
      }
    } catch (error) {
      console.error('获取分类文章失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取最新文章
  const fetchLatestArticles = async (params?: any) => {
    loading.value = true
    try {
      const response = await articleApi.getLatestArticles(params)
      if (response.data) {
        articles.value = response.data
        total.value = response.data.length
      }
    } catch (error) {
      console.error('获取最新文章失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 搜索文章
  const searchArticles = async (params: any) => {
    loading.value = true
    try {
      const response = await articleApi.searchArticles(params)
      if (response.data) {
        articles.value = response.data.articles || []
        total.value = response.data.total || 0
      }
    } catch (error) {
      console.error('搜索文章失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取相关文章
  const fetchRelatedArticles = async (id: number) => {
    try {
      const response = await articleApi.getRelatedArticles(id)
      if (response.data) {
        relatedArticles.value = response.data
      }
    } catch (error) {
      console.error('获取相关文章失败:', error)
      // 相关文章失败不抛出错误
    }
  }

  // 获取分类列表
  const fetchCategories = async (): Promise<string[]> => {
    try {
      const response = await articleApi.getCategories()
      return response.data || []
    } catch (error) {
      console.error('获取分类列表失败:', error)
      return []
    }
  }

  // 清理文章数据
  const clearArticles = () => {
    articles.value = []
    total.value = 0
  }

  // 清理当前文章
  const clearCurrentArticle = () => {
    currentArticle.value = null
  }

  // 设置分页
  const setPagination = (page: number, size: number) => {
    currentPage.value = page
    pageSize.value = size
  }

  return {
    // 状态
    articles,
    currentArticle,
    dailyDigest,
    relatedArticles,
    loading,
    total,
    currentPage,
    pageSize,

    // 计算属性
    totalPages,
    categoryStats,
    hotArticles,
    todaySummary,

    // 方法
    fetchTodayDigest,
    fetchArticleDetail,
    fetchArticlesByCategory,
    fetchLatestArticles,
    searchArticles,
    fetchRelatedArticles,
    fetchCategories,
    clearArticles,
    clearCurrentArticle,
    setPagination
  }
})
