// API 统一导出
export { default as apiClient } from './client'
export * from './types'

// API 服务
export { default as articleApi } from './article'
export { default as crawlApi } from './crawl'
export { default as systemApi } from './system'

// 便捷的 API 访问方式
import articleApi from './article'
import crawlApi from './crawl'
import systemApi from './system'

const api = {
  article: articleApi,
  crawl: crawlApi,
  system: systemApi
}

export default api
