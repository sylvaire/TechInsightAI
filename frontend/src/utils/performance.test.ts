import { describe, it, expect, vi, beforeEach, beforeAll } from 'vitest'
import {
  debounce,
  throttle,
  deepClone,
  memoize,
  batchDOMUpdates,
  measureExecutionTime,
  sleep,
  concurrencyLimit,
  PerformanceMonitor
} from './performance'

// Mock performance.now
const mockPerformanceNow = vi.fn()
Object.defineProperty(global, 'performance', {
  value: {
    now: mockPerformanceNow
  },
  writable: true
})

// Mock requestAnimationFrame
global.requestAnimationFrame = vi.fn((cb) => {
  setTimeout(() => cb(0), 0)
  return 0
})

describe('performance utilities', () => {
  beforeAll(() => {
    mockPerformanceNow.mockReturnValue(0)
  })

  beforeEach(() => {
    vi.clearAllMocks()
    mockPerformanceNow.mockReturnValue(0)
  })

  describe('debounce', () => {
    it('delays function execution', async () => {
      const fn = vi.fn()
      const debouncedFn = debounce(fn, 100)

      debouncedFn()
      expect(fn).not.toHaveBeenCalled()

      await sleep(50)
      expect(fn).not.toHaveBeenCalled()

      await sleep(60)
      expect(fn).toHaveBeenCalledTimes(1)
    })

    it('executes immediately when immediate is true', () => {
      const fn = vi.fn()
      const debouncedFn = debounce(fn, 100, true)

      debouncedFn()
      expect(fn).toHaveBeenCalledTimes(1)

      debouncedFn()
      expect(fn).toHaveBeenCalledTimes(2)
    })

    it('passes correct arguments to the function', () => {
      const fn = vi.fn()
      const debouncedFn = debounce(fn, 100)

      debouncedFn('arg1', 'arg2')
      debouncedFn('arg1', 'arg2')

      setTimeout(() => {
        expect(fn).toHaveBeenCalledWith('arg1', 'arg2')
      }, 110)
    })

    it('cancels previous timeout on repeated calls', async () => {
      const fn = vi.fn()
      const debouncedFn = debounce(fn, 100)

      debouncedFn()
      await sleep(50)
      debouncedFn()
      await sleep(60)

      expect(fn).toHaveBeenCalledTimes(1)
    })
  })

  describe('throttle', () => {
    it('limits function execution frequency', () => {
      const fn = vi.fn()
      const throttledFn = throttle(fn, 100)

      throttledFn()
      throttledFn()
      throttledFn()

      expect(fn).toHaveBeenCalledTimes(1)

      return sleep(100).then(() => {
        throttledFn()
        expect(fn).toHaveBeenCalledTimes(2)
      })
    })

    it('passes correct arguments to the function', () => {
      const fn = vi.fn()
      const throttledFn = throttle(fn, 100)

      throttledFn('arg1', 'arg2')

      expect(fn).toHaveBeenCalledWith('arg1', 'arg2')
    })

    it('maintains correct context (this)', () => {
      const context = { value: 'test' }
      const fn = vi.fn(function () {
        expect(this).toBe(context)
      })
      const throttledFn = throttle(fn, 100)

      throttledFn.call(context)
    })
  })

  describe('deepClone', () => {
    it('clones primitive values', () => {
      expect(deepClone(42)).toBe(42)
      expect(deepClone('string')).toBe('string')
      expect(deepClone(true)).toBe(true)
      expect(deepClone(null)).toBe(null)
      expect(deepClone(undefined)).toBe(undefined)
    })

    it('clones objects deeply', () => {
      const obj = {
        a: 1,
        b: {
          c: 2,
          d: {
            e: 3
          }
        }
      }

      const cloned = deepClone(obj)
      expect(cloned).toEqual(obj)
      expect(cloned).not.toBe(obj)
      expect(cloned.b).not.toBe(obj.b)
      expect(cloned.b.d).not.toBe(obj.b.d)
    })

    it('clones arrays deeply', () => {
      const arr = [1, [2, [3, 4]], { a: 5 }]

      const cloned = deepClone(arr)
      expect(cloned).toEqual(arr)
      expect(cloned).not.toBe(arr)
      expect(cloned[1]).not.toBe(arr[1])
      expect(cloned[1][1]).not.toBe(arr[1][1])
    })

    it('clones Date objects', () => {
      const date = new Date('2024-01-01')
      const cloned = deepClone(date)

      expect(cloned).toBeInstanceOf(Date)
      expect(cloned.getTime()).toBe(date.getTime())
      expect(cloned).not.toBe(date)
    })

    it('handles circular references', () => {
      const obj: any = { a: 1 }
      obj.self = obj

      const cloned = deepClone(obj)
      expect(cloned.a).toBe(1)
      expect(cloned.self).toBe(cloned)
    })
  })

  describe('memoize', () => {
    it('caches function results', () => {
      const fn = vi.fn((x: number) => x * 2)
      const memoizedFn = memoize(fn)

      expect(memoizedFn(2)).toBe(4)
      expect(fn).toHaveBeenCalledTimes(1)

      expect(memoizedFn(2)).toBe(4)
      expect(fn).toHaveBeenCalledTimes(1)
    })

    it('caches with different arguments', () => {
      const fn = vi.fn((x: number) => x * 2)
      const memoizedFn = memoize(fn)

      memoizedFn(2)
      memoizedFn(3)

      expect(fn).toHaveBeenCalledTimes(2)
    })

    it('uses custom key generator', () => {
      const fn = vi.fn((a: number, b: number) => a + b)
      const keyGen = (a: number, b: number) => `${a}-${b}`
      const memoizedFn = memoize(fn, keyGen)

      memoizedFn(1, 2)
      memoizedFn(1, 2)

      expect(fn).toHaveBeenCalledTimes(1)

      memoizedFn(2, 1)
      expect(fn).toHaveBeenCalledTimes(2)
    })

    it('handles undefined and null arguments', () => {
      const fn = vi.fn(() => 'result')
      const memoizedFn = memoize(fn)

      memoizedFn(undefined)
      memoizedFn(null)
      memoizedFn(undefined)

      expect(fn).toHaveBeenCalledTimes(2)
    })
  })

  describe('batchDOMUpdates', () => {
    it('executes all updates in requestAnimationFrame', async () => {
      const update1 = vi.fn()
      const update2 = vi.fn()
      const updates = [update1, update2]

      batchDOMUpdates(updates)

      await sleep(0)

      expect(update1).toHaveBeenCalled()
      expect(update2).toHaveBeenCalled()
    })

    it('executes updates in correct order', async () => {
      const order: number[] = []
      const update1 = () => order.push(1)
      const update2 = () => order.push(2)
      const updates = [update1, update2]

      batchDOMUpdates(updates)

      await sleep(0)

      expect(order).toEqual([1, 2])
    })
  })

  describe('measureExecutionTime', () => {
    it('measures function execution time', () => {
      const fn = vi.fn(() => {
        mockPerformanceNow.mockReturnValue(100)
        return 'result'
      })

      const measuredFn = measureExecutionTime(fn)
      const result = measuredFn()

      expect(result).toBe('result')
      expect((measuredFn as any).executionTime).toBe(100)
    })

    it('measures async function execution time', async () => {
      const fn = async () => {
        mockPerformanceNow.mockReturnValue(100)
        return 'result'
      }

      const measuredFn = measureExecutionTime(fn)
      const result = await measuredFn()

      expect(result).toBe('result')
      expect((measuredFn as any).executionTime).toBe(100)
    })
  })

  describe('sleep', () => {
    it('waits for specified time', async () => {
      const start = Date.now()
      await sleep(100)
      const elapsed = Date.now() - start

      expect(elapsed).toBeGreaterThanOrEqual(90)
    })
  })

  describe('concurrencyLimit', () => {
    it('limits concurrency', async () => {
      let running = 0
      let maxRunning = 0
      const tasks = Array.from({ length: 10 }, () => async () => {
        running++
        maxRunning = Math.max(maxRunning, running)
        await sleep(10)
        running--
        return 'done'
      })

      const results = await concurrencyLimit(tasks, 3)

      expect(maxRunning).toBeLessThanOrEqual(3)
      expect(results).toHaveLength(10)
    })

    it('handles limit larger than tasks', async () => {
      const tasks = [
        async () => 'result1',
        async () => 'result2'
      ]

      const results = await concurrencyLimit(tasks, 5)

      expect(results).toEqual(['result1', 'result2'])
    })

    it('handles empty tasks array', async () => {
      const results = await concurrencyLimit([], 3)

      expect(results).toEqual([])
    })
  })

  describe('PerformanceMonitor', () => {
    let monitor: PerformanceMonitor

    beforeEach(() => {
      monitor = new PerformanceMonitor()
    })

    it('starts and ends measurements', () => {
      mockPerformanceNow.mockReturnValue(0)
      monitor.start('test')

      mockPerformanceNow.mockReturnValue(100)
      const duration = monitor.end('test')

      expect(duration).toBe(100)
    })

    it('measures async function execution', async () => {
      mockPerformanceNow.mockReturnValue(0)
      const result = await monitor.measure('async-test', async () => {
        mockPerformanceNow.mockReturnValue(50)
        return 'async-result'
      })

      expect(result).toBe('async-result')
    })

    it('warns when ending non-existent measurement', () => {
      const consoleSpy = vi.spyOn(console, 'warn').mockImplementation(() => {})
      const duration = monitor.end('non-existent')

      expect(duration).toBe(0)
      expect(consoleSpy).toHaveBeenCalled()

      consoleSpy.mockRestore()
    })

    it('cleans up measurement marks', () => {
      monitor.start('test')
      monitor.end('test')

      const duration = monitor.end('test')
      expect(duration).toBe(0)
    })

    it('handles errors in measured function', async () => {
      const error = new Error('test error')
      mockPerformanceNow.mockReturnValue(0)

      await expect(
        monitor.measure('error-test', async () => {
          mockPerformanceNow.mockReturnValue(50)
          throw error
        })
      ).rejects.toThrow('test error')

      // Ensure mark is cleaned up even on error
      const duration = monitor.end('error-test')
      expect(duration).toBe(0)
    })
  })
})
