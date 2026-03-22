import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import '@/styles/index.scss'

import App from './App.vue'
import router from './router'
import { setupAxios } from '@/utils/axios'
import { setupDirectives } from '@/utils/directives'
import { setupFilters } from '@/utils/filters'
import { setupComponents } from '@/utils/components'

// 创建应用实例
const app = createApp(App)

// 配置Pinia
const pinia = createPinia()
app.use(pinia)

// 配置路由
app.use(router)

// 配置Element Plus
app.use(ElementPlus)

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 配置Axios
setupAxios(app)

// 配置自定义指令
setupDirectives(app)

// 配置过滤器
setupFilters(app)

// 配置全局组件
setupComponents(app)

// 错误处理
app.config.errorHandler = (err, instance, info) => {
  console.error('Vue错误:', err)
  console.error('组件实例:', instance)
  console.error('错误信息:', info)
  
  // 可以在这里添加错误上报逻辑
  // 例如：Sentry.captureException(err)
}

// 警告处理
app.config.warnHandler = (msg, instance, trace) => {
  console.warn('Vue警告:', msg)
  console.warn('组件实例:', instance)
  console.warn('堆栈跟踪:', trace)
}

// 性能监控
if (process.env.NODE_ENV === 'development') {
  app.config.performance = true
}

// 挂载应用
app.mount('#app')

// 开发环境日志
if (process.env.NODE_ENV === 'development') {
  console.log('应用启动成功')
  console.log('环境:', process.env.NODE_ENV)
  console.log('API地址:', import.meta.env.VITE_API_BASE_URL)
  console.log('WebSocket地址:', import.meta.env.VITE_WS_BASE_URL)
}

// 全局错误捕获
window.addEventListener('unhandledrejection', (event) => {
  console.error('未处理的Promise拒绝:', event.reason)
  event.preventDefault()
})

window.addEventListener('error', (event) => {
  console.error('全局错误:', event.error)
  event.preventDefault()
})