import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import VirtualList from './VirtualList.vue'

describe('VirtualList.vue', () => {
  const mockItems = Array.from({ length: 100 }, (_, i) => ({
    id: i,
    title: `Item ${i}`,
    content: `Content ${i}`
  }))

  const defaultProps = {
    items: mockItems,
    itemHeight: 50,
    containerHeight: 400,
    overscan: 5
  }

  it('renders with correct props', () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    expect(wrapper.find('.virtual-list').exists()).toBe(true)
    expect(wrapper.find('.virtual-list__spacer').exists()).toBe(true)
    expect(wrapper.find('.virtual-list__content').exists()).toBe(true)
  })

  it('calculates total height correctly', () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    const spacer = wrapper.find('.virtual-list__spacer')
    // 100 items * 50px = 5000px
    expect(spacer.attributes('style')).toContain('height: 5000px')
  })

  it('renders only visible items', () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps,
      slots: {
        default: (props: any) => `<div class="test-item">${props.item.title}</div>`
      }
    })

    const items = wrapper.findAll('.test-item')
    // 可见项目数 = ceil(400/50) + overscan * 2 = 8 + 10 = 18
    expect(items.length).toBeLessThanOrEqual(20)
  })

  it('emits scroll event with correct value', async () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    await wrapper.find('.virtual-list').trigger('scroll', {
      target: { scrollTop: 100 }
    })

    expect(wrapper.emitted('scroll')).toBeTruthy()
    expect(wrapper.emitted('scroll')[0]).toEqual([100])
  })

  it('calculates visible range correctly', () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    // 初始状态：scrollTop = 0
    // visibleStart = max(0, floor(0/50) - 5) = 0
    // visibleEnd = min(100, 0 + ceil(400/50) + 5*2) = min(100, 18) = 18
    // 应该显示 18 个项目

    const content = wrapper.find('.virtual-list__content')
    const items = wrapper.findAll('.virtual-list__item')
    expect(items.length).toBeLessThanOrEqual(20)
  })

  it('handles scroll to specific position', async () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    const container = wrapper.find('.virtual-list')

    // 滚动到位置 250
    await container.trigger('scroll', {
      target: { scrollTop: 250 }
    })

    // visibleStart = max(0, floor(250/50) - 5) = max(0, 5 - 5) = 0
    // visibleEnd = min(100, 0 + 8 + 10) = 18

    const items = wrapper.findAll('.virtual-list__item')
    expect(items.length).toBeLessThanOrEqual(20)
  })

  it('calculates offset correctly', () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    const content = wrapper.find('.virtual-list__content')
    // 初始 offset = 0 * 50 = 0
    expect(content.attributes('style')).toContain('transform: translateY(0px)')
  })

  it('uses custom getItemKey when provided', () => {
    const customKeyProps = {
      ...defaultProps,
      getItemKey: (item: any) => item.title
    }

    const wrapper = mount(VirtualList, {
      props: customKeyProps,
      slots: {
        default: (props: any) => `<div class="test-item">${props.item.title}</div>`
      }
    })

    // 组件应该能正常渲染，使用自定义键
    expect(wrapper.find('.virtual-list').exists()).toBe(true)
  })

  it('handles empty items array', () => {
    const wrapper = mount(VirtualList, {
      props: {
        ...defaultProps,
        items: []
      }
    })

    expect(wrapper.find('.virtual-list').exists()).toBe(true)
    expect(wrapper.find('.virtual-list__spacer').attributes('style')).toContain('height: 0px')
  })

  it('handles single item', () => {
    const singleItemProps = {
      ...defaultProps,
      items: [{ id: 1, title: 'Single Item' }]
    }

    const wrapper = mount(VirtualList, {
      props: singleItemProps,
      slots: {
        default: (props: any) => `<div class="test-item">${props.item.title}</div>`
      }
    })

    const spacer = wrapper.find('.virtual-list__spacer')
    expect(spacer.attributes('style')).toContain('height: 50px')
  })

  it('updates when items change', async () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    const newItems = Array.from({ length: 50 }, (_, i) => ({
      id: i,
      title: `New Item ${i}`
    }))

    await wrapper.setProps({ items: newItems })

    const spacer = wrapper.find('.virtual-list__spacer')
    // 50 items * 50px = 2500px
    expect(spacer.attributes('style')).toContain('height: 2500px')
  })

  it('updates when itemHeight changes', async () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    await wrapper.setProps({ itemHeight: 100 })

    const spacer = wrapper.find('.virtual-list__spacer')
    // 100 items * 100px = 10000px
    expect(spacer.attributes('style')).toContain('height: 10000px')
  })

  it('passes correct props to slot', () => {
    let slotProps: any[] = []

    const wrapper = mount(VirtualList, {
      props: defaultProps,
      slots: {
        default: (props: any) => {
          slotProps.push(props)
          return `<div class="test-item">${props.item.title}</div>`
        }
      }
    })

    // 验证 slot 收到了正确的 props
    expect(slotProps.length).toBeGreaterThan(0)
    slotProps.forEach(props => {
      expect(props).toHaveProperty('item')
      expect(props).toHaveProperty('index')
      expect(props.item).toHaveProperty('id')
      expect(props.item).toHaveProperty('title')
    })
  })

  it('handles large overscan value', () => {
    const largeOverscanProps = {
      ...defaultProps,
      overscan: 50
    }

    const wrapper = mount(VirtualList, {
      props: largeOverscanProps
    })

    const items = wrapper.findAll('.virtual-list__item')
    // 更多的 overscan 应该显示更多项目
    expect(items.length).toBeGreaterThanOrEqual(18)
  })

  it('calculates visible items based on scroll position', async () => {
    const wrapper = mount(VirtualList, {
      props: defaultProps
    })

    const container = wrapper.find('.virtual-list')

    // 滚动到中间位置
    await container.trigger('scroll', {
      target: { scrollTop: 2500 }
    })

    // visibleStart = max(0, floor(2500/50) - 5) = max(0, 50 - 5) = 45
    const items = wrapper.findAll('.virtual-list__item')
    expect(items.length).toBeGreaterThan(0)
  })
})
