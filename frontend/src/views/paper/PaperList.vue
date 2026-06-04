<template>
  <div class="paper-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>试卷管理</span>
          <div>
            <el-button type="success" @click="$router.push('/paper/compose?mode=auto')">智能组卷</el-button>
            <el-button type="primary" @click="$router.push('/paper/compose?mode=manual')">手动组卷</el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" class="search-form">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索试卷名" clearable @keyup.enter="loadPapers" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已归档" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadPapers">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="paperList" v-loading="loading" stripe>
        <el-table-column prop="title" label="试卷名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="questionCount" label="题目数" width="80" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="passScore" label="及格分" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusColors[row.status]" size="small">{{ statusLabels[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/paper/preview/${row.id}`)">预览</el-button>
            <el-button size="small" type="success" v-if="row.status === 0" @click="handlePublish(row)">发布</el-button>
            <el-button size="small" type="warning" @click="handleCopy(row)">复制</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination class="pagination" v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next"
        @size-change="loadPapers" @current-change="loadPapers" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { getPaperList, deletePaper, copyPaper, updatePaperStatus } from '@/api/paper'

  const statusLabels: Record<number, string> = { 0: '草稿', 1: '已发布', 2: '已归档' }
  const statusColors: Record<number, 'info' | 'success' | 'warning'> = { 0: 'info', 1: 'success', 2: 'warning' }

  const loading = ref(false)
  const paperList = ref<any[]>([])
  const total = ref(0)
  const query = reactive({ page: 1, size: 10, status: undefined as number | undefined, keyword: '' })

  async function loadPapers() {
    loading.value = true
    try {
      const res: any = await getPaperList(query)
      paperList.value = res.data.records
      total.value = res.data.total
    } finally { loading.value = false }
  }

  async function handlePublish(row: any) {
    await ElMessageBox.confirm('确定发布该试卷吗？发布后可用于考试。', '确认')
    await updatePaperStatus(row.id, 1)
    ElMessage.success('发布成功')
    loadPapers()
  }

  async function handleCopy(row: any) {
    await copyPaper(row.id)
    ElMessage.success('复制成功')
    loadPapers()
  }

  async function handleDelete(row: any) {
    await ElMessageBox.confirm('确定删除该试卷吗？', '确认', { type: 'warning' })
    await deletePaper(row.id)
    ElMessage.success('删除成功')
    loadPapers()
  }

  onMounted(loadPapers)
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .search-form { margin-bottom: 16px; }
  .pagination { margin-top: 16px; justify-content: flex-end; }
</style>
