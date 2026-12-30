<template>
  <div class="user-manage">
    <div class="page-header">
      <h3>用户管理</h3>
      <div class="header-actions">
        <el-upload
          :action="''"
          :auto-upload="false"
          :on-change="handleImportFile"
          :show-file-list="false"
          accept=".xlsx,.xls"
        >
          <el-button size="small">导入Excel</el-button>
        </el-upload>
        <el-button size="small" @click="exportUsers">导出Excel</el-button>
        <el-button size="small" @click="showAddDialog">新增用户</el-button>
      </div>
    </div>

    <div class="search-section">
      <el-input v-model="searchForm.keyword" placeholder="账号/姓名/手机/邮箱" clearable style="width: 300px; margin-right: 10px;" />
      <el-button size="small" @click="handleSearch">查询</el-button>
      <el-button size="small" @click="resetSearch">重置</el-button>
    </div>

    <el-table :data="tableData" style="width: 100%">
        <el-table-column label="头像" width="80">
          <template #default="scope">
            <el-avatar 
              :src="scope.row.avatar ? getAvatarUrl(scope.row.avatar) : ''" 
              :size="50"
            >
              <el-icon v-if="!scope.row.avatar"><User /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="loginAccount" label="登录账号" width="120" />
        <el-table-column prop="userName" label="姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <span v-if="scope.row.role === 'admin'">管理员</span>
            <span v-else>记者</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <span v-if="scope.row.status === 1">启用</span>
            <span v-else>禁用</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" plain @click="editUser(scope.row)">编辑</el-button>
            <el-button size="small" plain @click="uploadUserAvatar(scope.row)">上传头像</el-button>
            <el-button size="small" plain @click="deleteUser(scope.row.id)">删除</el-button>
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

    <!-- 用户编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="userForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="登录账号" prop="loginAccount">
          <el-input v-model="userForm.loginAccount" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="用户姓名" prop="userName">
          <el-input v-model="userForm.userName" />
        </el-form-item>
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="userForm.phone" />
        </el-form-item>
        <el-form-item label="电子邮箱" prop="email">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择">
            <el-option label="管理员" value="admin" />
            <el-option label="记者" value="reporter" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="头像">
          <div style="display: flex; align-items: center; gap: 10px;">
            <el-avatar 
              :src="userForm.avatar ? getAvatarUrl(userForm.avatar) : ''" 
              :size="80"
            >
              <el-icon v-if="!userForm.avatar"><User /></el-icon>
            </el-avatar>
            <el-upload
              :action="''"
              :auto-upload="false"
              :on-change="handleAvatarChange"
              :show-file-list="false"
              accept="image/*"
            >
              <el-button size="small" type="primary">选择头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import { getUserList, addUser, updateUser, deleteUser as deleteUserApi, exportUsers as exportUsersApi, uploadAvatar, updateAvatar, importUsers as importUsersApi } from '../api/index'
import { useUserStore } from '../stores/userStore'

const searchForm = reactive({
  keyword: ''
})

const tableData = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})
const userStore = useUserStore()

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const userForm = reactive({
  id: null,
  loginAccount: '',
  userName: '',
  phone: '',
  email: '',
  role: 'reporter',
  status: 1,
  avatar: ''
})

