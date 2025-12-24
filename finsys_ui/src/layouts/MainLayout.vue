<template>
  <div class="main-layout">
    <el-container>
      <!-- Sidebar -->
      <el-aside :width="sidebarWidth">
        <div class="sidebar-header">
          <el-icon :size="24" color="#409eff">
            <DocumentCopy />
          </el-icon>
          <span v-if="!isCollapse" class="logo-text">轻云账本</span>
        </div>
        
        <el-scrollbar class="sidebar-menu">
          <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            :collapse-transition="false"
            router
          >
            <template v-for="route in menuRoutes" :key="route.path">
              <el-sub-menu v-if="route.children && route.children.length > 0" :index="route.path">
                <template #title>
                  <el-icon v-if="route.meta?.icon">
                    <component :is="route.meta.icon" />
                  </el-icon>
                  <span>{{ route.meta?.title }}</span>
                </template>
                <el-menu-item
                  v-for="child in route.children"
                  :key="child.path"
                  :index="`/${route.path}/${child.path}`"
                >
                  <el-icon v-if="child.meta?.icon">
                    <component :is="child.meta.icon" />
                  </el-icon>
                  <span>{{ child.meta?.title }}</span>
                </el-menu-item>
              </el-sub-menu>
              
              <el-menu-item v-else :index="`/${route.path}`">
                <el-icon v-if="route.meta?.icon">
                  <component :is="route.meta.icon" />
                </el-icon>
                <span>{{ route.meta?.title }}</span>
              </el-menu-item>
            </template>
          </el-menu>
        </el-scrollbar>
        
        <div class="sidebar-footer">
          <el-button
            text
            :icon="isCollapse ? 'Expand' : 'Fold'"
            @click="toggleCollapse"
          >
            {{ isCollapse ? '' : '收起菜单' }}
          </el-button>
        </div>
      </el-aside>
      
      <!-- Main content -->
      <el-container>
        <!-- Header -->
        <el-header class="main-header">
          <div class="header-left">
            <el-select v-model="userStore.currentCompany" style="width: 200px">
              <el-option label="示例企业有限公司" value="示例企业有限公司" />
            </el-select>
            
            <el-select v-model="userStore.currentPeriod" style="width: 150px; margin-left: 12px">
              <el-option label="2025年12月" value="2025年12月" />
              <el-option label="2025年11月" value="2025年11月" />
              <el-option label="2025年10月" value="2025年10月" />
            </el-select>
          </div>
          
          <div class="header-center">
            <el-input
              placeholder="搜索单据、客户、供应商、科目..."
              prefix-icon="Search"
              style="width: 400px"
            />
          </div>
          
          <div class="header-right">
            <el-badge :value="3" class="header-icon">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
            
            <el-dropdown>
              <div class="user-info">
                <el-avatar :size="32" style="background-color: #409eff">
                  {{ userStore.userInfo?.name?.substring(0, 1) || '张' }}
                </el-avatar>
                <span class="user-name">{{ userStore.userInfo?.name || '张会计' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item icon="User">个人信息</el-dropdown-item>
                  <el-dropdown-item icon="Setting">系统设置</el-dropdown-item>
                  <el-dropdown-item divided icon="SwitchButton" @click="handleLogout">
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- Content -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const sidebarWidth = computed(() => (isCollapse.value ? '64px' : '240px'))

const activeMenu = computed(() => route.path)

const menuRoutes = computed(() => {
  const routes = router.getRoutes()
  const mainRoute = routes.find(r => r.path === '/')
  const allRoutes = mainRoute?.children?.filter(r => r.meta?.title) || []
  
  // 过滤掉标记为 hidden 的路由
  const filteredRoutes = allRoutes.map(route => {
    if (route.children && route.children.length > 0) {
      // 过滤子路由中 hidden 的项
      return {
        ...route,
        children: route.children.filter(child => !child.meta?.hidden)
      }
    }
    return route
  }).filter(route => !route.meta?.hidden) // 过滤顶级路由中 hidden 的项
  
  // 根据用户角色过滤菜单
  const userRole = userStore.userInfo?.role
  if (!userRole) {
    return filteredRoutes
  }
  
  // ACCOUNTANT 和 MANAGER 可以看到所有菜单
  if (userRole === 'ACCOUNTANT' || userRole === 'MANAGER') {
    return filteredRoutes
  }
  
  // SALES 只能看到应收模块、仪表盘、报表
  if (userRole === 'SALES') {
    return filteredRoutes.filter(route => {
      return route.path === 'dashboard' || 
             route.path === 'ar' || 
             route.path === 'reports'
    })
  }
  
  // PURCHASE 只能看到应付模块、仪表盘、报表
  if (userRole === 'PURCHASE') {
    return filteredRoutes.filter(route => {
      return route.path === 'dashboard' || 
             route.path === 'ap' || 
             route.path === 'reports'
    })
  }
  
  return filteredRoutes
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  userStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.main-layout {
  width: 100%;
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background: #001529;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 60px;
  padding: 0 20px;
  color: white;
  
  .logo-text {
    margin-left: 12px;
    font-size: 18px;
    font-weight: 600;
  }
}

.sidebar-menu {
  flex: 1;
  
  .el-menu {
    border: none;
    background: #001529;
  }
  
  // 子菜单容器背景色 - 与侧边栏同色系但稍浅
  :deep(.el-menu--inline) {
    background: #000c17 !important;
  }
  
  // 子菜单项样式
  :deep(.el-sub-menu .el-menu-item) {
    color: rgba(255, 255, 255, 0.65);
    background: transparent;
    
    &:hover {
      color: white;
      background: rgba(255, 255, 255, 0.08) !important;
    }
    
    &.is-active {
      color: white;
      background: #1890ff !important;
    }
  }
  
  // 一级菜单项和子菜单标题
  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    color: rgba(255, 255, 255, 0.65);
    
    &:hover {
      color: white;
      background: rgba(255, 255, 255, 0.08);
    }
  }
  
  // 一级菜单项激活状态
  :deep(.el-menu-item.is-active) {
    color: white;
    background: #1890ff !important;
  }
  
  // 子菜单标题激活/展开状态
  :deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
    color: white;
  }
  
  // 子菜单项选中时的父级标题样式
  :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
    color: white;
  }
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  
  .el-button {
    width: 100%;
    color: rgba(255, 255, 255, 0.65);
    
    &:hover {
      color: white;
    }
  }
}

.main-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.header-left,
.header-center,
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  cursor: pointer;
  padding: 8px;
  
  &:hover {
    background: #f5f5f5;
    border-radius: 4px;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 4px;
  
  &:hover {
    background: #f5f5f5;
  }
  
  .user-name {
    font-size: 14px;
  }
}

.main-content {
  background: #f0f2f5;
  padding: 24px;
  overflow: auto;
}
</style>