<template>
  <el-container class="layout-container">
    <el-aside width="200px" class="sidebar">
      <div class="logo">新闻管理系统</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#e3f2fd"
        text-color="#333"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/" @click="goToHomepage">
          <el-icon><HomeFilled /></el-icon>
          <span>新闻首页</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/news">
          <el-icon><Document /></el-icon>
          <span>新闻管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/check">
          <el-icon><Check /></el-icon>
          <span>新闻审核</span>
        </el-menu-item>
        <el-menu-item index="/admin/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/admin/operationLog">
          <el-icon><DocumentCopy /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <el-avatar 
            :src="user.avatar ? getAvatarUrl(user.avatar) : ''" 
            :size="40"
            style="margin-right: 10px;"
          >
            <el-icon v-if="!user.avatar"><User /></el-icon>
          </el-avatar>
          <span>{{ user.userName }}</span>
          <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/userStore'
import { ElMessageBox } from 'element-plus'
import { User, HomeFilled, Document, Check, DataAnalysis, DocumentCopy } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const user = computed(() => userStore.user)
const activeMenu = computed(() => route.path)

// 获取头像URL
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  return `/api/upload/preview${avatar}`
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/')
  })
}

const goToHomepage = () => {
  router.push('/')
}

// 注册图标组件（如果需要）
const icons = {
  HomeFilled,
  User,
  Document,
  Check,
  DataAnalysis,
  DocumentCopy
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #e3f2fd;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #333;
  font-size: 18px;
  font-weight: bold;
  background-color: #e3f2fd;
}

.header {
  background-color: white;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>

