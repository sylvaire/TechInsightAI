import apiClient from './client'
import type {
  ApiResponse,
  Article,
  DailyDigest,
  SearchParams,
  SearchResult,
  ArticleQueryParams,
  RelatedArticle
} from './types'

// 文章 API
export const articleApi = {
  /**
   * 获取今日概览
   */
  getTodayDigest(): Promise<ApiResponse<DailyDigest>> {
    return apiClient.get('/articles/today')
  },

  /**
   * 获取文章详情
   */
  getArticleDetail(id: number): Promise<ApiResponse<Article>> {
    return apiClient.get(`/articles/${id}`)
  },

  /**
   * 按分类查询文章
   */
  getArticlesByCategory(category: string, params?: ArticleQueryParams): Promise<ApiResponse<Article[]>> {
    return apiClient.get(`/articles/category/${category}`, { params })
  },

  /**
   * 搜索文章
   */
  searchArticles(params: SearchParams): Promise<ApiResponse<SearchResult>> {
    return apiClient.get('/articles/search', { params })
  },

  /**
   * 获取最新文章
   */
  getLatestArticles(params?: ArticleQueryParams): Promise<ApiResponse<Article[]>> {
    return apiClient.get('/articles/latest', { params })
  },

  /**
   * 按来源查询文章
   */
  getArticlesBySource(source: string, params?: ArticleQueryParams): Promise<ApiResponse<Article[]>> {
    return apiClient.get(`/articles/source/${source}`, { params })
  },

  /**
   * 获取统计信息
   */
  getStats(): Promise<ApiResponse<any>> {
    return apiClient.get('/articles/stats')
  },

  /**
   * 获取分类列表
   */
  getCategories(): Promise<ApiResponse<string[]>> {
    return apiClient.get('/articles/categories')
  },

  /**
   * 清理过期文章
   */
  cleanupArticles(): Promise<ApiResponse<void>> {
    return apiClient.post('/articles/cleanup')
  },

  /**
   * 更新文章摘要
   */
  updateArticleSummary(id: number, summary: string): Promise<ApiResponse<Article>> {
    return apiClient.put(`/articles/${id}/summary`, { summary })
  },

  /**
   * 获取相关文章
   */
  getRelatedArticles(id: number): Promise<ApiResponse<RelatedArticle[]>> {
    return apiClient.get(`/articles/${id}/related`)
  }
}

export default articleApi
