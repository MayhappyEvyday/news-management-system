<template>
  <div class="operation-log">
    <div class="page-header">
      <h3>操作日志</h3>
    </div>

    <div class="search-section">
      <el-input v-model="searchForm.keyword" placeholder="用户名/操作描述" clearable style="width: 200px; margin-right: 10px;" />
      <el-select v-model="searchForm.operationType" placeholder="操作类型" clearable style="width: 120px; margin-right: 10px;">
        <el-option label="登录" value="login" />
        <el-option label="新增" value="add" />
        <el-option label="更新" value="update" />
        <el-option label="删除" value="delete" />
        <el-option label="发布" value="publish" />
        <el-option label="退回" value="reject" />
        <el-option label="提交" value="submit" />
      </el-select>
      <el-select v-model="searchForm.userRole" placeholder="用户角色" clearable style="width: 120px; margin-right: 10px;">
        <el-option label="管理员" value="admin" />
        <el-option label="记者" value="reporter" />
      </el-select>
      <el-button size="small" @click="handleSearch">查询</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
    </div>

    <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="userName" label="操作用户" width="120" />
        <el-table-column prop="userRole" label="用户角色" width="100">
          <template #default="scope">
            <span v-if="scope.row.userRole === 'admin'">管理员</span>
            <span v-else>记者</span>
          </template>
        </el-table-column>
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="scope">
            <span>{{ scope.row.operationType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="operationDesc" label="操作描述" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <span v-if="scope.row.status === 'success'">成功</span>
            <span v-else>失败</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperationLogList } from '../api/index'

const searchForm = reactive({
  keyword: '',
  operationType: '',
  userRole: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const loadData = async () => {
  try {
    const res = await getOperationLogList({
      page: pagination.page,
      size: pagination.size,
      keyword: searchForm.keyword,
      operationType: searchForm.operationType,
      userRole: searchForm.userRole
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
  searchForm.keyword = ''
  searchForm.operationType = ''
  searchForm.userRole = ''
  pagination.page = 1
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.operation-log {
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

