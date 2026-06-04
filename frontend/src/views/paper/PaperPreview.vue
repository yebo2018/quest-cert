<template>
  <div class="paper-preview">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>{{ paper.title }}</span>
          <div>
            <el-tag>总分：{{ paper.totalScore }}</el-tag>
            <el-tag type="success" style="margin-left:8px">及格分：{{ paper.passScore }}</el-tag>
            <el-tag type="info" style="margin-left:8px">{{ paper.questionCount }}题</el-tag>
            <el-button style="margin-left:16px" @click="$router.back()">返回</el-button>
          </div>
        </div>
      </template>

      <div v-for="(pq, idx) in paper.questions" :key="pq.id" class="question-item">
        <div class="question-header">
          <span class="question-num">{{ idx + 1 }}.</span>
          <el-tag size="small" style="margin-right:8px">{{ typeLabels[pq.question?.questionType] }}</el-tag>
          <span class="question-score">（{{ pq.score }}分）</span>
        </div>
        <div class="question-content">{{ pq.question?.content }}</div>
        <div v-if="pq.question?.options?.length" class="question-options">
          <div v-for="opt in pq.question.options" :key="opt.optionLabel" class="option-item">
            <span class="option-label">{{ opt.optionLabel }}.</span>
            <span>{{ opt.optionContent }}</span>
          </div>
        </div>
        <div class="question-answer">
          <el-text type="success">答案：{{ pq.question?.answer }}</el-text>
          <el-text v-if="pq.question?.analysis" type="info" style="margin-left:16px">解析：{{ pq.question.analysis }}</el-text>
        </div>
        <el-divider />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { useRoute } from 'vue-router'
  import { getPaperDetail } from '@/api/paper'

  const route = useRoute()
  const loading = ref(true)
  const paper = ref<any>({ title: '', totalScore: 0, passScore: 0, questionCount: 0, questions: [] })
  const typeLabels: Record<number, string> = { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }

  onMounted(async () => {
    const id = Number(route.params.id)
    const res: any = await getPaperDetail(id)
    paper.value = res.data
    loading.value = false
  })
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .question-item { margin-bottom: 10px; }
  .question-header { margin-bottom: 8px; font-weight: bold; }
  .question-num { margin-right: 4px; }
  .question-score { color: #e6a23c; }
  .question-content { margin-bottom: 8px; line-height: 1.6; }
  .question-options { margin-left: 20px; margin-bottom: 8px; }
  .option-item { line-height: 2; }
  .option-label { font-weight: bold; margin-right: 4px; }
  .question-answer { color: #67c23a; font-size: 13px; }
</style>
