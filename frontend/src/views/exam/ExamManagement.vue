<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>考试管理</span>
        <el-button type="primary" @click="dialogVisible = true">发布考试</el-button>
      </div>
    </template>
    <el-table :data="examList" v-loading="loading" stripe>
      <el-table-column prop="title" label="考试名称" min-width="180" />
      <el-table-column prop="paperTitle" label="试卷" width="160" />
      <el-table-column prop="duration" label="时长(分)" width="80" />
      <el-table-column prop="maxAttempts" label="次数" width="60" />
      <el-table-column prop="startTime" label="开始时间" width="170" />
      <el-table-column prop="endTime" label="结束时间" width="170" />
      <el-table-column label="操作" width="80">
        <template #default="{ row }"><el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-pagination class="pagination" v-model:current-page="page" :total="total" :page-size="10" @current-change="loadExams" />

    <el-dialog v-model="dialogVisible" title="发布考试" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="考试名称"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="关联试卷">
          <el-select v-model="form.paperId" filterable placeholder="选择已发布试卷">
            <el-option v-for="p in papers" :key="p.id" :label="p.title" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" /></el-form-item>
        <el-form-item label="时长(分钟)"><el-input-number v-model="form.duration" :min="10" /></el-form-item>
        <el-form-item label="允许次数"><el-input-number v-model="form.maxAttempts" :min="1" /></el-form-item>
        <el-form-item label="考试价格"><el-input-number v-model="form.price" :min="0" :precision="2" /><span style="margin-left:8px;color:#909399">0为免费</span></el-form-item>
        <el-form-item label="防作弊"><el-switch v-model="form.enableAntiCheat" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item v-if="form.enableAntiCheat" label="切屏上限"><el-input-number v-model="form.maxSwitchCount" :min="1" /></el-form-item>
        <el-form-item label="题目乱序"><el-switch v-model="form.shuffleQuestion" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="选项乱序"><el-switch v-model="form.shuffleOption" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { createExam, getExamList, deleteExam } from '@/api/exam'
  import { getPaperList } from '@/api/paper'

  const loading = ref(false)
  const examList = ref<any[]>([])
  const total = ref(0)
  const page = ref(1)
  const papers = ref<any[]>([])
  const dialogVisible = ref(false)
  const form = reactive({ title: '', paperId: undefined as number | undefined, startTime: '', endTime: '', duration: 120, maxAttempts: 1, price: 0, enableAntiCheat: 0, maxSwitchCount: 5, shuffleQuestion: 0, shuffleOption: 0 })

  async function loadExams() { loading.value = true; try { const r: any = await getExamList({ page: page.value, size: 10 }); examList.value = r.data.records; total.value = r.data.total } finally { loading.value = false } }
  async function loadPapers() { const r: any = await getPaperList({ page: 1, size: 100, status: 1 }); papers.value = r.data.records }

  async function handleCreate() {
    if (!form.title || !form.paperId || !form.startTime || !form.endTime) { ElMessage.warning('请填写完整'); return }
    await createExam(form as any)
    ElMessage.success('发布成功')
    dialogVisible.value = false
    loadExams()
  }

  async function handleDelete(row: any) {
    await ElMessageBox.confirm('确定删除？', '确认', { type: 'warning' })
    await deleteExam(row.id)
    ElMessage.success('删除成功')
    loadExams()
  }

  onMounted(() => { loadExams(); loadPapers() })
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .pagination { margin-top: 16px; justify-content: flex-end; }
</style>
