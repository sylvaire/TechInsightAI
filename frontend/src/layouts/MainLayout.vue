<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon :size="24"><Connection /></el-icon>
          <span class="logo-text">TechInsight AI</span>
        </div>

        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          class="nav-menu"
        >
          <el-menu-item index="/">
            <el-icon><Calendar /></el-icon>
            <span>今日概览</span>
          </el-menu-item>

          <el-menu-item index="/category/AI">
            <el-icon><Cpu /></el-icon>
            <span>AI</span>
          </el-menu-item>

          <el-menu-item index="/category/自动驾驶">
            <el-icon><Van /></el-icon>
            <span>自动驾驶</span>
          </el-menu-item>

          <el-menu-item index="/category/嵌入式Linux">
            <el-icon><Monitor /></el-icon>
            <span>嵌入式Linux</span>
          </el-menu-item>

          <el-menu-item index="/search">
            <el-icon><Search /></el-icon>
            <span>搜索</span>
          </el-menu-item>
        </el-menu>

        <div class="header-actions">
          <el-button
            type="primary"
            :icon="Refresh"
            @click="triggerCrawl"
            :loading="crawlLoading"
            size="small"
          >
            触发采集
          </el-button>
        </div>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <el-main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>

    <!-- 底部 -->
    <el-footer class="footer">
      <div class="footer-content">
        <span>© 2024 TechInsight AI Platform. All rights reserved.</span>
        <el-divider direction="vertical" />
        <span>Powered by AI Agent</span>
      </div>
    </el-footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Connection,
  Calendar,
  Cpu,
  Van,
  Monitor,
  Search,
  Refresh
} from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
const crawlLoading = ref(false)

const triggerCrawl = async () => {
  try {
    await ElMessageBox.confirm(
      '确认手动触发数据采集？',
      '提示',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    crawlLoading.value = true
    // 这里调用采集 API
    await new Promise(resolve => setTimeout(resolve, 2000)) // 模拟 API 调用

    ElMessage.success('采集任务已触发')
  } catch {
    ElMessage.info('已取消')
  } finally {
    crawlLoading.value = false
  }
}
</script>

<style scoped>
.main-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 60px !important;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.logo-text {
  background: linear-gradient(45deg, #409eff, #66b1ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.nav-menu {
  flex: 1;
  margin-left: 40px;
  border-bottom: none;
}

.nav-menu .el-menu-item {
  height: 60px;
  line-height: 60px;
  padding: 0 20px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e4e7ed;
  padding: 20px;
  text-align: center;
  color: #606266;
  font-size: 14px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    padding: 0 10px;
  }

  .nav-menu .el-menu-item {
    padding: 0 12px;
  }

  .nav-menu .el-menu-item span {
    display: none;
  }

  .main-content {
    padding: 10px;
  }
}
</style>
