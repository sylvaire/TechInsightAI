<template>
  <div v-if="enabled" class="performance-monitor">
    <div class="performance-monitor__panel">
      <div class="performance-monitor__header">
        <span>性能监控</span>
        <el-button text @click="toggle">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
      <div class="performance-monitor__content">
        <div class="metric">
          <span class="metric__label">FPS:</span>
          <span class="metric__value" :class="fpsClass">{{ fps }}</span>
        </div>
        <div class="metric">
          <span class="metric__label">内存:</span>
          <span class="metric__value">{{ memoryUsage }}</span>
        </div>
        <div class="metric">
          <span class="metric__label">渲染时间:</span>
          <span class="metric__value">{{ renderTime }}ms</span>
        </div>
        <div class="metric">
          <span class="metric__label">组件数:</span>
          <span class="metric__value">{{ componentCount }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { Close } from '@element-plus/icons-vue'

interface Props {
  enabled?: boolean
  sampleRate?: number
}

const props = withDefaults(defineProps<Props>(), {
  enabled: false,
  sampleRate: 10 // 每10帧采样一次
})

const emit = defineEmits<{
  update: [metrics: PerformanceMetrics]
}>()

interface PerformanceMetrics {
  fps: number
  memoryUsage: string
  renderTime: number
  componentCount: number
}

const fps = ref(0)
const memoryUsage = ref('N/A')
const renderTime = ref(0)
const componentCount = ref(0)

const enabled = ref(props.enabled)

const fpsClass = computed(() => {
  if (fps.value >= 55) return 'good'
  if (fps.value >= 30) return 'warning'
  return 'danger'
})

let frameCount = 0
let lastTime = performance.now()
let renderStartTime = 0
let animationFrame: number | null = null

const updateMetrics = () => {
  frameCount++
  const currentTime = performance.now()
  const delta = currentTime - lastTime

  // 计算 FPS
  if (frameCount % props.sampleRate === 0) {
    const currentFps = Math.round((1000 / (delta / props.sampleRate)) * 10) / 10
    fps.value = currentFps

    // 获取内存使用情况
    if ('memory' in performance) {
      const memory = (performance as any).memory
      const used = Math.round(memory.usedJSHeapSize / 1024 / 1024)
      memoryUsage.value = `${used}MB`
    }

    emit('update', {
      fps: currentFps,
      memoryUsage: memoryUsage.value,
      renderTime: renderTime.value,
      componentCount: componentCount.value
    })
  }

  lastTime = currentTime
  animationFrame = requestAnimationFrame(updateMetrics)
}

const toggle = () => {
  enabled.value = !enabled.value
  if (enabled.value) {
    startMonitoring()
  } else {
    stopMonitoring()
  }
}

const startMonitoring = () => {
  frameCount = 0
  lastTime = performance.now()
  animationFrame = requestAnimationFrame(updateMetrics)
}

const stopMonitoring = () => {
  if (animationFrame) {
    cancelAnimationFrame(animationFrame)
    animationFrame = null
  }
}

onMounted(() => {
  if (enabled.value) {
    startMonitoring()
  }

  // 监听 Vue 性能事件
  if (import.meta.env.DEV) {
    // 开发环境下启用详细监控
    window.addEventListener('vue:performance', (e: any) => {
      renderTime.value = e.detail.renderTime || 0
      componentCount.value = e.detail.componentCount || 0
    })
  }
})

onUnmounted(() => {
  stopMonitoring()
})
</script>

<style scoped>
.performance-monitor {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 9999;
  font-family: monospace;
  font-size: 12px;
}

.performance-monitor__panel {
  background: rgba(0, 0, 0, 0.8);
  color: #fff;
  padding: 12px;
  border-radius: 4px;
  min-width: 200px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.performance-monitor__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  padding-bottom: 4px;
}

.performance-monitor__content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.metric {
  display: flex;
  justify-content: space-between;
}

.metric__label {
  color: #aaa;
}

.metric__value {
  font-weight: bold;
}

.metric__value.good {
  color: #67c23a;
}

.metric__value.warning {
  color: #e6a23c;
}

.metric__value.danger {
  color: #f56c6c;
}
</style>
