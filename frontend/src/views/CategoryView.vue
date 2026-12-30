<template>
  <div class="category-view">
    <el-header class="header">
      <div class="header-content">
        <h1>新闻管理系统</h1>
        <div class="header-right">
          <el-button @click="$router.push('/')">返回首页</el-button>
          <el-button v-if="!isLoggedIn" @click="$router.push('/login')">登录</el-button>
          <template v-else>
            <span>{{ user.userName }}</span>
            <el-button type="primary" @click="goToManage">工作台</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main>
      <h2>{{ categoryName }}栏目</h2>
      <div class="news-list">
        <el-card 
          v-for="news in newsList" 
          :key="news.id"
          class="news-card"
          @click="viewDetail(news.id)"
        >
          <div class="news-item">
            <div class="news-image" v-if="news.image">
              <img :src="getImageUrl(news.image)" alt="新闻图片" />
            </div>
            <div class="news-content">
              <h3>{{ news.title }}</h3>
              <p class="news-meta">
                <span>{{ news.publisherName }}</span>
                <span>{{ formatDate(news.publishTime) }}</span>
                <span>浏览：{{ news.viewCount }}</span>
              </p>
              <p class="news-summary" v-html="getSummary(news.content)"></p>
            </div>
          </div>
        </el-card>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getPublishedNewsList } from '../api/index'
import { useUserStore } from '../stores/userStore'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const categoryName = computed(() => route.params.categoryName)
const newsList = ref([])

const user = computed(() => userStore.user)
const isLoggedIn = computed(() => !!userStore.token)

const goToManage = () => {
  if (user.value.role === 'admin') {
    router.push('/admin/statistics')
  } else {
    router.push('/reporter/news')
  }
}

const loadNews = async () => {
  try {
    const res = await getPublishedNewsList(categoryName.value)
    if (res.code === 200) {
      newsList.value = res.data
    }
  } catch (error) {
    console.error('加载新闻失败', error)
  }
}

const viewDetail = (id) => {
  router.push(`/news/${id}`)
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

const getSummary = (content) => {
  if (!content) return ''
  const text = content.replace(/<[^>]+>/g, '')
  return text.length > 100 ? text.substring(0, 100) + '...' : text
}

const getImageUrl = (url) => {
  if (!url) return ''
  // 如果是完整URL，直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  // 如果是相对路径（/uploads/...），需要转换为可访问的URL
  if (url.startsWith('/uploads/')) {
    // 开发环境：通过API预览接口访问
    // 生产环境：Nginx会代理/uploads/到后端，直接返回即可
    // 为了兼容开发和生产环境，统一使用预览接口
    return `/api/upload/preview${url}`
  }
  // 其他相对路径直接返回
  if (url.startsWith('/')) {
    return url
  }
  return url
}

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.category-view {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: white;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.news-list {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.news-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.news-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.news-item {
  display: flex;
  gap: 20px;
}

.news-image {
  width: 200px;
  height: 150px;
  flex-shrink: 0;
}

.news-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
}

.news-content {
  flex: 1;
}

.news-content h3 {
  margin: 0 0 10px 0;
  color: #333;
}

.news-meta {
  color: #999;
  font-size: 12px;
  margin: 10px 0;
}

.news-meta span {
  margin-right: 15px;
}

.news-summary {
  color: #666;
  line-height: 1.6;
  margin-top: 10px;
}
</style>