const rules = {
  loginAccount: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  userName: [{ required: true, message: '请输入用户姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit ? '编辑用户' : '新增用户')

const loadData = async () => {
  try {
    const res = await getUserList({
      page: pagination.page,
      size: pagination.size,
      keyword: searchForm.keyword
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
  pagination.page = 1
  loadData()
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(userForm, {
    id: null,
    loginAccount: '',
    userName: '',
    phone: '',
    email: '',
    role: 'reporter',
    status: 1,
    avatar: ''
  })
  dialogVisible.value = true
}

const editUser = (row) => {
  isEdit.value = true
  Object.assign(userForm, { ...row })
  dialogVisible.value = true
}

const saveUser = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const res = isEdit.value ? await updateUser(userForm) : await addUser(userForm)
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
        
        // 如果更新的是当前登录用户，立即同步更新 userStore
        if (isEdit.value && userStore.user && userStore.user.id === userForm.id) {
          userStore.updateUserInfo({
            userName: userForm.userName,
            phone: userForm.phone,
            email: userForm.email,
            avatar: userForm.avatar
          })
        }
        
        dialogVisible.value = false
        loadData()
      }
    } catch (error) {
      ElMessage.error(error.message || '操作失败')
    }
  })
}

const deleteUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除此用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteUserApi(id)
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

const exportUsers = async () => {
  try {
    await exportUsersApi()
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error(error.message || '导出失败')
  }
}

// 获取头像URL
const getAvatarUrl = (avatar) => {
  if (!avatar) return ''
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  return `/api/upload/preview${avatar}`
}

// 处理头像上传（编辑对话框内）
const handleAvatarChange = async (file) => {
  try {
    const res = await uploadAvatar(file.raw)
    if (res.code === 200) {
      // 使用 Vue 3 的响应式更新方式
      userForm.avatar = res.data.url
      // 强制触发响应式更新
      ElMessage.success('头像上传成功，请点击保存按钮保存更改')
      // 调试：输出头像URL
      console.log('头像URL:', res.data.url)
      console.log('预览URL:', getAvatarUrl(res.data.url))
      
      // 如果编辑的是当前登录用户，立即同步更新 userStore（预览效果）
      if (isEdit.value && userStore.user && userStore.user.id === userForm.id) {
        userStore.updateUserAvatar(res.data.url)
      }
    }
  } catch (error) {
    ElMessage.error(error.message || '头像上传失败')
  }
}

// 上传用户头像（表格操作列）
const uploadUserAvatar = async (row) => {
  // 直接使用文件选择器，不显示提示框
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.style.display = 'none'
  
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      ElMessage.error('只能上传图片文件')
      return
    }
    
    // 验证文件大小（5MB）
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过 5MB')
      return
    }
    
    try {
      // 上传头像
      const uploadRes = await uploadAvatar(file)
      if (uploadRes.code === 200) {
        // 更新用户头像
        const updateRes = await updateAvatar(row.id, uploadRes.data.url)
        if (updateRes.code === 200) {
          ElMessage.success('头像上传成功')
          
          // 如果更新的是当前登录用户，立即同步更新 userStore
          if (userStore.user && userStore.user.id === row.id) {
            userStore.updateUserAvatar(uploadRes.data.url)
          }
          
          loadData()
        } else {
          ElMessage.error(updateRes.message || '更新头像失败')
        }
      } else {
        ElMessage.error(uploadRes.message || '头像上传失败')
      }
    } catch (error) {
      ElMessage.error(error.message || '上传失败')
    }
  }
  
  // 触发文件选择
  document.body.appendChild(input)
  input.click()
  document.body.removeChild(input)
}

// 处理Excel导入
const handleImportFile = async (file) => {
  try {
    await ElMessageBox.confirm('确定要导入此Excel文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await importUsersApi(file.raw)
    if (res.code === 200) {
      const data = res.data
      let message = `导入完成！成功：${data.successCount} 条，失败：${data.failCount} 条`
      if (data.errorMessages && data.errorMessages.length > 0) {
        message += '\n错误信息：\n' + data.errorMessages.slice(0, 10).join('\n')
        if (data.errorMessages.length > 10) {
          message += `\n...还有 ${data.errorMessages.length - 10} 条错误信息`
        }
      }
      ElMessageBox.alert(message, '导入结果', {
        confirmButtonText: '确定',
        type: data.failCount > 0 ? 'warning' : 'success'
      })
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '导入失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-manage {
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

.header-actions {
  display: flex;
  gap: 10px;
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

