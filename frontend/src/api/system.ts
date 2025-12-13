import apiClient from './client'
import type {
  ApiResponse,
  SystemStatus,
  CacheStats,
  TokenStats,
  SchedulerStatus,
  SystemMetrics,
  HealthCheck,
  EnvInfo
} from './types'

// 系统 API
export const systemApi = {
  /**
   * 获取系统状态
   */
  getSystemStatus(): Promise<ApiResponse<SystemStatus>> {
    return apiClient.get('/system/status')
  },

  /**
   * 获取缓存统计
   */
  getCacheStats(): Promise<ApiResponse<CacheStats>> {
    return apiClient.get('/system/cache')
  },

  /**
   * 获取 Token 统计
   */
  getTokenStats(): Promise<ApiResponse<TokenStats>> {
    return apiClient.get('/system/tokens')
  },

  /**
   * 获取调度器状态
   */
  getSchedulerStatus(): Promise<ApiResponse<SchedulerStatus>> {
    return apiClient.get('/system/scheduler')
  },

  /**
   * 清空缓存
   */
  clearCache(): Promise<ApiResponse<void>> {
    return apiClient.post('/system/cache/clear')
  },

  /**
   * 获取系统指标
   */
  getSystemMetrics(): Promise<ApiResponse<SystemMetrics>> {
    return apiClient.get('/system/metrics')
  },

  /**
   * 健康检查
   */
  getHealthCheck(): Promise<ApiResponse<HealthCheck>> {
    return apiClient.get('/system/health')
  },

  /**
   * 获取环境信息
   */
  getEnvInfo(): Promise<ApiResponse<EnvInfo>> {
    return apiClient.get('/system/env')
  },

  /**
   * 重启系统（谨慎使用）
   */
  restartSystem(): Promise<ApiResponse<void>> {
    return apiClient.post('/system/restart')
  },

  /**
   * 获取系统日志
   */
  getSystemLogs(params?: { level?: string; lines?: number }): Promise<ApiResponse<string[]>> {
    return apiClient.get('/system/logs', { params })
  },

  /**
   * 导出系统数据
   */
  exportSystemData(format: 'json' | 'csv' | 'excel'): Promise<Blob> {
    return apiClient.get(`/system/export?format=${format}`, {
      responseType: 'blob'
    })
  }
}

export default systemApi
