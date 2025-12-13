import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import LazyImage from './LazyImage.vue'

// Mock IntersectionObserver
global.IntersectionObserver = class IntersectionObserver {
  observe() {
    return null
  }
  disconnect() {
    return null
  }
  unobserve() {
    return null
  }
}

describe('LazyImage.vue', () => {
  const defaultProps = {
    src: 'https://example.com/image.jpg',
    alt: 'Test Image',
    placeholder: 'https://example.com/placeholder.jpg',
    lazy: true,
    threshold: 0
  }

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('renders placeholder when lazy loading and not visible', () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    expect(wrapper.find('.lazy-image__placeholder').exists()).toBe(true)
    expect(wrapper.find('.lazy-image__img').exists()).toBe(false)
  })

  it('renders image when lazy is false', () => {
    const props = { ...defaultProps, lazy: false }
    const wrapper = mount(LazyImage, {
      props
    })

    expect(wrapper.find('.lazy-image__img').exists()).toBe(true)
    expect(wrapper.find('.lazy-image__placeholder').exists()).toBe(false)
  })

  it('renders image when visible', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    // 模拟元素进入视口
    await wrapper.setData({ isVisible: true })

    expect(wrapper.find('.lazy-image__img').exists()).toBe(true)
    expect(wrapper.find('.lazy-image__placeholder').exists()).toBe(false)
  })

  it('shows loaded state when image loads successfully', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    await img.trigger('load')

    expect(wrapper.vm.loaded).toBe(true)
    expect(img.classes()).toContain('loaded')
  })

  it('emits load event when image loads', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    await img.trigger('load')

    expect(wrapper.emitted('load')).toBeTruthy()
  })

  it('handles image load error', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    await img.trigger('error', new Event('error'))

    expect(wrapper.vm.error).toBe(true)
    expect(wrapper.vm.loaded).toBe(false)
  })

  it('emits error event when image fails to load', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    const mockEvent = new Event('error')
    await img.trigger('error', mockEvent)

    expect(wrapper.emitted('error')).toBeTruthy()
    expect(wrapper.emitted('error')[0]).toEqual([mockEvent])
  })

  it('uses placeholder when not loaded', () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    expect(wrapper.vm.currentSrc).toBe('https://example.com/placeholder.jpg')
  })

  it('uses actual src when loaded', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ loaded: true })

    expect(wrapper.vm.currentSrc).toBe('https://example.com/image.jpg')
  })

  it('uses actual src when lazy is false', () => {
    const props = { ...defaultProps, lazy: false }
    const wrapper = mount(LazyImage, {
      props
    })

    expect(wrapper.vm.currentSrc).toBe('https://example.com/image.jpg')
  })

  it('displays alt text on image', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    expect(img.attributes('alt')).toBe('Test Image')
  })

  it('has correct image source when visible', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })

    const img = wrapper.find('.lazy-image__img')
    expect(img.attributes('src')).toBe('https://example.com/image.jpg')
  })

  it('cleans up observer on unmount', async () => {
    const disconnectSpy = vi.spyOn(IntersectionObserver.prototype, 'disconnect')
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    wrapper.unmount()

    expect(disconnectSpy).toHaveBeenCalled()
  })

  it('removes scroll listener on unmount', () => {
    const removeEventListenerSpy = vi.spyOn(window, 'removeEventListener')
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    wrapper.unmount()

    expect(removeEventListenerSpy).toHaveBeenCalledWith('scroll', expect.any(Function))
  })

  it('applies loaded class when image is loaded', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })
    const img = wrapper.find('.lazy-image__img')
    await img.trigger('load')

    expect(img.classes()).toContain('loaded')
  })

  it('does not apply loaded class before image loads', async () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    await wrapper.setData({ isVisible: true })
    const img = wrapper.find('.lazy-image__img')

    expect(img.classes()).not.toContain('loaded')
  })

  it('handles empty src prop', () => {
    const props = { ...defaultProps, src: '' }
    const wrapper = mount(LazyImage, {
      props
    })

    expect(wrapper.find('.lazy-image').exists()).toBe(true)
  })

  it('uses default placeholder when placeholder prop is empty', () => {
    const props = { ...defaultProps, placeholder: '' }
    const wrapper = mount(LazyImage, {
      props
    })

    expect(wrapper.vm.currentSrc).toBe('')
  })

  it('shows placeholder with picture icon', () => {
    const wrapper = mount(LazyImage, {
      props: defaultProps
    })

    const placeholder = wrapper.find('.lazy-image__placeholder')
    expect(placeholder.exists()).toBe(true)
    expect(placeholder.find('.el-icon').exists()).toBe(true)
  })

  it('sets threshold correctly', () => {
    const props = { ...defaultProps, threshold: 0.5 }
    const wrapper = mount(LazyImage, {
      props
    })

    expect(wrapper.vm.threshold).toBe(0.5)
  })
})
