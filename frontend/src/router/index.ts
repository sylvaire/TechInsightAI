import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/DailyDigest.vue'),
        meta: {
          title: '今日概览'
        }
      },
      {
        path: 'category/:category',
        name: 'Category',
        component: () => import('@/views/CategoryView.vue'),
        meta: {
          title: '分类浏览'
        }
      },
      {
        path: 'article/:id',
        name: 'Article',
        component: () => import('@/views/ArticleDetail.vue'),
        meta: {
          title: '文章详情'
        }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/Search.vue'),
        meta: {
          title: '搜索'
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫，更新页面标题
router.beforeEach((to, from, next) => {
  if (to.meta?.title) {
    document.title = `${to.meta.title} - TechInsight AI`
  }
  next()
})

export default router
