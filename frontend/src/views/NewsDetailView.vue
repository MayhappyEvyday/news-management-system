<template>
  <div class="news-detail">
    <el-header class="header">
      <div class="header-content">
        <h1>新闻管理系统</h1>
        <div class="header-right">
          <el-button @click="$router.push('/')">返回首页</el-button>
          <el-button @click="$router.push(`/category/${news?.category}`)">返回栏目</el-button>
          <el-button v-if="!isLoggedIn" @click="$router.push('/login')">登录</el-button>
          <template v-else>
            <span>{{ user.userName }}</span>
            <el-button type="primary" @click="goToManage">工作台</el-button>
          </template>
        </div>
      </div>
    </el-header>
    
    <el-main>
      <el-card v-if="news">
        <template #header>
          <h2>{{ news.title }}</h2>
          <div class="news-meta">
            <span>栏目：{{ news.category }}</span>
            <span>发布人：{{ news.publisherName }}</span>
            <span>发布时间：{{ formatDate(news.publishTime) }}</span>
            <span>浏览次数：{{ news.viewCount }}</span>
          </div>
        </template>

      <div v-if="news.image" class="news-image">
        <img :src="getImageUrl(news.image)" alt="新闻图片" />
        <div class="image-actions">
          <el-button size="small" type="primary" @click="downloadImage(news.image)">
            <el-icon><Download /></el-icon>
            下载图片
          </el-button>
        </div>
      </div>

      <div class="news-content" v-html="news.content"></div>

      <div v-if="hasAttachment" class="news-attachment">
        <div class="attachment-info">
          <el-icon class="attachment-icon"><Document /></el-icon>
          <span class="attachment-label">附件：</span>
          <span class="attachment-name">{{ getAttachmentName(news.attachment) }}</span>
        </div>
        <el-button type="primary" @click="downloadFile(news.attachment)">
          <el-icon><Download /></el-icon>
          下载附件
        </el-button>
      </div>
    </el-card>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNewsDetail } from '../api/index'
import { useUserStore } from '../stores/userStore'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const news = ref(null)

const user = computed(() => userStore.user)
const isLoggedIn = computed(() => !!userStore.token)

// 检查是否有附件
const hasAttachment = computed(() => {
  if (!news.value || !news.value.attachment) {
    return false
  }
  const attachment = news.value.attachment
  return typeof attachment === 'string' && attachment.trim().length > 0
})

// 构建预览URL
const getPreviewUrl = (fileUrl) => {
  if (!fileUrl) return ''
  if (fileUrl.startsWith('/uploads/')) {
    return `/api/upload/preview${fileUrl}`
  } else if (fileUrl.startsWith('http://') || fileUrl.startsWith('https://')) {
    try {
      const urlObj = new URL(fileUrl)
      return `/api/upload/preview${urlObj.pathname}`
    } catch (e) {
      return ''
    }
  }
  return ''
}

// 构建下载URL
const getDownloadUrl = (fileUrl) => {
  if (!fileUrl) return ''
  if (fileUrl.startsWith('/uploads/')) {
    return `/api/upload/download${fileUrl}`
  } else if (fileUrl.startsWith('http://') || fileUrl.startsWith('https://')) {
    try {
      const urlObj = new URL(fileUrl)
      return `/api/upload/download${urlObj.pathname}`
    } catch (e) {
      return ''
    }
  }
  return ''
}

const goToManage = () => {
  if (user.value.role === 'admin') {
    router.push('/admin/statistics')
  } else {
    router.push('/reporter/news')
  }
}

