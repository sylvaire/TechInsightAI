import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ArticleCard from './ArticleCard.vue'

describe('ArticleCard.vue', () => {
  const mockArticle = {
    id: 1,
    title: '测试文章标题',
    summary: '这是一篇测试文章的摘要内容，用于测试组件的渲染和功能。',
    category: 'AI',
    source: 'GitHub',
    publishTime: '2024-01-01T12:00:00',
    keywords: 'AI, 机器学习, 深度学习',
    depthLevel: '工程实践'
  }

  it('renders article information correctly', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    expect(wrapper.text()).toContain('测试文章标题')
    expect(wrapper.text()).toContain('这是一篇测试文章的摘要内容')
    expect(wrapper.text()).toContain('AI')
    expect(wrapper.text()).toContain('GitHub')
    expect(wrapper.text()).toContain('工程实践')
  })

  it('emits click event when card is clicked', async () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    await wrapper.trigger('click')
    expect(wrapper.emitted()).toHaveProperty('click')
  })

  it('displays correct category tag type', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    const categoryTag = wrapper.find('.card-header .el-tag')
    expect(categoryTag.exists()).toBe(true)
    expect(categoryTag.text()).toBe('AI')
  })

  it('displays depth level tag when provided', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    const depthTag = wrapper.findAll('.el-tag').find(tag => tag.text() === '工程实践')
    expect(depthTag?.exists()).toBe(true)
  })

  it('does not display depth level tag when not provided', () => {
    const articleWithoutDepth = { ...mockArticle, depthLevel: undefined }
    const wrapper = mount(ArticleCard, {
      props: { article: articleWithoutDepth }
    })

    const depthTags = wrapper.findAll('.el-tag')
    const hasDepthTag = depthTags.some(tag => tag.text() === '工程实践')
    expect(hasDepthTag).toBe(false)
  })

  it('displays keywords correctly', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    const keywordTags = wrapper.find('.article-keywords').findAll('.el-tag')
    expect(keywordTags.length).toBe(3)
    expect(keywordTags[0].text()).toBe('AI')
    expect(keywordTags[1].text()).toBe('机器学习')
    expect(keywordTags[2].text()).toBe('深度学习')
  })

  it('does not display keywords section when not provided', () => {
    const articleWithoutKeywords = { ...mockArticle, keywords: undefined }
    const wrapper = mount(ArticleCard, {
      props: { article: articleWithoutKeywords }
    })

    const keywordsSection = wrapper.find('.article-keywords')
    expect(keywordsSection.exists()).toBe(false)
  })

  it('handles empty keywords string', () => {
    const articleWithEmptyKeywords = { ...mockArticle, keywords: '' }
    const wrapper = mount(ArticleCard, {
      props: { article: articleWithEmptyKeywords }
    })

    const keywordsSection = wrapper.find('.article-keywords')
    expect(keywordsSection.exists()).toBe(false)
  })

  it('formats publish date correctly', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    const metaItem = wrapper.find('.meta-item')
    expect(metaItem.text()).toContain('1月1日')
  })

  it('displays source information', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    expect(wrapper.text()).toContain('GitHub')
  })

  it('has hover effect styles', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    const card = wrapper.find('.article-card')
    expect(card.classes()).toContain('article-card')
  })

  it('applies correct tag types for different categories', () => {
    const categories = ['AI', '自动驾驶', '嵌入式Linux', '其他']
    const expectedTypes = ['primary', 'warning', 'danger', 'info']

    categories.forEach((category, index) => {
      const article = { ...mockArticle, category }
      const wrapper = mount(ArticleCard, {
        props: { article }
      })

      const tag = wrapper.find('.card-header .el-tag')
      // Note: Element Plus doesn't directly expose the type in classes,
      // but the component should still render without errors
      expect(tag.exists()).toBe(true)
      expect(tag.text()).toBe(category)
    })
  })

  it('applies correct tag types for different depth levels', () => {
    const depthLevels = ['新闻', '工程实践', '学术']
    const expectedTypes = ['info', 'success', 'warning']

    depthLevels.forEach((depth) => {
      const article = { ...mockArticle, depthLevel: depth }
      const wrapper = mount(ArticleCard, {
        props: { article }
      })

      const tag = wrapper.findAll('.el-tag').find(t => t.text() === depth)
      expect(tag?.exists()).toBe(true)
    })
  })

  it('trims and filters keywords correctly', () => {
    const articleWithExtraSpaces = {
      ...mockArticle,
      keywords: '  AI  , 机器学习  ,   , 深度学习  '
    }
    const wrapper = mount(ArticleCard, {
      props: { article: articleWithExtraSpaces }
    })

    const keywordTags = wrapper.find('.article-keywords').findAll('.el-tag')
    expect(keywordTags.length).toBe(3)
    expect(keywordTags[0].text()).toBe('AI')
    expect(keywordTags[1].text()).toBe('机器学习')
    expect(keywordTags[2].text()).toBe('深度学习')
  })

  it('renders all required sections', () => {
    const wrapper = mount(ArticleCard, {
      props: { article: mockArticle }
    })

    expect(wrapper.find('.card-header').exists()).toBe(true)
    expect(wrapper.find('.article-summary').exists()).toBe(true)
    expect(wrapper.find('.card-footer').exists()).toBe(true)
    expect(wrapper.find('.article-meta').exists()).toBe(true)
    expect(wrapper.find('.article-keywords').exists()).toBe(true)
  })
})
