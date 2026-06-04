<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="card-header">
        <span>阅卷评分</span>
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </template>
    <div v-for="(a, idx) in answers" :key="idx" class="question-item">
      <p><b>{{ idx + 1 }}. {{ a.content }}</b> ({{ a.maxScore }}分)</p>
      <div v-if="a.options?.length" class="options">
        <div v-for="opt in a.options" :key="opt.optionLabel">{{ opt.optionLabel }}. {{ opt.optionContent }}</div>
      </div>
      <p>学生答案：<el-text type="primary">{{ a.studentAnswer || '未作答' }}</el-text></p>
      <p>参考答案：<el-text type="success">{{ a.correctAnswer }}</el-text></p>
      <el-form-item v-if="a.questionType >= 4" label="评分">
        <el-input-number v-model="a.gradeScore" :min="0" :max="a.maxScore" size="small" />
      </el-form-item>
      <el-divider />
    </div>
    <el-button type="primary" @click="handleSubmit" :loading="submitting">提交评分</el-button>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { getExamResult } from '@/api/exam'
  import { gradeRecord } from '@/api/grading'

  const route = useRoute()
  const router = useRouter()
  const loading = ref(true)
  const submitting = ref(false)
  const answers = ref<any[]>([])
  const recordId = Number(route.params.recordId)

  onMounted(async () => {
    const res: any = await getExamResult(recordId)
    answers.value = res.data.answers.map((a: any) => ({ ...a, gradeScore: a.score || 0 }))
    loading.value = false
  })

  async function handleSubmit() {
    submitting.value = true
    const grades = answers.value
      .filter((a: any) => a.questionType >= 4)
      .map((a: any) => ({ questionId: a.questionId, score: a.gradeScore }))
    await gradeRecord(recordId, grades)
    ElMessage.success('评分完成')
    router.back()
    submitting.value = false
  }
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .question-item { margin-bottom: 8px; }
  .options { margin-left: 20px; color: #606266; font-size: 13px; }
</style>
