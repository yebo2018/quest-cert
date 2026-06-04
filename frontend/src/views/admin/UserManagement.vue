<template>
  <div class="user-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="showCreateDialog">新增用户</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item>
          <el-input v-model="queryParams.keyword" placeholder="搜索用户名/昵称" clearable @keyup.enter="loadUsers" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="queryParams.status" placeholder="状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadUsers">搜索</el-button>
        </el-form-item>
      </el-form>

      <!-- 用户列表 -->
      <el-table :data="userList" v-loading="loading" stripe>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="150">
          <template #default="{ row }">
            <el-tag v-for="role in row.roles" :key="role" size="small" style="margin-right: 4px">
              {{ roleLabels[role] || role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="handleToggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        class="pagination"
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadUsers"
        @current-change="loadUsers"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="用户名" prop="username" v-if="!isEdit">
          <el-input v-model="dialogForm.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="dialogForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="dialogForm.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="dialogForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="dialogForm.phone" />
        </el-form-item>
        <el-form-item label="角色" prop="roleIds" v-if="!isEdit">
          <el-select v-model="dialogForm.roleIds" multiple placeholder="选择角色">
            <el-option label="超级管理员" :value="1" />
            <el-option label="教师考官" :value="2" />
            <el-option label="财务管理员" :value="3" />
            <el-option label="学生考生" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import {
    getUserListApi,
    createUserApi,
    updateUserApi,
    deleteUserApi,
    toggleUserStatusApi,
    resetPasswordApi,
  } from '@/api/user'

  const roleLabels: Record<string, string> = {
    SUPER_ADMIN: '超级管理员',
    TEACHER: '教师考官',
    FINANCE: '财务管理员',
    STUDENT: '学生考生',
  }

  const loading = ref(false)
  const userList = ref<any[]>([])
  const total = ref(0)
  const queryParams = reactive({ page: 1, size: 10, keyword: '', status: undefined as number | undefined })

  const dialogVisible = ref(false)
  const isEdit = ref(false)
  const editingId = ref<number | null>(null)
  const dialogFormRef = ref<FormInstance>()
  const dialogForm = reactive({
    username: '',
    password: '',
    nickname: '',
    email: '',
    phone: '',
    roleIds: [] as number[],
  })
  const dialogRules: FormRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    roleIds: [{ required: true, message: '请选择角色', trigger: 'change' }],
  }

  async function loadUsers() {
    loading.value = true
    try {
      const res: any = await getUserListApi(queryParams)
      userList.value = res.data.records
      total.value = res.data.total
    } finally {
      loading.value = false
    }
  }

  function showCreateDialog() {
    isEdit.value = false
    editingId.value = null
    Object.assign(dialogForm, { username: '', password: '', nickname: '', email: '', phone: '', roleIds: [] })
    dialogVisible.value = true
  }

  function showEditDialog(row: any) {
    isEdit.value = true
    editingId.value = row.id
    Object.assign(dialogForm, { nickname: row.nickname || '', email: row.email || '', phone: row.phone || '' })
    dialogVisible.value = true
  }

  async function handleSubmit() {
    if (!dialogFormRef.value) return
    await dialogFormRef.value.validate(async (valid) => {
      if (!valid) return
      if (isEdit.value && editingId.value) {
        await updateUserApi(editingId.value, { nickname: dialogForm.nickname, email: dialogForm.email, phone: dialogForm.phone })
        ElMessage.success('更新成功')
      } else {
        await createUserApi(dialogForm)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadUsers()
    })
  }

  async function handleToggleStatus(row: any) {
    const newStatus = row.status === 1 ? 0 : 1
    await toggleUserStatusApi(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadUsers()
  }

  async function handleResetPassword(row: any) {
    const { value } = await ElMessageBox.prompt('请输入新密码', '重置密码', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^.{6,}$/,
      inputErrorMessage: '密码至少6位',
    })
    await resetPasswordApi(row.id, value)
    ElMessage.success('密码已重置')
  }

  async function handleDelete(row: any) {
    await ElMessageBox.confirm(`确定删除用户 "${row.username}" 吗？`, '确认删除', { type: 'warning' })
    await deleteUserApi(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  }

  onMounted(() => loadUsers())
</script>

<style scoped>
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 16px;
  }

  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
</style>
