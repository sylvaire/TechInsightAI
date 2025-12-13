// 状态管理组合式函数
import { useArticleStore } from '@/stores/article'
import { useCrawlStore } from '@/stores/crawl'
import { useSystemStore } from '@/stores/system'

// 文章状态管理
export const useArticle = () => {
  const store = useArticleStore()
  return {
    // 状态
    articles: store.articles,
    currentArticle: store.currentArticle,
    dailyDigest: store.dailyDigest,
    relatedArticles: store.relatedArticles,
    loading: store.loading,
    total: store.total,
    currentPage: store.currentPage,
    pageSize: store.pageSize,
    totalPages: store.totalPages,
    categoryStats: store.categoryStats,
    hotArticles: store.hotArticles,
    todaySummary: store.todaySummary,

    // 方法
    fetchTodayDigest: store.fetchTodayDigest,
    fetchArticleDetail: store.fetchArticleDetail,
    fetchArticlesByCategory: store.fetchArticlesByCategory,
    fetchLatestArticles: store.fetchLatestArticles,
    searchArticles: store.searchArticles,
    fetchRelatedArticles: store.fetchRelatedArticles,
    fetchCategories: store.fetchCategories,
    clearArticles: store.clearArticles,
    clearCurrentArticle: store.clearCurrentArticle,
    setPagination: store.setPagination
  }
}

// 采集任务状态管理
export const useCrawl = () => {
  const store = useCrawlStore()
  return {
    // 状态
    crawlStatus: store.crawlStatus,
    crawlerInfo: store.crawlerInfo,
    crawlStats: store.crawlStats,
    loading: store.loading,

    // 方法
    fetchCrawlStatus: store.fetchCrawlStatus,
    triggerFullCrawl: store.triggerFullCrawl,
    triggerCrawl: store.triggerCrawl,
    fetchCrawlerInfo: store.fetchCrawlerInfo,
    fetchCrawlStats: store.fetchCrawlStats,
    testCrawler: store.testCrawler,
    stopCrawl: store.stopCrawl,
    pauseCrawl: store.pauseCrawl,
    resumeCrawl: store.resumeCrawl,
    clearCrawlData: store.clearCrawlData
  }
}

// 系统状态管理
export const useSystem = () => {
  const store = useSystemStore()
  return {
    // 状态
    systemStatus: store.systemStatus,
    cacheStats: store.cacheStats,
    tokenStats: store.tokenStats,
    schedulerStatus: store.schedulerStatus,
    systemMetrics: store.systemMetrics,
    healthCheck: store.healthCheck,
    envInfo: store.envInfo,
    loading: store.loading,

    // 方法
    fetchSystemStatus: store.fetchSystemStatus,
    fetchCacheStats: store.fetchCacheStats,
    fetchTokenStats: store.fetchTokenStats,
    fetchSchedulerStatus: store.fetchSchedulerStatus,
    fetchSystemMetrics: store.fetchSystemMetrics,
    fetchHealthCheck: store.fetchHealthCheck,
    fetchEnvInfo: store.fetchEnvInfo,
    clearCache: store.clearCache,
    restartSystem: store.restartSystem,
    fetchSystemLogs: store.fetchSystemLogs,
    exportSystemData: store.exportSystemData,
    clearAllData: store.clearAllData
  }
}

// 统一访问所有状态
export const useStores = () => {
  return {
    article: useArticle(),
    crawl: useCrawl(),
    system: useSystem()
  }
}
