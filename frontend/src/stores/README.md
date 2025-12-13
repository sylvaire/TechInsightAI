# 状态管理 (Pinia)

本项目使用 Pinia 作为状态管理解决方案，提供了类型安全、响应式的状态管理。

## Store 结构

### 1. Article Store (`useArticleStore`)

管理文章相关的所有状态和数据。

**状态:**
- `articles` - 文章列表
- `currentArticle` - 当前文章详情
- `dailyDigest` - 今日概览数据
- `relatedArticles` - 相关文章
- `loading` - 加载状态
- `total` - 总数量
- `currentPage` - 当前页
- `pageSize` - 每页大小

**方法:**
- `fetchTodayDigest()` - 获取今日概览
- `fetchArticleDetail(id)` - 获取文章详情
- `fetchArticlesByCategory(category, params)` - 按分类查询文章
- `fetchLatestArticles(params)` - 获取最新文章
- `searchArticles(params)` - 搜索文章
- `fetchRelatedArticles(id)` - 获取相关文章
- `fetchCategories()` - 获取分类列表

### 2. Crawl Store (`useCrawlStore`)

管理数据采集任务的状态。

**状态:**
- `crawlStatus` - 采集状态
- `crawlerInfo` - 采集器信息
- `crawlStats` - 采集统计
- `loading` - 加载状态

**方法:**
- `fetchCrawlStatus()` - 获取采集状态
- `triggerFullCrawl()` - 触发全平台采集
- `triggerCrawl(sourceType)` - 触发单源采集
- `fetchCrawlerInfo()` - 获取采集器信息
- `fetchCrawlStats()` - 获取采集统计
- `testCrawler(sourceType)` - 测试采集器
- `stopCrawl()` - 停止采集
- `pauseCrawl()` - 暂停采集
- `resumeCrawl()` - 恢复采集

### 3. System Store (`useSystemStore`)

管理系统监控和配置状态。

**状态:**
- `systemStatus` - 系统状态
- `cacheStats` - 缓存统计
- `tokenStats` - Token 使用统计
- `schedulerStatus` - 调度器状态
- `systemMetrics` - 系统指标
- `healthCheck` - 健康检查结果
- `envInfo` - 环境信息
- `loading` - 加载状态

**方法:**
- `fetchSystemStatus()` - 获取系统状态
- `fetchCacheStats()` - 获取缓存统计
- `fetchTokenStats()` - 获取 Token 统计
- `fetchSchedulerStatus()` - 获取调度器状态
- `fetchSystemMetrics()` - 获取系统指标
- `fetchHealthCheck()` - 健康检查
- `fetchEnvInfo()` - 获取环境信息
- `clearCache()` - 清空缓存
- `restartSystem()` - 重启系统
- `fetchSystemLogs(params)` - 获取系统日志
- `exportSystemData(format)` - 导出系统数据

## 使用方法

### 组合式 API 方式 (推荐)

```typescript
import { useArticle, useCrawl, useSystem } from '@/composables/useStore'

// 在组件中使用
export default {
  setup() {
    const article = useArticle()
    const crawl = useCrawl()
    const system = useSystem()

    // 访问状态
    console.log(article.articles)
    console.log(article.loading)

    // 调用方法
    onMounted(() => {
      article.fetchTodayDigest()
    })

    return {
      article,
      crawl,
      system
    }
  }
}
```

### 直接使用 Store

```typescript
import { useArticleStore } from '@/stores/article'

export default {
  setup() {
    const articleStore = useArticleStore()

    // 访问状态
    console.log(articleStore.articles)
    console.log(articleStore.loading)

    // 调用方法
    onMounted(() => {
      articleStore.fetchTodayDigest()
    })

    return {
      articles: articleStore.articles,
      loading: articleStore.loading
    }
  }
}
```

## 最佳实践

1. **在组件中使用组合式函数**
   ```typescript
   const article = useArticle()
   ```

2. **在计算属性中使用 Store 状态**
   ```typescript
   const totalPages = computed(() => Math.ceil(article.total / article.pageSize))
   ```

3. **在 watch 中监听状态变化**
   ```typescript
   watch(() => article.currentPage, (newPage) => {
     // 处理页码变化
   })
   ```

4. **错误处理**
   ```typescript
   try {
     await article.fetchTodayDigest()
   } catch (error) {
     console.error('获取数据失败:', error)
   }
   ```

5. **数据持久化**
   ```typescript
   // Pinia 支持插件进行数据持久化
   // 可以使用 pinia-plugin-persistedstate
   ```

## 开发工具

### Vue DevTools

安装 Vue DevTools 浏览器扩展，可以：
- 查看 Pinia store 的状态
- 追踪状态变化
- 时间旅行调试

### TypeScript 支持

所有 Store 都提供完整的 TypeScript 类型支持：
- 状态类型检查
- 方法参数类型检查
- 智能提示和自动完成

## 注意事项

1. **避免在 Store 中直接调用 DOM API**
2. **将异步操作封装在 Store 中**
3. **合理拆分 Store，避免单个 Store 过大**
4. **使用计算属性处理复杂的状态逻辑**
5. **及时清理不需要的状态数据**
