// 通用响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 文章相关类型
export interface Article {
  id: number
  title: string
  summary: string
  category: string
  source: string
  publishTime: string
  updateTime: string
  url: string
  keywords?: string
  depthLevel?: string
  hotScore?: number
}

// 分类统计
export interface CategoryStats {
  category: string
  count: number
  percentage: number
}

// 今日概览数据
export interface DailyDigest {
  total: number
  categories: CategoryStats[]
  hotArticles: Article[]
  todaySummary: string
}

// 文章查询参数
export interface ArticleQueryParams {
  page?: number
  size?: number
  category?: string
  source?: string
  depthLevel?: string
  sort?: string
  keyword?: string
}

// 搜索参数
export interface SearchParams extends ArticleQueryParams {
  timeRange?: string
}

// 搜索结果
export interface SearchResult {
  articles: Article[]
  total: number
  took: number
}

// 相关文章
export interface RelatedArticle extends Article {
  similarity: number
}

// 采集任务状态
export interface CrawlStatus {
  running: boolean
  lastRun?: string
  nextRun?: string
  currentTask?: string
  progress?: number
  totalTasks?: number
  completedTasks?: number
}

// 采集器信息
export interface CrawlerInfo {
  name: string
  sourceType: string
  enabled: boolean
  lastRun?: string
  status: 'idle' | 'running' | 'error'
  articleCount: number
}

// 采集统计
export interface CrawlStats {
  totalArticles: number
  todayArticles: number
  bySource: Record<string, number>
  byCategory: Record<string, number>
}

// 系统状态
export interface SystemStatus {
  status: 'UP' | 'DOWN'
  uptime: number
  version: string
  environment: string
}

// 缓存统计
export interface CacheStats {
  hitRate: number
  totalRequests: number
  hits: number
  misses: number
  keys: number
}

// Token 统计
export interface TokenStats {
  todayUsage: number
  todayCost: number
  monthUsage: number
  monthCost: number
  averageCost: number
}

// 调度器状态
export interface SchedulerStatus {
  enabled: boolean
  running: boolean
  nextExecution?: string
  tasks: SchedulerTask[]
}

// 调度任务
export interface SchedulerTask {
  name: string
  cron: string
  enabled: boolean
  lastRun?: string
  nextRun?: string
  status: 'SCHEDULED' | 'RUNNING' | 'ERROR'
}

// 系统指标
export interface SystemMetrics {
  cpu: number
  memory: number
  disk: number
  threads: number
  gc: {
    young: number
    old: number
  }
}

// 健康检查
export interface HealthCheck {
  status: 'UP' | 'DOWN'
  checks: {
    database: boolean
    redis: boolean
    openai: boolean
  }
}

// 环境信息
export interface EnvInfo {
  javaVersion: string
  osName: string
  osVersion: string
  activeProfiles: string[]
  buildTime: string
}
