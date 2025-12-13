import { defineStore } from 'pinia'
import { ref } from 'vue'
import { systemApi } from '@/api'
import type {
  SystemStatus,
  CacheStats,
  TokenStats,
  SchedulerStatus,
  SystemMetrics,
  HealthCheck,
  EnvInfo
} from '@/api/types'

// 系统状态管理
export const useSystemStore = defineStore('system', () => {
  // 状态
  const systemStatus = ref<SystemStatus | null>(null)
  const cacheStats = ref<CacheStats | null>(null)
  const tokenStats = ref<TokenStats | null>(null)
  const schedulerStatus = ref<SchedulerStatus | null>(null)
  const systemMetrics = ref<SystemMetrics | null>(null)
  const healthCheck = ref<HealthCheck | null>(null)
  const envInfo = ref<EnvInfo | null>(null)
  const loading = ref(false)

  // 获取系统状态
  const fetchSystemStatus = async () => {
    loading.value = true
    try {
      const response = await systemApi.getSystemStatus()
      if (response.data) {
        systemStatus.value = response.data
      }
    } catch (error) {
      console.error('获取系统状态失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取缓存统计
  const fetchCacheStats = async () => {
    try {
      const response = await systemApi.getCacheStats()
      if (response.data) {
        cacheStats.value = response.data
      }
    } catch (error) {
      console.error('获取缓存统计失败:', error)
      // 不抛出错误，使用默认值
      cacheStats.value = {
        hitRate: 0,
        totalRequests: 0,
        hits: 0,
        misses: 0,
        keys: 0
      }
    }
  }

  // 获取 Token 统计
  const fetchTokenStats = async () => {
    try {
      const response = await systemApi.getTokenStats()
      if (response.data) {
        tokenStats.value = response.data
      }
    } catch (error) {
      console.error('获取Token统计失败:', error)
      // 不抛出错误，使用默认值
      tokenStats.value = {
        todayUsage: 0,
        todayCost: 0,
        monthUsage: 0,
        monthCost: 0,
        averageCost: 0
      }
    }
  }

  // 获取调度器状态
  const fetchSchedulerStatus = async () => {
    try {
      const response = await systemApi.getSchedulerStatus()
      if (response.data) {
        schedulerStatus.value = response.data
      }
    } catch (error) {
      console.error('获取调度器状态失败:', error)
      // 不抛出错误，使用默认值
      schedulerStatus.value = {
        enabled: false,
        running: false,
        tasks: []
      }
    }
  }

  // 获取系统指标
  const fetchSystemMetrics = async () => {
    try {
      const response = await systemApi.getSystemMetrics()
      if (response.data) {
        systemMetrics.value = response.data
      }
    } catch (error) {
      console.error('获取系统指标失败:', error)
      // 不抛出错误，使用默认值
      systemMetrics.value = {
        cpu: 0,
        memory: 0,
        disk: 0,
        threads: 0,
        gc: {
          young: 0,
          old: 0
        }
      }
    }
  }

  // 健康检查
  const fetchHealthCheck = async () => {
    try {
      const response = await systemApi.getHealthCheck()
      if (response.data) {
        healthCheck.value = response.data
      }
    } catch (error) {
      console.error('健康检查失败:', error)
      // 不抛出错误，使用默认值
      healthCheck.value = {
        status: 'DOWN',
        checks: {
          database: false,
          redis: false,
          openai: false
        }
      }
    }
  }

  // 获取环境信息
  const fetchEnvInfo = async () => {
    try {
      const response = await systemApi.getEnvInfo()
      if (response.data) {
        envInfo.value = response.data
      }
    } catch (error) {
      console.error('获取环境信息失败:', error)
      // 不抛出错误，使用默认值
      envInfo.value = {
        javaVersion: 'Unknown',
        osName: 'Unknown',
        osVersion: 'Unknown',
        activeProfiles: [],
        buildTime: ''
      }
    }
  }

  // 清空缓存
  const clearCache = async () => {
    loading.value = true
    try {
      await systemApi.clearCache()
      // 清空成功后刷新缓存统计
      await fetchCacheStats()
    } catch (error) {
      console.error('清空缓存失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 重启系统
  const restartSystem = async () => {
    loading.value = true
    try {
      await systemApi.restartSystem()
    } catch (error) {
      console.error('重启系统失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取系统日志
  const fetchSystemLogs = async (params?: { level?: string; lines?: number }) => {
    try {
      const response = await systemApi.getSystemLogs(params)
      return response.data || []
    } catch (error) {
      console.error('获取系统日志失败:', error)
      return []
    }
  }

  // 导出系统数据
  const exportSystemData = async (format: 'json' | 'csv' | 'excel') => {
    try {
      const blob = await systemApi.exportSystemData(format)
      return blob
    } catch (error) {
      console.error('导出系统数据失败:', error)
      throw error
    }
  }

  // 清理所有数据
  const clearAllData = () => {
    systemStatus.value = null
    cacheStats.value = null
    tokenStats.value = null
    schedulerStatus.value = null
    systemMetrics.value = null
    healthCheck.value = null
    envInfo.value = null
  }

  return {
    // 状态
    systemStatus,
    cacheStats,
    tokenStats,
    schedulerStatus,
    systemMetrics,
    healthCheck,
    envInfo,
    loading,

    // 方法
    fetchSystemStatus,
    fetchCacheStats,
    fetchTokenStats,
    fetchSchedulerStatus,
    fetchSystemMetrics,
    fetchHealthCheck,
    fetchEnvInfo,
    clearCache,
    restartSystem,
    fetchSystemLogs,
    exportSystemData,
    clearAllData
  }
})