const loadNews = async () => {
  try {
    const res = await getNewsDetail(route.params.id)
    if (res.code === 200) {
      news.value = res.data
      // 调试：检查附件数据
      if (news.value) {
        console.log('新闻附件数据:', news.value.attachment)
      }
    }
  } catch (error) {
    console.error('加载新闻失败', error)
  }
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

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

// 获取附件名称
const getAttachmentName = (attachmentUrl) => {
  if (!attachmentUrl) return '附件'
  const fileName = attachmentUrl.substring(attachmentUrl.lastIndexOf('/') + 1)
  return fileName || '附件'
}

// 下载图片
const downloadImage = (imageUrl) => {
  if (!imageUrl) {
    ElMessage.warning('图片地址不存在')
    return
  }
  
  const previewUrl = getPreviewUrl(imageUrl)
  const downloadUrl = getDownloadUrl(imageUrl)
  
  // 显示接口地址弹窗
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <p style="margin-bottom: 10px; font-weight: bold; color: #303133;">浏览器预览路径：</p>
      <div style="background: #f5f5f5; padding: 12px; border-radius: 4px; margin-bottom: 20px; word-break: break-all; border: 1px solid #e4e7ed;">
        <a href="${previewUrl}" target="_blank" style="color: #409eff; text-decoration: none; font-size: 14px; word-break: break-all; display: block;" onclick="event.stopPropagation();">
          ${previewUrl}
        </a>
        <p style="margin-top: 8px; color: #909399; font-size: 12px; margin: 0;">点击上方链接可在新窗口预览图片</p>
      </div>
      <p style="margin-bottom: 10px; font-weight: bold; color: #303133;">下载接口：</p>
      <div style="word-break: break-all; background: #f5f5f5; padding: 12px; border-radius: 4px; margin-bottom: 15px; border: 1px solid #e4e7ed; font-size: 14px;">
        ${downloadUrl}
      </div>
      <p style="margin-top: 15px; color: #909399; font-size: 12px; margin: 0;">点击"确定下载"按钮开始下载文件</p>
    </div>`,
    '图片预览与下载',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '确定下载',
      cancelButtonText: '取消',
      showCancelButton: true,
      width: '600px',
      beforeClose: (action, instance, done) => {
        if (action === 'confirm') {
          // 执行下载
          ElMessage.info('正在下载图片...')
          fetch(downloadUrl)
            .then(response => {
              if (!response.ok) {
                throw new Error('下载失败')
              }
              return response.blob()
            })
            .then(blob => {
              const url = window.URL.createObjectURL(blob)
              const link = document.createElement('a')
              link.href = url
              const filename = imageUrl.substring(imageUrl.lastIndexOf('/') + 1) || 'image.jpg'
              link.download = filename
              document.body.appendChild(link)
              link.click()
              document.body.removeChild(link)
              window.URL.revokeObjectURL(url)
              ElMessage.success('图片下载成功')
              done()
            })
            .catch(error => {
              console.error('下载失败:', error)
              ElMessage.error('图片下载失败，请稍后重试')
              done()
            })
        } else {
          done()
        }
      }
    }
  )
}

// 下载附件
const downloadFile = (fileUrl) => {
  if (!fileUrl) {
    ElMessage.warning('附件地址不存在')
    return
  }
  
  const previewUrl = getPreviewUrl(fileUrl)
  const downloadUrl = getDownloadUrl(fileUrl)
  
  // 显示接口地址弹窗
  ElMessageBox.alert(
    `<div style="text-align: left;">
      <p style="margin-bottom: 10px; font-weight: bold; color: #303133;">浏览器预览路径：</p>
      <div style="background: #f5f5f5; padding: 12px; border-radius: 4px; margin-bottom: 20px; word-break: break-all; border: 1px solid #e4e7ed;">
        <a href="${previewUrl}" target="_blank" style="color: #409eff; text-decoration: none; font-size: 14px; word-break: break-all; display: block;" onclick="event.stopPropagation();">
          ${previewUrl}
        </a>
        <p style="margin-top: 8px; color: #909399; font-size: 12px; margin: 0;">点击上方链接可在新窗口预览附件</p>
      </div>
      <p style="margin-bottom: 10px; font-weight: bold; color: #303133;">下载接口：</p>
      <div style="word-break: break-all; background: #f5f5f5; padding: 12px; border-radius: 4px; margin-bottom: 15px; border: 1px solid #e4e7ed; font-size: 14px;">
        ${downloadUrl}
      </div>
      <p style="margin-top: 15px; color: #909399; font-size: 12px; margin: 0;">点击"确定下载"按钮开始下载文件</p>
    </div>`,
    '附件预览与下载',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '确定下载',
      cancelButtonText: '取消',
      showCancelButton: true,
      width: '600px',
      beforeClose: (action, instance, done) => {
        if (action === 'confirm') {
          // 执行下载
          ElMessage.info('正在下载附件...')
          fetch(downloadUrl)
            .then(response => {
              if (!response.ok) {
                if (response.status === 404) {
                  throw new Error('附件文件不存在')
                }
                throw new Error('下载失败')
              }
              // 从响应头获取文件名
              const contentDisposition = response.headers.get('Content-Disposition')
              let filename = 'attachment'
              if (contentDisposition) {
                const filenameMatch = contentDisposition.match(/filename\*=UTF-8''(.+)/)
                if (filenameMatch) {
                  filename = decodeURIComponent(filenameMatch[1])
                } else {
                  const filenameMatch2 = contentDisposition.match(/filename="(.+)"/)
                  if (filenameMatch2) {
                    filename = filenameMatch2[1]
                  }
                }
              }
              if (filename === 'attachment') {
                filename = fileUrl.substring(fileUrl.lastIndexOf('/') + 1) || 'attachment'
              }
              return response.blob().then(blob => ({ blob, filename }))
            })
            .then(({ blob, filename }) => {
              const url = window.URL.createObjectURL(blob)
              const link = document.createElement('a')
              link.href = url
              link.download = filename
              document.body.appendChild(link)
              link.click()
              document.body.removeChild(link)
              window.URL.revokeObjectURL(url)
              ElMessage.success('附件下载成功')
              done()
            })
            .catch(error => {
              console.error('下载失败:', error)
              ElMessage.error(error.message || '附件下载失败，请稍后重试')
              done()
            })
        } else {
          done()
        }
      }
    }
  )
}

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.news-detail {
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

.el-main {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.news-meta {
  color: #999;
  font-size: 14px;
  margin-top: 10px;
}

.news-meta span {
  margin-right: 20px;
}

.news-image {
  margin: 20px 0;
  text-align: center;
}

.news-image img {
  max-width: 100%;
  border-radius: 4px;
  margin-bottom: 10px;
}

.image-actions {
  margin-top: 10px;
}

.news-content {
  margin: 20px 0;
  line-height: 1.8;
  color: #333;
}

.news-attachment {
  margin-top: 30px;
  padding: 20px;
  border-top: 1px solid #eee;
  background-color: #f9f9f9;
  border-radius: 4px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.attachment-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.attachment-icon {
  font-size: 20px;
  color: #409eff;
}

.attachment-label {
  font-weight: 500;
  color: #606266;
}

.attachment-name {
  color: #303133;
  word-break: break-all;
}
</style>

