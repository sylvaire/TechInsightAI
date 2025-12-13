import { describe, it, expect, vi, beforeEach } from 'vitest'
import { articleApi } from './article'
import apiClient from './client'

// Mock apiClient
vi.mock('./client', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('articleApi', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('getTodayDigest calls correct endpoint', () => {
    const mockResponse = { data: { todaySummary: 'Test' } }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getTodayDigest()

    expect(apiClient.get).toHaveBeenCalledWith('/articles/today')
  })

  it('getArticleDetail calls correct endpoint with id', () => {
    const mockResponse = { data: { id: 1, title: 'Test Article' } }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getArticleDetail(123)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/123')
  })

  it('getArticlesByCategory calls correct endpoint with category and params', () => {
    const mockResponse = { data: [{ id: 1, category: 'AI' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    const params = { page: 1, size: 20 }
    articleApi.getArticlesByCategory('AI', params)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/category/AI', { params })
  })

  it('getArticlesByCategory works without params', () => {
    const mockResponse = { data: [{ id: 1, category: 'AI' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getArticlesByCategory('AI')

    expect(apiClient.get).toHaveBeenCalledWith('/articles/category/AI', { params: undefined })
  })

  it('searchArticles calls correct endpoint with params', () => {
    const mockResponse = { data: { articles: [], total: 0 } }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    const params = { keyword: 'test', category: 'AI' }
    articleApi.searchArticles(params)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/search', { params })
  })

  it('getLatestArticles calls correct endpoint with params', () => {
    const mockResponse = { data: [{ id: 1, title: 'Latest' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    const params = { page: 1, size: 10 }
    articleApi.getLatestArticles(params)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/latest', { params })
  })

  it('getLatestArticles works without params', () => {
    const mockResponse = { data: [{ id: 1, title: 'Latest' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getLatestArticles()

    expect(apiClient.get).toHaveBeenCalledWith('/articles/latest', { params: undefined })
  })

  it('getArticlesBySource calls correct endpoint with source and params', () => {
    const mockResponse = { data: [{ id: 1, source: 'GitHub' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    const params = { page: 1 }
    articleApi.getArticlesBySource('GitHub', params)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/source/GitHub', { params })
  })

  it('getStats calls correct endpoint', () => {
    const mockResponse = { data: { total: 100 } }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getStats()

    expect(apiClient.get).toHaveBeenCalledWith('/articles/stats')
  })

  it('getCategories calls correct endpoint', () => {
    const mockResponse = { data: ['AI', '自动驾驶'] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getCategories()

    expect(apiClient.get).toHaveBeenCalledWith('/articles/categories')
  })

  it('cleanupArticles calls correct endpoint', () => {
    const mockResponse = { data: null }
    vi.mocked(apiClient.post).mockResolvedValue(mockResponse)

    articleApi.cleanupArticles()

    expect(apiClient.post).toHaveBeenCalledWith('/articles/cleanup')
  })

  it('updateArticleSummary calls correct endpoint with id and summary', () => {
    const mockResponse = { data: { id: 1, summary: 'New summary' } }
    vi.mocked(apiClient.put).mockResolvedValue(mockResponse)

    articleApi.updateArticleSummary(123, 'New summary')

    expect(apiClient.put).toHaveBeenCalledWith('/articles/123/summary', { summary: 'New summary' })
  })

  it('getRelatedArticles calls correct endpoint with id', () => {
    const mockResponse = { data: [{ id: 2, title: 'Related' }] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getRelatedArticles(123)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/123/related')
  })

  it('all methods return promises', () => {
    const mockResponse = { data: null }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)
    vi.mocked(apiClient.post).mockResolvedValue(mockResponse)
    vi.mocked(apiClient.put).mockResolvedValue(mockResponse)

    expect(articleApi.getTodayDigest()).toBeInstanceOf(Promise)
    expect(articleApi.getArticleDetail(1)).toBeInstanceOf(Promise)
    expect(articleApi.getArticlesByCategory('AI')).toBeInstanceOf(Promise)
    expect(articleApi.searchArticles({})).toBeInstanceOf(Promise)
    expect(articleApi.getLatestArticles()).toBeInstanceOf(Promise)
    expect(articleApi.getArticlesBySource('GitHub')).toBeInstanceOf(Promise)
    expect(articleApi.getStats()).toBeInstanceOf(Promise)
    expect(articleApi.getCategories()).toBeInstanceOf(Promise)
    expect(articleApi.cleanupArticles()).toBeInstanceOf(Promise)
    expect(articleApi.updateArticleSummary(1, 'summary')).toBeInstanceOf(Promise)
    expect(articleApi.getRelatedArticles(1)).toBeInstanceOf(Promise)
  })

  it('handles special characters in category parameter', () => {
    const mockResponse = { data: [] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getArticlesByCategory('AI/深度学习')

    expect(apiClient.get).toHaveBeenCalledWith('/articles/category/AI/深度学习', { params: undefined })
  })

  it('handles special characters in source parameter', () => {
    const mockResponse = { data: [] }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    articleApi.getArticlesBySource('GitHub/HackerNews')

    expect(apiClient.get).toHaveBeenCalledWith('/articles/source/GitHub/HackerNews', { params: undefined })
  })

  it('passes through all search params', () => {
    const mockResponse = { data: { articles: [], total: 0 } }
    vi.mocked(apiClient.get).mockResolvedValue(mockResponse)

    const params = {
      keyword: 'AI',
      category: 'AI',
      source: 'GitHub',
      startDate: '2024-01-01',
      endDate: '2024-01-31',
      page: 1,
      size: 20
    }

    articleApi.searchArticles(params)

    expect(apiClient.get).toHaveBeenCalledWith('/articles/search', { params })
  })
})
