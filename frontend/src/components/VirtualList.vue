<template>
  <div
    ref="containerRef"
    class="virtual-list"
    :style="{ height: containerHeight + 'px' }"
    @scroll="handleScroll"
  >
    <div
      class="virtual-list__spacer"
      :style="{ height: totalHeight + 'px' }"
    />
    <div
      class="virtual-list__content"
      :style="{ transform: `translateY(${offsetY}px)` }"
    >
      <div
        v-for="item in visibleItems"
        :key="getItemKey(item)"
        class="virtual-list__item"
        :style="{ height: itemHeight + 'px' }"
      >
        <slot :item="item" :index="visibleStart + $index" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'

interface Props {
  items: any[]
  itemHeight: number
  containerHeight: number
  overscan?: number
  getItemKey?: (item: any) => any
}

const props = withDefaults(defineProps<Props>(), {
  overscan: 5,
  getItemKey: (item: any) => item.id
})

const emit = defineEmits<{
  scroll: [scrollTop: number]
}>()

const containerRef = ref<HTMLElement>()
const scrollTop = ref(0)

const visibleStart = computed(() => {
  return Math.max(0, Math.floor(scrollTop.value / props.itemHeight) - props.overscan)
})

const visibleEnd = computed(() => {
  const visibleCount = Math.ceil(props.containerHeight / props.itemHeight)
  return Math.min(props.items.length, visibleStart.value + visibleCount + props.overscan * 2)
})

const visibleItems = computed(() => {
  return props.items.slice(visibleStart.value, visibleEnd.value)
})

const totalHeight = computed(() => props.items.length * props.itemHeight)

const offsetY = computed(() => visibleStart.value * props.itemHeight)

const handleScroll = (e: Event) => {
  const target = e.target as HTMLElement
  scrollTop.value = target.scrollTop
  emit('scroll', scrollTop.value)
}

onMounted(() => {
  // 初始化逻辑
})

onUnmounted(() => {
  // 清理逻辑
})
</script>

<style scoped>
.virtual-list {
  position: relative;
  overflow: auto;
  will-change: transform;
}

.virtual-list__spacer {
  width: 1px;
  opacity: 0;
}

.virtual-list__content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  will-change: transform;
}

.virtual-list__item {
  width: 100%;
  will-change: transform;
}
</style>
