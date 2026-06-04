<template>
  <el-card>
    <template #header><span>阅卷管理</span></template>
    <el-form :inline="true">
      <el-form-item label="选择考试">
        <el-select v-model="selectedExamId" filterable @change="loadRecords">
          <el-option v-for="e in exams" :key="e.id" :label="e.title" :value="e.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <el-table :data="records" stripe>
      <el-table-column prop="username" label="考生" width="120" />
      <el-table-column prop="objectiveScore" label="客观题得分" width="120" />
      <el-table-column prop="submitTime" label="交卷时间" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="$router.push(`/exam/grading/${row.recordId}`)">阅卷</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { getExamList } from '@/api/exam'
  import { getPendingRecords } from '@/api/grading'

  const exams = ref<any[]>([])
  const records = ref<any[]>([])
  const selectedExamId = ref<number>()

  async function loadRecords() {
    if (!selectedExamId.value) return
    const res: any = await getPendingRecords(selectedExamId.value)
    records.value = res.data
  }

  onMounted(async () => {
    const r: any = await getExamList({ page: 1, size: 100 })
    exams.value = r.data.records
  })
</script>
