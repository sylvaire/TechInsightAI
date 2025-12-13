<template>
  <div class="lazy-image" ref="imageWrapper">
    <img
      v-if="isVisible || !lazy"
      :src="currentSrc"
      :alt="alt"
      :class="['lazy-image__img', loaded ? 'loaded' : '']"
      @load="handleLoad"
      @error="handleError"
    />
    <div v-else class="lazy-image__placeholder">
      <el-icon :size="40" color="#ccc">
        <Picture />
      </el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Picture } from '@element-plus/icons-vue'

interface Props {
  src: string
  alt?: string
  placeholder?: string
  lazy?: boolean
  threshold?: number
}

const props = withDefaults(defineProps<Props>(), {
  alt: '',
  placeholder: '',
  lazy: true,
  threshold: 0
})

const emit = defineEmits<{
  load: []
  error: [error: Event]
}>()

const imageWrapper = ref<HTMLElement>()
const isVisible = ref(false)
const loaded = ref(false)
const error = ref(false)

const currentSrc = computed(() => {
  if (loaded.value || !props.lazy) {
    return props.src
  }
  return props.placeholder || ''
})

let observer: IntersectionObserver | null = null

const checkVisibility = () => {
  if (!imageWrapper.value || !props.lazy) {
    isVisible.value = true
    return
  }

  const rect = imageWrapper.value.getBoundingClientRect()
  const windowHeight = window.innerHeight

  // 元素在视口内或即将进入视口
  const isInViewport = rect.top < windowHeight && rect.bottom > 0

  if (isInViewport) {
    isVisible.value = true
    if (observer) {
      observer.disconnect()
      observer = null
    }
  }
}

const handleLoad = () => {
  loaded.value = true
  error.value = false
  emit('load')
}

const handleError = (e: Event) => {
  error.value = true
  loaded.value = false
  emit('error', e)
}

onMounted(() => {
  if (props.lazy && 'IntersectionObserver' in window) {
    observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            isVisible.value = true
            observer?.disconnect()
          }
        })
      },
      {
        threshold: props.threshold
      }
    )

    if (imageWrapper.value) {
      observer.observe(imageWrapper.value)
    }
  } else {
    // 不支持 IntersectionObserver，直接加载
    isVisible.value = true
  }

  // 监听滚动事件作为备选方案
  window.addEventListener('scroll', checkVisibility, { passive: true })
})

onUnmounted(() => {
  if (observer) {
    observer.disconnect()
  }
  window.removeEventListener('scroll', checkVisibility)
})
</script>

<style scoped>
.lazy-image {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.lazy-image__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.lazy-image__img.loaded {
  opacity: 1;
}

.lazy-image__placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
}
</style>
