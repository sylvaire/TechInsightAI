/**
 * 性能优化工具函数
 */

/**
 * 防抖函数
 * @param func 要执行的函数
 * @param wait 等待时间（毫秒）
 * @param immediate 是否立即执行
 */
export function debounce<T extends (...args: any[]) => any>(
  func: T,
  wait: number,
  immediate = false
): (...args: Parameters<T>) => void {
  let timeout: NodeJS.Timeout | null = null

  return function executedFunction(...args: Parameters<T>) {
    const later = () => {
      timeout = null
      if (!immediate) func.apply(this, args)
    }

    const callNow = immediate && !timeout
    if (timeout) clearTimeout(timeout)
    timeout = setTimeout(later, wait)
    if (callNow) func.apply(this, args)
  }
}

/**
 * 节流函数
 * @param func 要执行的函数
 * @param limit 时间限制（毫秒）
 */
export function throttle<T extends (...args: any[]) => any>(
  func: T,
  limit: number
): (...args: Parameters<T>) => void {
  let inThrottle: boolean
  return function executedFunction(...args: Parameters<T>) {
    if (!inThrottle) {
      func.apply(this, args)
      inThrottle = true
      setTimeout(() => (inThrottle = false), limit)
    }
  }
}

/**
 * 深度克隆对象
 * @param obj 要克隆的对象
 */
export function deepClone<T>(obj: T): T {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj.getTime()) as unknown as T
  if (obj instanceof Array) return obj.map(item => deepClone(item)) as unknown as T
  if (typeof obj === 'object') {
    const clonedObj = {} as { [key: string]: any }
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        clonedObj[key] = deepClone(obj[key])
      }
    }
    return clonedObj as T
  }
  return obj
}

/**
 * 缓存函数结果
 * @param fn 要缓存的函数
 * @param keyGenerator 缓存键生成器
 */
export function memoize<T extends (...args: any[]) => any>(
  fn: T,
  keyGenerator?: (...args: Parameters<T>) => string
): T {
  const cache = new Map<string, ReturnType<T>>()

  return ((...args: Parameters<T>) => {
    const key = keyGenerator ? keyGenerator(...args) : JSON.stringify(args)
    if (cache.has(key)) {
      return cache.get(key)!
    }

    const result = fn.apply(this, args)
    cache.set(key, result)
    return result
  }) as T
}

/**
 * 批量更新 DOM（减少重排重绘）
 * @param updates 更新函数数组
 */
export function batchDOMUpdates(updates: Array<() => void>): void {
  requestAnimationFrame(() => {
    updates.forEach(update => update())
  })
}

/**
 * 计算函数执行时间
 * @param fn 要测量的函数
 */
export function measureExecutionTime<T extends (...args: any[]) => any>(
  fn: T
): T & { executionTime: number } {
  const wrapped = ((...args: Parameters<T>) => {
    const start = performance.now()
    const result = fn.apply(this, args)
    const end = performance.now()
    ;(wrapped as any).executionTime = end - start
    return result
  }) as T & { executionTime: number }

  return wrapped
}

/**
 * 异步延迟函数
 * @param ms 延迟时间（毫秒）
 */
export const sleep = (ms: number): Promise<void> => {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/**
 * 并发限制函数
 * @param tasks 任务数组
 * @param limit 并发限制数
 */
export async function concurrencyLimit<T, R>(
  tasks: Array<() => Promise<T>>,
  limit: number
): Promise<R[]> {
  const results: R[] = []
  let index = 0

  async function runTask(task: () => Promise<T>): Promise<T> {
    return await task()
  }

  const workers = new Array(Math.min(limit, tasks.length))
    .fill(null)
    .map(async () => {
      while (index < tasks.length) {
        const currentIndex = index++
        const result = await runTask(tasks[currentIndex])
        results[currentIndex] = result
      }
    })

  await Promise.all(workers)
  return results as R[]
}

/**
 * 性能监控类
 */
export class PerformanceMonitor {
  private marks = new Map<string, number>()

  /**
   * 开始性能测量
   * @param name 测量名称
   */
  start(name: string): void {
    this.marks.set(name, performance.now())
  }

  /**
   * 结束性能测量
   * @param name 测量名称
   * @returns 执行时间（毫秒）
   */
  end(name: string): number {
    const start = this.marks.get(name)
    if (!start) {
      console.warn(`Performance mark "${name}" not found`)
      return 0
    }

    const duration = performance.now() - start
    this.marks.delete(name)
    return duration
  }

  /**
   * 测量函数执行时间
   * @param name 测量名称
   * @param fn 要测量的函数
   * @returns 函数执行结果
   */
  async measure<T>(name: string, fn: () => Promise<T>): Promise<T> {
    this.start(name)
    try {
      const result = await fn()
      const duration = this.end(name)
      console.log(`Performance [${name}]: ${duration.toFixed(2)}ms`)
      return result
    } catch (error) {
      this.end(name)
      throw error
    }
  }
}

// 全局性能监控实例
export const performanceMonitor = new PerformanceMonitor()
