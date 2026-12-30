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
        <el-menu-item index="/reporter/news">
          <el-icon><Document /></el-icon>
          <span>我的新闻</span>
        </el-menu-item>
        <el-menu-item index="/reporter/add">
          <el-icon><Plus /></el-icon>
          <span>发布新闻</span>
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
import { User } from '@element-plus/icons-vue'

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

