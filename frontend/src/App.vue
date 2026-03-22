<template>
  <div id="app">
    <!-- 路由过渡动画 -->
    <router-view v-slot="{ Component, route }">
      <transition
        :name="route.meta.transition || 'fade'"
        mode="out-in"
        @before-enter="beforeEnter"
        @after-enter="afterEnter"
      >
        <component :is="Component" :key="route.fullPath" />
      </transition>
    </router-view>
    
    <!-- 全局加载指示器 -->
    <div v-if="loading" class="global-loading">
      <el-icon class="is-loading">
        <Loading />
      </el-icon>
      <span>加载中...</span>
    </div>
    
    <!-- 全局消息提示容器 -->
    <div id="global-message-container"></div>
    
    <!-- 全局对话框容器 -->
    <div id="global-dialog-container"></div>
    
    <!-- 回到顶部按钮 -->
    <el-backtop :right="20" :bottom="20" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { Loading } from '@element-plus/icons-vue'
import { setupWebSocket } from '@/utils/websocket'
import { setupErrorHandler } from '@/utils/error-handler'

const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

const loading = ref(false)

// 路由守卫
router.beforeEach((to, from, next) => {
  // 显示加载指示器
  loading.value = true
  
  // 页面标题
  document.title = to.meta.title 
    ? `${to.meta.title} - 股票投资网站` 
    : '股票投资网站'
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !userStore.isAuthenticated) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }
  
  // 检查用户权限
  if (to.meta.roles && !userStore.hasRole(to.meta.roles)) {
    next({ name: 'forbidden' })
    return
  }
  
  next()
})

router.afterEach(() => {
  // 隐藏加载指示器
  loading.value = false
  
  // 滚动到顶部
  window.scrollTo(0, 0)
})

// 路由过渡动画钩子
const beforeEnter = () => {
  // 动画开始前的逻辑
}

const afterEnter = () => {
  // 动画结束后的逻辑
}

// 初始化应用
const initApp = async () => {
  try {
    // 恢复用户登录状态
    await userStore.restoreLogin()
    
    // 初始化应用配置
    await appStore.initConfig()
    
    // 连接WebSocket
    if (userStore.isAuthenticated) {
      setupWebSocket()
    }
    
    // 设置错误处理器
    setupErrorHandler()
    
    console.log('应用初始化完成')
  } catch (error) {
    console.error('应用初始化失败:', error)
  }
}

// 监听窗口事件
const handleResize = () => {
  appStore.setWindowSize({
    width: window.innerWidth,
    height: window.innerHeight
  })
}

const handleOnline = () => {
  appStore.setOnlineStatus(true)
  console.log('网络已恢复')
}

const handleOffline = () => {
  appStore.setOnlineStatus(false)
  console.warn('网络已断开')
}

// 生命周期钩子
onMounted(() => {
  // 初始化应用
  initApp()
  
  // 添加事件监听
  window.addEventListener('resize', handleResize)
  window.addEventListener('online', handleOnline)
  window.addEventListener('offline', handleOffline)
  
  // 初始窗口大小
  handleResize()
})

onUnmounted(() => {
  // 移除事件监听
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('online', handleOnline)
  window.removeEventListener('offline', handleOffline)
})
</script>

<style lang="scss">
#app {
  min-height: 100vh;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: var(--el-text-color-primary);
  background-color: var(--el-bg-color-page);
}

// 全局加载指示器
.global-loading {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  
  .el-icon {
    font-size: 48px;
    color: var(--el-color-primary);
    margin-bottom: 16px;
    animation: rotate 1s linear infinite;
  }
  
  span {
    font-size: 16px;
    color: var(--el-text-color-regular);
  }
}

// 路由过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-left-enter-active,
.slide-left-leave-active,
.slide-right-enter-active,
.slide-right-leave-active {
  transition: all 0.3s ease;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

// 动画关键帧
@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideInUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .global-loading {
    .el-icon {
      font-size: 32px;
    }
    
    span {
      font-size: 14px;
    }
  }
}

// 打印样式
@media print {
  .no-print {
    display: none !important;
  }
  
  #app {
    background-color: white !important;
  }
}

// 暗色模式适配
@media (prefers-color-scheme: dark) {
  .global-loading {
    background-color: rgba(0, 0, 0, 0.8);
  }
}
</style>