import apiClient from './client'
import type {
  ApiResponse,
  CrawlStatus,
  CrawlerInfo,
  CrawlStats
} from './types'

// 采集任务 API
export const crawlApi = {
  /**
   * 触发全平台采集
   */
  triggerFullCrawl(): Promise<ApiResponse<{ taskId: string }>> {
    return apiClient.post('/crawl/trigger')
  },

  /**
   * 触发单源采集
   */
  triggerCrawl(sourceType: string): Promise<ApiResponse<{ taskId: string }>> {
    return apiClient.post(`/crawl/trigger/${sourceType}`)
  },

  /**
   * 获取采集状态
   */
  getCrawlStatus(): Promise<ApiResponse<CrawlStatus>> {
    return apiClient.get('/crawl/status')
  },

  /**
   * 测试采集器
   */
  testCrawler(sourceType: string): Promise<ApiResponse<any>> {
    return apiClient.post(`/crawl/test/${sourceType}`)
  },

  /**
   * 获取过滤器统计
   */
  getFilterStats(): Promise<ApiResponse<any>> {
    return apiClient.post('/crawl/filter/stats')
  },

  /**
   * 获取采集器信息
   */
  getCrawlerInfo(): Promise<ApiResponse<CrawlerInfo[]>> {
    return apiClient.get('/crawl/info')
  },

  /**
   * 获取采集统计
   */
  getCrawlStats(): Promise<ApiResponse<CrawlStats>> {
    return apiClient.get('/crawl/stats')
  },

  /**
   * 停止采集任务
   */
  stopCrawl(): Promise<ApiResponse<void>> {
    return apiClient.post('/crawl/stop')
  },

  /**
   * 暂停采集任务
   */
  pauseCrawl(): Promise<ApiResponse<void>> {
    return apiClient.post('/crawl/pause')
  },

  /**
   * 恢复采集任务
   */
  resumeCrawl(): Promise<ApiResponse<void>> {
    return apiClient.post('/crawl/resume')
  }
}

export default crawlApi
