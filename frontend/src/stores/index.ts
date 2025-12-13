// Pinia Store 统一导出
export { useArticleStore } from './article'
export { useCrawlStore } from './crawl'
export { useSystemStore } from './system'

// 便捷访问方式
import { useArticleStore } from './article'
import { useCrawlStore } from './crawl'
import { useSystemStore } from './system'

export const useStores = () => {
  return {
    article: useArticleStore(),
    crawl: useCrawlStore(),
    system: useSystemStore()
  }
}
