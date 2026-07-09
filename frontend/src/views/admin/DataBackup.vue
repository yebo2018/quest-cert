<template>
  <div class="data-backup">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据备份</span>
          <el-button type="primary" :loading="creating" @click="handleCreate">立即备份</el-button>
        </div>
      </template>

      <el-alert
        title="点击“立即备份”将导出当前数据库为 SQL 文件，保存在服务器备份目录。系统每日凌晨也会自动备份并保留最近 7 份。仅超级管理员可操作。"
        type="info"
        :closable="false"
        style="margin-bottom: 16px"
      />

      <el-table :data="backupList" v-loading="loading" stripe>
        <el-table-column prop="fileName" label="文件名" min-width="240" />
        <el-table-column label="大小" width="110">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.triggerType === 'AUTO' ? 'info' : 'success'">
              {{ row.triggerType === 'AUTO' ? '自动' : '手动' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="备份时间" width="180" />
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }: any">
            <el-button size="small" type="primary" :disabled="row.status !== 1" @click="handleDownload(row)">下载</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>暂无备份记录</template>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createBackupApi, getBackupListApi, deleteBackupApi, type BackupRecord } from '@/api/backup'
import { useUserStore } from '@/stores/user'

const backupList = ref<BackupRecord[]>([])
const loading = ref(false)
const creating = ref(false)
const userStore = useUserStore()

function formatSize(bytes: number) {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(2) + ' MB'
}

async function loadBackups() {
  loading.value = true
  try {
    const res: any = await getBackupListApi()
    backupList.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleCreate() {
  creating.value = true
  try {
    await createBackupApi()
    ElMessage.success('备份成功')
    await loadBackups()
  } catch (e) {
    // 错误信息已由响应拦截器提示
  } finally {
    creating.value = false
  }
}

async function handleDownload(row: BackupRecord) {
  try {
    const resp = await fetch(`/api/admin/backup/download?id=${row.id}`, {
      headers: { Authorization: `Bearer ${userStore.token}` },
    })
    if (!resp.ok) {
      ElMessage.error('下载失败')
      return
    }
    const blob = await resp.blob()
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = row.fileName
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    window.URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

async function handleDelete(row: BackupRecord) {
  await ElMessageBox.confirm(`确定删除备份 ${row.fileName} ?`, '提示', { type: 'warning' })
  await deleteBackupApi(row.id)
  ElMessage.success('已删除')
  await loadBackups()
}

onMounted(loadBackups)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
