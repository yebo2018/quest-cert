<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>{{ result.examTitle }} - 考试结果</span>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </template>

    <div class="score-summary">
      <el-statistic title="总分" :value="result.totalScore" />
      <el-statistic title="满分" :value="result.paperTotalScore" />
      <el-statistic title="客观题得分" :value="result.objectiveScore" />
    </div>

    <el-divider />

    <div v-for="(a, idx) in result.answers" :key="idx" class="answer-item">
      <div class="answer-header">
        <span>{{ idx + 1 }}. {{ a.content }}</span>
        <el-tag :type="a.isCorrect === 1 ? 'success' : a.isCorrect === 0 ? 'danger' : 'info'" size="small">
          {{ a.isCorrect === 1 ? '✓ 正确' : a.isCorrect === 0 ? '✗ 错误' : '待评分' }} {{ a.score }}/{{ a.maxScore }}分
        </el-tag>
      </div>
      <div v-if="a.options?.length" class="answer-options">
        <div v-for="opt in a.options" :key="opt.optionLabel">{{ opt.optionLabel }}. {{ opt.optionContent }}</div>
      </div>
      <p class="answer-detail">你的答案：<b>{{ a.studentAnswer || '未作答' }}</b> | 正确答案：<b class="correct">{{ a.correctAnswer }}</b></p>
    </div>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { useRoute } from 'vue-router'
  import { getExamResult } from '@/api/exam'

  const route = useRoute()
  const loading = ref(true)
  const result = ref<any>({ examTitle: '', totalScore: 0, paperTotalScore: 0, objectiveScore: 0, answers: [] })

  onMounted(async () => {
    const res: any = await getExamResult(Number(route.params.recordId))
    result.value = res.data
    loading.value = false
  })
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .score-summary { display: flex; gap: 40px; justify-content: center; padding: 20px; }
  .answer-item { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
  .answer-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
  .answer-options { margin-left: 20px; color: #606266; font-size: 13px; }
  .answer-detail { margin-top: 8px; font-size: 13px; color: #909399; }
  .correct { color: #67c23a; }
</style>
