import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.mount('#app')

console.log(`
╔══════════════════════════════════════════════════════════════╗
║                    TechInsight AI Platform                   ║
║                                                              ║
║  🚀 Frontend started successfully!                           ║
║                                                              ║
║  🌐 Frontend URL: http://localhost:3000                      ║
║  🔗 Backend API: http://localhost:8080/api                   ║
╚══════════════════════════════════════════════════════════════╝
`)
