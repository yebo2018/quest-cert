<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>班级管理</span>
        <el-button type="primary" @click="showCreate">新建班级</el-button>
      </div>
    </template>
    <el-table :data="classes" stripe>
      <el-table-column prop="name" label="班级名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{row}">
          <el-button size="small" @click="manageUsers(row)">管理学员</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createVisible" title="新建班级" width="400px">
      <el-form label-width="60px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userVisible" :title="`${currentClass?.name} - 学员管理`" width="500px">
      <el-form :inline="true">
        <el-form-item><el-input v-model="addUserId" placeholder="输入用户ID" type="number" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handleAddUser">添加</el-button></el-form-item>
      </el-form>
      <el-table :data="classUsers" size="small">
        <el-table-column prop="userId" label="用户ID" />
        <el-table-column label="操作" width="80">
          <template #default="{row}"><el-button size="small" type="danger" @click="handleRemoveUser(row)">移除</el-button></template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import request from '@/utils/request'

  const classes = ref<any[]>([])
  const createVisible = ref(false)
  const userVisible = ref(false)
  const form = reactive({ name: '', description: '' })
  const currentClass = ref<any>(null)
  const classUsers = ref<any[]>([])
  const addUserId = ref('')

  async function loadClasses() {
    const r: any = await request.get('/exam/classes', { params: { page: 1, size: 100 } })
    classes.value = r.data.records
  }

  function showCreate() { form.name = ''; form.description = ''; createVisible.value = true }

  async function handleCreate() {
    await request.post('/exam/classes', form)
    ElMessage.success('创建成功')
    createVisible.value = false
    loadClasses()
  }

  async function handleDelete(row: any) {
    await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' })
    await request.delete(`/exam/classes/${row.id}`)
    ElMessage.success('已删除')
    loadClasses()
  }

  async function manageUsers(row: any) {
    currentClass.value = row
    const r: any = await request.get(`/exam/classes/${row.id}/users`)
    classUsers.value = r.data
    userVisible.value = true
  }

  async function handleAddUser() {
    if (!addUserId.value) return
    await request.post(`/exam/classes/${currentClass.value.id}/users`, { userIds: [Number(addUserId.value)] })
    ElMessage.success('已添加')
    addUserId.value = ''
    manageUsers(currentClass.value)
  }

  async function handleRemoveUser(row: any) {
    await request.delete(`/exam/classes/${currentClass.value.id}/users/${row.userId}`)
    manageUsers(currentClass.value)
  }

  onMounted(loadClasses)
</script>

<style scoped>.card-header{display:flex;justify-content:space-between;align-items:center}</style>
