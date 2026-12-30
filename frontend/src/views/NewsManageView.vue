<template>
  <div class="news-manage">
    <div class="page-header">
      <h3>新闻管理</h3>
      <el-button v-if="user.role === 'reporter'" size="small" @click="$router.push('/reporter/add')">
        新增新闻
      </el-button>
    </div>

    <div class="search-section">
      <el-select v-model="searchForm.category" placeholder="栏目" clearable style="width: 150px; margin-right: 10px;">
        <el-option label="科技" value="科技" />
        <el-option label="教育" value="教育" />
        <el-option label="体育" value="体育" />
        <el-option label="娱乐" value="娱乐" />
        <el-option label="财经" value="财经" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 150px; margin-right: 10px;">
        <el-option v-if="user.role === 'reporter'" label="草稿" value="draft" />
        <el-option label="已提交" value="submitted" />
        <el-option label="已发布" value="published" />
        <el-option label="已退回" value="rejected" />
      </el-select>
      <el-button size="small" @click="handleSearch">查询</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
    </div>

    <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="category" label="栏目" width="100" />
        <el-table-column prop="publisherName" label="发布人" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <span v-if="scope.row.status === 'draft'">草稿</span>
            <span v-else-if="scope.row.status === 'submitted'">已提交</span>
            <span v-else-if="scope.row.status === 'published'">已发布</span>
            <span v-else-if="scope.row.status === 'rejected'">已退回</span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="scope">
            {{ scope.row.publishTime || '未发布' }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button size="small" plain @click="viewDetail(scope.row.id)">查看</el-button>
            <template v-if="user.role === 'reporter'">
              <el-button v-if="scope.row.status === 'draft' || scope.row.status === 'rejected'" 
                         size="small" plain @click="editNews(scope.row.id)">编辑</el-button>
              <el-button v-if="scope.row.status === 'draft'" 
                         size="small" plain @click="submitNews(scope.row.id)">提交</el-button>
              <el-button v-if="scope.row.status !== 'published'" 
                         size="small" plain @click="deleteNews(scope.row.id)">删除</el-button>
            </template>
            <template v-else>
              <el-button v-if="scope.row.status === 'submitted'" 
                         size="small" plain @click="publishNews(scope.row.id)">发布</el-button>
              <el-button v-if="scope.row.status === 'submitted' || scope.row.status === 'published'" 
                         size="small" plain @click="rejectNews(scope.row.id)">退回</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNewsList, submitNews as submitNewsApi, deleteNews as deleteNewsApi, publishNews as publishNewsApi, rejectNews as rejectNewsApi } from '../api/index'
import { useUserStore } from '../stores/userStore'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)

const searchForm = reactive({
  category: '',
  status: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const loadData = async () => {
  try {
    const res = await getNewsList({
      page: pagination.page,
      size: pagination.size,
      category: searchForm.category,
      status: searchForm.status
    })
    if (res.code === 200) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const resetSearch = () => {
  searchForm.category = ''
  searchForm.status = ''
  pagination.page = 1
  loadData()
}

const viewDetail = (id) => {
  router.push(`/news/${id}`)
}

const editNews = (id) => {
  if (user.value.role === 'reporter') {
    router.push(`/reporter/edit/${id}`)
  } else {
    router.push(`/admin/news/edit/${id}`)
  }
}

const submitNews = async (id) => {
  try {
    await ElMessageBox.confirm('确定要提交此新闻吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await submitNewsApi(id)
    if (res.code === 200) {
      ElMessage.success('提交成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '提交失败')
    }
  }
}

const deleteNews = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除此新闻吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteNewsApi(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const publishNews = async (id) => {
  try {
    await ElMessageBox.confirm('确定要发布此新闻吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await publishNewsApi(id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '发布失败')
    }
  }
}

const rejectNews = (id) => {
  ElMessageBox.prompt('请输入退回原因', '退回新闻', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: '请输入退回原因',
    inputValidator: (value) => {
      if (!value || value.trim().length === 0) {
        return '请输入退回原因'
      }
      return true
    }
  }).then(({ value }) => {
    rejectNewsApi(id, value).then(res => {
      if (res.code === 200) {
        ElMessage.success('退回成功')
        loadData()
      }
    }).catch(error => {
      ElMessage.error(error.message || '退回失败')
    })
  }).catch(() => {
    // 用户取消
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.news-manage {
  padding: 15px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ddd;
}

.page-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: normal;
}

.search-section {
  margin-bottom: 15px;
  padding: 10px;
  background: #f5f5f5;
}

.pagination {
  margin-top: 15px;
  justify-content: flex-end;
}
</style>

