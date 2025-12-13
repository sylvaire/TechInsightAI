/**
 * 预加载策略组合式函数
 */

import { ref, onMounted, onUnmounted } from 'vue'

interface PreloadOptions {
  /**
   * 预加载延迟时间（毫秒）
   */
  delay?: number
  /**
   * 空闲时预加载
   */
  idle?: boolean
  /**
   * 鼠标悬停时预加载
   */
  hover?: boolean
  /**
   * 视口进入时预加载
   */
  viewport?: boolean
  /**
   * 预加载数量限制
   */
  limit?: number
}

/**
 * 资源预加载器
 */
export function usePreload(options: PreloadOptions = {}) {
  const {
    delay = 1000,
    idle = true,
    hover = true,
    viewport = true,
    limit = 10
  } = options

  const loadedResources = ref<Set<string>>(new Set())
  const loadingResources = ref<Set<string>>(new Set())
  const queue = ref<Array<() => Promise<void>>>([])

  /**
   * 预加载资源
   */
  const preload = async (url: string): Promise<void> => {
    if (loadedResources.value.has(url) || loadingResources.value.has(url)) {
      return
    }

    loadingResources.value.add(url)

    try {
      // 根据资源类型选择预加载方式
      if (url.match(/\.(js|css)$/)) {
        await preloadScript(url)
      } else if (url.match(/\.(png|jpg|jpeg|gif|webp|svg)$/)) {
        await preloadImage(url)
      } else if (url.match(/\.(woff|woff2|ttf|otf)$/)) {
        await preloadFont(url)
      } else {
        await fetch(url)
      }

      loadedResources.value.add(url)
    } catch (error) {
      console.warn(`Failed to preload resource: ${url`, error)
    } finally {
      loadingResources.value.delete(url)
    }
  }

  /**
   * 预加载脚本
   */
  const preloadScript = (url: string): Promise<void> => {
    return new Promise((resolve, reject) => {
      const link = document.createElement('link')
      link.rel = 'prefetch'
      link.href = url
      link.onload = () => resolve()
      link.onerror = () => reject(new Error(`Failed to preload script: ${url}`))
      document.head.appendChild(link)
    })
  }

  /**
   * 预加载图片
   */
  const preloadImage = (url: string): Promise<void> => {
    return new Promise((resolve, reject) => {
      const img = new Image()
      img.onload = () => resolve()
      img.onerror = () => reject(new Error(`Failed to preload image: ${url}`))
      img.src = url
    })
  }

  /**
   * 预加载字体
   */
  const preloadFont = (url: string): Promise<void> => {
    return new Promise((resolve, reject) => {
      const fontFace = new FontFace('preload-font', `url(${url})`)
      fontFace.load()
        .then(() => resolve())
        .catch(() => reject(new Error(`Failed to preload font: ${url}`)))
    })
  }

  /**
   * 批量预加载
   */
  const preloadBatch = async (urls: string[]): Promise<void> => {
    const limitedUrls = urls.slice(0, limit)
    await Promise.allSettled(limitedUrls.map(url => preload(url)))
  }

  /**
   * 空闲时预加载
   */
  const preloadOnIdle = (urls: string[]) => {
    if ('requestIdleCallback' in window) {
      ;(window as any).requestIdleCallback(() => {
        preloadBatch(urls)
      })
    } else {
      setTimeout(() => {
        preloadBatch(urls)
      }, delay)
    }
  }

  /**
   * 鼠标悬停时预加载
   */
  const preloadOnHover = (urls: string[]) => {
    return {
      onMouseenter: () => preloadBatch(urls),
      onTouchstart: () => preloadBatch(urls)
    }
  }

  /**
   * 视口进入时预加载
   */
  const preloadOnViewport = (urls: string[]) => {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            preloadBatch(urls)
            observer.disconnect()
          }
        })
      },
      { threshold: 0.1 }
    )

    return {
      observe: (element: HTMLElement) => {
        observer.observe(element)
      },
      disconnect: () => {
        observer.disconnect()
      }
    }
  }

  /**
   * 路由预加载
   */
  const preloadRoute = async (routeName: string) => {
    // 动态导入路由组件
    const routes = import.meta.glob('@/views/**/*.vue')
    const routeKey = `/src/views/${routeName}.vue`

    if (routes[routeKey]) {
      await routes[routeKey]()
    }
  }

  /**
   * 预加载关键资源
   */
  const preloadCriticalResources = (resources: string[]) => {
    resources.forEach(resource => {
      preload(resource)
    })
  }

  /**
   * 预加载下一页面资源
   */
  const preloadNextPage = (nextPageUrls: string[]) => {
    preloadBatch(nextPageUrls)
  }

  /**
   * 检查资源是否已加载
   */
  const isLoaded = (url: string): boolean => {
    return loadedResources.value.has(url)
  }

  /**
   * 获取预加载状态
   */
  const getStatus = () => {
    return {
      loaded: Array.from(loadedResources.value),
      loading: Array.from(loadingResources.value),
      queueSize: queue.value.length
    }
  }

  /**
   * 清空预加载缓存
   */
  const clear = () => {
    loadedResources.value.clear()
    loadingResources.value.clear()
    queue.value = []
  }

  return {
    preload,
    preloadBatch,
    preloadOnIdle,
    preloadOnHover,
    preloadOnViewport,
    preloadRoute,
    preloadCriticalResources,
    preloadNextPage,
    isLoaded,
    getStatus,
    clear,
    loadedResources,
    loadingResources
  }
}

/**
 * 图片懒加载组合式函数
 */
export function useLazyImage() {
  const loadedImages = ref<Set<string>>(new Set())
  const observer = ref<IntersectionObserver | null>(null)

  /**
   * 初始化懒加载观察器
   */
  const initObserver = () => {
    if ('IntersectionObserver' in window) {
      observer.value = new IntersectionObserver(
        (entries) => {
          entries.forEach((entry) => {
            if (entry.isIntersecting) {
              const img = entry.target as HTMLImageElement
              const src = img.dataset.src
              if (src) {
                img.src = src
                img.onload = () => {
                  loadedImages.value.add(src)
                  img.classList.add('loaded')
                }
                observer.value?.unobserve(img)
              }
            }
          })
        },
        {
          rootMargin: '50px'
        }
      )
    }
  }

  /**
   * 观察图片元素
   */
  const observe = (img: HTMLImageElement) => {
    if (observer.value) {
      observer.value.observe(img)
    }
  }

  /**
   * 取消观察
   */
  const unobserve = (img: HTMLImageElement) => {
    if (observer.value) {
      observer.value.unobserve(img)
    }
  }

  /**
   * 预加载图片
   */
  const preload = (src: string): Promise<void> => {
    return new Promise((resolve, reject) => {
      const img = new Image()
      img.onload = () => {
        loadedImages.value.add(src)
        resolve()
      }
      img.onerror = reject
      img.src = src
    })
  }

  onMounted(() => {
    initObserver()
  })

  onUnmounted(() => {
    if (observer.value) {
      observer.value.disconnect()
    }
  })

  return {
    observe,
    unobserve,
    preload,
    loadedImages,
    isLoaded: (src: string) => loadedImages.value.has(src)
  }
}
