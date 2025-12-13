import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useArticleStore } from './article'

// Mock API
vi.mock('@/api', () => ({
  articleApi: {
    getTodayDigest: vi.fn(),
    getArticleDetail: vi.fn(),
    getArticlesByCategory: vi.fn(),
    getLatestArticles: vi.fn(),
    searchArticles: vi.fn(),
    getRelatedArticles: vi.fn(),
    getCategories: vi.fn()
  }
}))

describe('article store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('has initial state', () => {
    const articleStore = useArticleStore()

    expect(articleStore.articles).toEqual([])
    expect(articleStore.currentArticle).toBeNull()
    expect(articleStore.dailyDigest).toBeNull()
    expect(articleStore.relatedArticles).toEqual([])
    expect(articleStore.loading).toBe(false)
    expect(articleStore.total).toBe(0)
    expect(articleStore.currentPage).toBe(1)
    expect(articleStore.pageSize).toBe(20)
  })

  it('calculates totalPages correctly', () => {
    const articleStore = useArticleStore()

    articleStore.total = 100
    articleStore.pageSize = 20
    expect(articleStore.totalPages).toBe(5)

    articleStore.total = 101
    expect(articleStore.totalPages).toBe(6)

    articleStore.total = 0
    expect(articleStore.totalPages).toBe(0)
  })

  it('returns empty categoryStats when dailyDigest is null', () => {
    const articleStore = useArticleStore()
    expect(articleStore.categoryStats).toEqual([])
  })

  it('returns categoryStats from dailyDigest', () => {
    const articleStore = useArticleStore()
    const mockCategories = [
      { name: 'AI', count: 10 },
      { name: '自动驾驶', count: 5 }
    ]

    articleStore.dailyDigest = {
      todaySummary: 'Test summary',
      categories: mockCategories,
      hotArticles: []
    }

    expect(articleStore.categoryStats).toEqual(mockCategories)
  })

  it('returns empty hotArticles when dailyDigest is null', () => {
    const articleStore = useArticleStore()
    expect(articleStore.hotArticles).toEqual([])
  })

  it('returns hotArticles from dailyDigest', () => {
    const articleStore = useArticleStore()
    const mockHotArticles = [
      { id: 1, title: 'Hot Article 1' },
      { id: 2, title: 'Hot Article 2' }
    ]

    articleStore.dailyDigest = {
      todaySummary: 'Test summary',
      categories: [],
      hotArticles: mockHotArticles
    }

    expect(articleStore.hotArticles).toEqual(mockHotArticles)
  })

  it('returns empty todaySummary when dailyDigest is null', () => {
    const articleStore = useArticleStore()
    expect(articleStore.todaySummary).toBe('')
  })

  it('returns todaySummary from dailyDigest', () => {
    const articleStore = useArticleStore()
    const mockSummary = 'Today is a good day'

    articleStore.dailyDigest = {
      todaySummary: mockSummary,
      categories: [],
      hotArticles: []
    }

    expect(articleStore.todaySummary).toBe(mockSummary)
  })

  it('fetches today digest successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockResponse = {
      data: {
        todaySummary: 'Test summary',
        categories: [],
        hotArticles: []
      }
    }

    vi.mocked(articleApi.getTodayDigest).mockResolvedValue(mockResponse)

    await articleStore.fetchTodayDigest()

    expect(articleStore.dailyDigest).toEqual(mockResponse.data)
    expect(articleStore.loading).toBe(false)
  })

  it('handles fetchTodayDigest error', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    vi.mocked(articleApi.getTodayDigest).mockRejectedValue(new Error('API Error'))

    await expect(articleStore.fetchTodayDigest()).rejects.toThrow('API Error')
    expect(articleStore.loading).toBe(false)
  })

  it('fetches article detail successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockArticle = { id: 1, title: 'Test Article' }
    const mockResponse = { data: mockArticle }

    vi.mocked(articleApi.getArticleDetail).mockResolvedValue(mockResponse)

    await articleStore.fetchArticleDetail(1)

    expect(articleStore.currentArticle).toEqual(mockArticle)
    expect(articleStore.loading).toBe(false)
  })

  it('fetches articles by category successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockArticles = [
      { id: 1, title: 'Article 1', category: 'AI' },
      { id: 2, title: 'Article 2', category: 'AI' }
    ]

    vi.mocked(articleApi.getArticlesByCategory).mockResolvedValue({ data: mockArticles })

    await articleStore.fetchArticlesByCategory('AI')

    expect(articleStore.articles).toEqual(mockArticles)
    expect(articleStore.total).toBe(2)
    expect(articleStore.loading).toBe(false)
  })

  it('fetches latest articles successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockArticles = [
      { id: 1, title: 'Latest Article 1' },
      { id: 2, title: 'Latest Article 2' }
    ]

    vi.mocked(articleApi.getLatestArticles).mockResolvedValue({ data: mockArticles })

    await articleStore.fetchLatestArticles()

    expect(articleStore.articles).toEqual(mockArticles)
    expect(articleStore.total).toBe(2)
    expect(articleStore.loading).toBe(false)
  })

  it('searches articles successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockResponse = {
      data: {
        articles: [
          { id: 1, title: 'Search Result 1' },
          { id: 2, title: 'Search Result 2' }
        ],
        total: 2
      }
    }

    vi.mocked(articleApi.searchArticles).mockResolvedValue(mockResponse)

    await articleStore.searchArticles({ keyword: 'test' })

    expect(articleStore.articles).toEqual(mockResponse.data.articles)
    expect(articleStore.total).toBe(2)
    expect(articleStore.loading).toBe(false)
  })

  it('fetches related articles successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockRelatedArticles = [
      { id: 2, title: 'Related Article 1' },
      { id: 3, title: 'Related Article 2' }
    ]

    vi.mocked(articleApi.getRelatedArticles).mockResolvedValue({ data: mockRelatedArticles })

    await articleStore.fetchRelatedArticles(1)

    expect(articleStore.relatedArticles).toEqual(mockRelatedArticles)
  })

  it('handles fetchRelatedArticles error without throwing', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    vi.mocked(articleApi.getRelatedArticles).mockRejectedValue(new Error('API Error'))

    await articleStore.fetchRelatedArticles(1)

    // 相关文章失败不应该抛出错误
    expect(articleStore.relatedArticles).toEqual([])
  })

  it('fetches categories successfully', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    const mockCategories = ['AI', '自动驾驶', '嵌入式Linux']
    vi.mocked(articleApi.getCategories).mockResolvedValue({ data: mockCategories })

    const result = await articleStore.fetchCategories()

    expect(result).toEqual(mockCategories)
  })

  it('handles fetchCategories error', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    vi.mocked(articleApi.getCategories).mockRejectedValue(new Error('API Error'))

    const result = await articleStore.fetchCategories()

    expect(result).toEqual([])
  })

  it('clears articles data', () => {
    const articleStore = useArticleStore()

    articleStore.articles = [{ id: 1, title: 'Test' }]
    articleStore.total = 100

    articleStore.clearArticles()

    expect(articleStore.articles).toEqual([])
    expect(articleStore.total).toBe(0)
  })

  it('clears current article', () => {
    const articleStore = useArticleStore()

    articleStore.currentArticle = { id: 1, title: 'Test' }

    articleStore.clearCurrentArticle()

    expect(articleStore.currentArticle).toBeNull()
  })

  it('sets pagination', () => {
    const articleStore = useArticleStore()

    articleStore.setPagination(3, 50)

    expect(articleStore.currentPage).toBe(3)
    expect(articleStore.pageSize).toBe(50)
  })

  it('sets loading state during async operations', async () => {
    const { articleApi } = await import('@/api')
    const articleStore = useArticleStore()

    vi.mocked(articleApi.getTodayDigest).mockImplementation(() => {
      expect(articleStore.loading).toBe(true)
      return Promise.resolve({ data: null })
    })

    await articleStore.fetchTodayDigest()
  })
})
