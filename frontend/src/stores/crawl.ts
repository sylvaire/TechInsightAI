import { defineStore } from 'pinia'
import { ref } from 'vue'
import { crawlApi } from '@/api'
import type { CrawlStatus, CrawlerInfo, CrawlStats } from '@/api/types'

// 采集任务状态管理
export const useCrawlStore = defineStore('crawl', () => {
  // 状态
  const crawlStatus = ref<CrawlStatus | null>(null)
  const crawlerInfo = ref<CrawlerInfo[]>([])
  const crawlStats = ref<CrawlStats | null>(null)
  const loading = ref(false)

  // 获取采集状态
  const fetchCrawlStatus = async () => {
    loading.value = true
    try {
      const response = await crawlApi.getCrawlStatus()
      if (response.data) {
        crawlStatus.value = response.data
      }
    } catch (error) {
      console.error('获取采集状态失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 触发全平台采集
  const triggerFullCrawl = async () => {
    loading.value = true
    try {
      const response = await crawlApi.triggerFullCrawl()
      // 触发成功后刷新状态
      await fetchCrawlStatus()
      return response.data
    } catch (error) {
      console.error('触发全平台采集失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 触发单源采集
  const triggerCrawl = async (sourceType: string) => {
    loading.value = true
    try {
      const response = await crawlApi.triggerCrawl(sourceType)
      // 触发成功后刷新状态
      await fetchCrawlStatus()
      return response.data
    } catch (error) {
      console.error(`触发${sourceType}采集失败:`, error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取采集器信息
  const fetchCrawlerInfo = async () => {
    try {
      const response = await crawlApi.getCrawlerInfo()
      if (response.data) {
        crawlerInfo.value = response.data
      }
    } catch (error) {
      console.error('获取采集器信息失败:', error)
      // 不抛出错误，使用默认值
      crawlerInfo.value = []
    }
  }

  // 获取采集统计
  const fetchCrawlStats = async () => {
    try {
      const response = await crawlApi.getCrawlStats()
      if (response.data) {
        crawlStats.value = response.data
      }
    } catch (error) {
      console.error('获取采集统计失败:', error)
      // 不抛出错误，使用默认值
      crawlStats.value = {
        totalArticles: 0,
        todayArticles: 0,
        bySource: {},
        byCategory: {}
      }
    }
  }

  // 测试采集器
  const testCrawler = async (sourceType: string) => {
    loading.value = true
    try {
      const response = await crawlApi.testCrawler(sourceType)
      return response.data
    } catch (error) {
      console.error(`测试${sourceType}采集器失败:`, error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 停止采集
  const stopCrawl = async () => {
    loading.value = true
    try {
      await crawlApi.stopCrawl()
      await fetchCrawlStatus()
    } catch (error) {
      console.error('停止采集失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 暂停采集
  const pauseCrawl = async () => {
    loading.value = true
    try {
      await crawlApi.pauseCrawl()
      await fetchCrawlStatus()
    } catch (error) {
      console.error('暂停采集失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 恢复采集
  const resumeCrawl = async () => {
    loading.value = true
    try {
      await crawlApi.resumeCrawl()
      await fetchCrawlStatus()
    } catch (error) {
      console.error('恢复采集失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 清理数据
  const clearCrawlData = () => {
    crawlStatus.value = null
    crawlerInfo.value = []
    crawlStats.value = null
  }

  return {
    // 状态
    crawlStatus,
    crawlerInfo,
    crawlStats,
    loading,

    // 方法
    fetchCrawlStatus,
    triggerFullCrawl,
    triggerCrawl,
    fetchCrawlerInfo,
    fetchCrawlStats,
    testCrawler,
    stopCrawl,
    pauseCrawl,
    resumeCrawl,
    clearCrawlData
  }
})
