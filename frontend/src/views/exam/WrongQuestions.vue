<template>
  <el-card>
    <template #header><span>我的错题本</span></template>
    <el-empty v-if="questions.length === 0" description="暂无错题，继续保持！" />
    <div v-for="(q, idx) in questions" :key="q.questionId" class="question-item">
      <div class="question-header">
        <span>{{ idx + 1 }}. {{ q.content }}</span>
        <el-tag size="small" type="danger">答错</el-tag>
      </div>
      <div v-if="q.options?.length" class="options">
        <div v-for="opt in q.options" :key="opt.optionLabel">{{ opt.optionLabel }}. {{ opt.optionContent }}</div>
      </div>
      <p class="answer-info">你的答案：<el-text type="danger">{{ q.studentAnswer || '未作答' }}</el-text></p>
      <p class="answer-info">正确答案：<el-text type="success">{{ q.correctAnswer }}</el-text></p>
      <p v-if="q.analysis" class="answer-info">解析：<el-text type="info">{{ q.analysis }}</el-text></p>
      <el-divider />
    </div>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { getWrongQuestions } from '@/api/grading'

  const questions = ref<any[]>([])
  onMounted(async () => { const r: any = await getWrongQuestions(); questions.value = r.data })
</script>

<style scoped>
  .question-header { margin-bottom: 8px; font-weight: 500; }
  .options { margin-left: 20px; color: #606266; font-size: 13px; line-height: 2; }
  .answer-info { margin: 4px 0; font-size: 13px; }
</style>
