<template>
  <el-card>
    <template #header><span>我的成绩</span></template>
    <el-empty v-if="records.length === 0" description="暂无考试记录" />
    <el-table v-else :data="records" stripe>
      <el-table-column prop="examTitle" label="考试" min-width="200" />
      <el-table-column prop="totalScore" label="得分" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'warning' : 'info'" size="small">
            {{ statusLabels[row.status] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="submitTime" label="交卷时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" v-if="row.status >= 1" @click="$router.push(`/exam/result/${row.recordId}`)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { getMyRecords } from '@/api/grading'

  const statusLabels: Record<number, string> = { 0: '进行中', 1: '已交卷', 2: '已评分' }
  const records = ref<any[]>([])

  onMounted(async () => { const r: any = await getMyRecords(); records.value = r.data })
</script>
