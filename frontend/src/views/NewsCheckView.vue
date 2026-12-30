<template>
  <div class="news-check">
    <div class="page-header">
      <h3>新闻审核</h3>
    </div>

    <el-table :data="tableData" style="width: 100%">
      <el-table-column prop="title" label="标题" width="200" />
      <el-table-column prop="category" label="栏目" width="100" />
      <el-table-column prop="publisherName" label="发布人" width="120" />
      <el-table-column prop="createTime" label="提交时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" plain @click="viewDetail(scope.row.id)">查看</el-button>
          <el-button size="small" plain @click="publishNews(scope.row.id)">发布</el-button>
          <el-button size="small" plain @click="rejectNews(scope.row.id)">退回</el-button>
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

    <!-- 退回原因对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="退回原因" width="500px">
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="4"
        placeholder="请输入退回原因"
      />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNewsList, publishNews as publishNewsApi, rejectNews as rejectNewsApi } from '../api/index'

const router = useRouter()

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const currentRejectId = ref(null)

const loadData = async () => {
  try {
    const res = await getNewsList({
      page: pagination.page,
      size: pagination.size,
      status: 'submitted'
    })
    if (res.code === 200) {
      tableData.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error(error.message || '加载失败')
  }
}

const viewDetail = (id) => {
  router.push(`/news/${id}`)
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
  currentRejectId.value = id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入退回原因')
    return
  }
  
  try {
    const res = await rejectNewsApi(currentRejectId.value, rejectReason.value)
    if (res.code === 200) {
      ElMessage.success('退回成功')
      rejectDialogVisible.value = false
      loadData()
    }
  } catch (error) {
    ElMessage.error(error.message || '退回失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.news-check {
  padding: 15px;
}

.page-header {
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ddd;
}

.page-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: normal;
}

.pagination {
  margin-top: 15px;
  justify-content: flex-end;
}
</style>

