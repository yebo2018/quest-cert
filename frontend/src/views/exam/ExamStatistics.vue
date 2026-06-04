<template>
  <el-card>
    <template #header><span>考试统计</span></template>
    <el-form :inline="true">
      <el-form-item label="选择考试">
        <el-select v-model="selectedExamId" filterable @change="loadStats">
          <el-option v-for="e in exams" :key="e.id" :label="e.title" :value="e.id" />
        </el-select>
      </el-form-item>
    </el-form>

    <div v-if="stats" class="stats-grid">
      <el-statistic title="参考人数" :value="stats.totalParticipants" />
      <el-statistic title="平均分" :value="Number(stats.avgScore?.toFixed(1))" />
      <el-statistic title="最高分" :value="stats.maxScore" />
      <el-statistic title="最低分" :value="stats.minScore" />
      <el-statistic title="及格率" :value="Number(stats.passRate?.toFixed(1))">
        <template #suffix>%</template>
      </el-statistic>
    </div>

    <el-divider v-if="stats?.questionStats?.length" />
    <el-table v-if="stats?.questionStats?.length" :data="stats.questionStats" stripe size="small">
      <el-table-column prop="content" label="题目" show-overflow-tooltip />
      <el-table-column label="正确率" width="120">
        <template #default="{ row }">
          <el-progress :percentage="Number(row.correctRate.toFixed(0))" :stroke-width="10" />
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { getExamList } from '@/api/exam'
  import { getExamStatistics } from '@/api/grading'

  const exams = ref<any[]>([])
  const selectedExamId = ref<number>()
  const stats = ref<any>(null)

  async function loadStats() {
    if (!selectedExamId.value) return
    const res: any = await getExamStatistics(selectedExamId.value)
    stats.value = res.data
  }

  onMounted(async () => { const r: any = await getExamList({ page: 1, size: 100 }); exams.value = r.data.records })
</script>

<style scoped>
  .stats-grid { display: flex; gap: 40px; padding: 20px 0; flex-wrap: wrap; }
</style>
