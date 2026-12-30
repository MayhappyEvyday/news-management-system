<template>
  <div class="edit-news">
    <el-card>
      <template #header>
        <span>编辑新闻</span>
      </template>

      <el-form :model="newsForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="新闻标题" prop="title">
          <el-input v-model="newsForm.title" placeholder="请输入新闻标题" />
        </el-form-item>

        <el-form-item label="新闻栏目" prop="category">
          <el-select v-model="newsForm.category" placeholder="请选择栏目">
            <el-option label="科技" value="科技" />
            <el-option label="教育" value="教育" />
            <el-option label="体育" value="体育" />
            <el-option label="娱乐" value="娱乐" />
            <el-option label="财经" value="财经" />
          </el-select>
        </el-form-item>

        <el-form-item label="新闻图片">
          <el-upload
            class="upload-demo"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleImageSuccess"
            :before-upload="beforeUpload"
            :show-file-list="false"
          >
            <el-button type="primary">上传图片</el-button>
          </el-upload>
          <div v-if="newsForm.image" class="image-preview">
            <img :src="getImageUrl(newsForm.image)" alt="预览" />
            <el-button type="danger" size="small" @click="removeImage" style="margin-top: 10px;">删除图片</el-button>
          </div>
        </el-form-item>

        <el-form-item label="新闻正文" prop="content">
          <div class="editor-wrapper">
            <div ref="editorRef" class="quill-editor"></div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="saveNews">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import Quill from 'quill'
import 'quill/dist/quill.snow.css'
import { getNewsDetail, updateNews, uploadImage } from '../api/index'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const editorRef = ref(null)
let quill = null

const newsForm = reactive({
  id: null,
  title: '',
  category: '',
  content: '',
  image: ''
})

const rules = {
  title: [{ required: true, message: '请输入新闻标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择新闻栏目', trigger: 'change' }],
  content: [{ required: true, message: '请输入新闻正文', trigger: 'blur' }]
}

const uploadUrl = '/api/upload/image'
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

onMounted(async () => {
  // 等待DOM完全加载后再初始化富文本编辑器
  setTimeout(() => {
    nextTick(async () => {
      if (editorRef.value && !quill) {
        try {
          quill = new Quill(editorRef.value, {
            theme: 'snow',
            placeholder: '请输入新闻正文...',
            modules: {
              toolbar: [
                [{ 'header': [1, 2, 3, false] }],
                ['bold', 'italic', 'underline', 'strike'],
                [{ 'list': 'ordered'}, { 'list': 'bullet' }],
                [{ 'color': [] }, { 'background': [] }],
                ['link', 'image'],
                ['clean']
              ]
            }
          })
          
          // 加载新闻数据
          await loadNews()
        } catch (error) {
          console.error('富文本编辑器初始化失败:', error)
          ElMessage.error('富文本编辑器初始化失败')
        }
      }
    })
  }, 100)
})

onBeforeUnmount(() => {
  if (quill) {
    quill = null
  }
})

const loadNews = async () => {
  try {
    const res = await getNewsDetail(route.params.id)
    if (res.code === 200) {
      Object.assign(newsForm, res.data)
      if (quill && newsForm.content) {
        quill.root.innerHTML = newsForm.content
      }
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  }
}

const handleImageSuccess = (response) => {
  if (response.code === 200) {
    newsForm.image = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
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

const removeImage = () => {
  newsForm.image = ''
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

const saveNews = async () => {
  if (!formRef.value) return
  
  if (!quill) {
    ElMessage.error('富文本编辑器未初始化，请稍候再试')
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    // 获取富文本内容
    newsForm.content = quill.root.innerHTML
    
    // 验证内容不为空
    const text = quill.getText().trim()
    if (!text || text.length === 0) {
      ElMessage.error('请输入新闻正文')
      return
    }
    
    try {
      const res = await updateNews(newsForm)
      if (res.code === 200) {
        ElMessage.success('保存成功')
        router.back()
      }
    } catch (error) {
      ElMessage.error(error.message || '保存失败')
    }
  })
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.edit-news {
  padding: 20px;
}

.image-preview {
  margin-top: 10px;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #f5f7fa;
}

.image-preview img {
  max-width: 100%;
  max-height: 300px;
  display: block;
  border-radius: 4px;
}

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.quill-editor {
  min-height: 400px;
}

/* 确保Quill样式正确显示 */
:deep(.ql-container) {
  min-height: 350px;
  font-size: 14px;
}

:deep(.ql-editor) {
  min-height: 350px;
}

:deep(.ql-toolbar) {
  border-top: 1px solid #dcdfe6;
  border-left: 1px solid #dcdfe6;
  border-right: 1px solid #dcdfe6;
  border-bottom: none;
  background: #fafafa;
}
</style>

