<template>
  <div class="exam-take" v-loading="loading">
    <div class="exam-header">
      <h3>{{ examData.examTitle }}</h3>
      <div class="timer">
        <el-tag type="danger" size="large">剩余时间：{{ formatTime(remainingSeconds) }}</el-tag>
      </div>
    </div>

    <div class="exam-body" v-if="!loading">
      <div class="question-nav">
        <div v-for="(q, idx) in examData.questions" :key="q.questionId"
          :class="['nav-item', { active: currentIdx === idx, answered: answers[q.questionId] }]"
          @click="currentIdx = idx">{{ idx + 1 }}</div>
      </div>

      <div class="question-area" v-if="currentQuestion">
        <div class="question-header">
          <span>第{{ currentIdx + 1 }}题</span>
          <el-tag size="small">{{ typeLabels[currentQuestion.questionType] }} {{ currentQuestion.score }}分</el-tag>
        </div>
        <div class="question-content">{{ currentQuestion.content }}</div>

        <!-- 单选 -->
        <el-radio-group v-if="currentQuestion.questionType === 1" v-model="answers[currentQuestion.questionId]" @change="saveCurrentAnswer">
          <el-radio v-for="opt in currentQuestion.options" :key="opt.optionLabel" :value="opt.optionLabel" class="option-radio">
            {{ opt.optionLabel }}. {{ opt.optionContent }}
          </el-radio>
        </el-radio-group>

        <!-- 多选 -->
        <el-checkbox-group v-else-if="currentQuestion.questionType === 2" v-model="multiAnswers" @change="onMultiChange">
          <el-checkbox v-for="opt in currentQuestion.options" :key="opt.optionLabel" :value="opt.optionLabel" class="option-radio">
            {{ opt.optionLabel }}. {{ opt.optionContent }}
          </el-checkbox>
        </el-checkbox-group>

        <!-- 判断 -->
        <el-radio-group v-else-if="currentQuestion.questionType === 3" v-model="answers[currentQuestion.questionId]" @change="saveCurrentAnswer">
          <el-radio value="TRUE" class="option-radio">正确</el-radio>
          <el-radio value="FALSE" class="option-radio">错误</el-radio>
        </el-radio-group>

        <!-- 填空/简答 -->
        <el-input v-else v-model="answers[currentQuestion.questionId]" type="textarea" :rows="4" @blur="saveCurrentAnswer" />

        <div class="question-actions">
          <el-button @click="currentIdx = Math.max(0, currentIdx - 1)" :disabled="currentIdx === 0">上一题</el-button>
          <el-button @click="currentIdx = Math.min(examData.questions.length - 1, currentIdx + 1)" :disabled="currentIdx === examData.questions.length - 1">下一题</el-button>
          <el-button type="danger" @click="handleSubmit">交卷</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, computed, watch, onMounted, onUnmounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import { saveAnswer, submitExam, getExamTakeData, recordScreenSwitch } from '@/api/exam'

  const route = useRoute()
  const router = useRouter()
  const loading = ref(true)
  const recordId = ref(Number(route.params.recordId))
  const typeLabels: Record<number, string> = { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }

  const examData = ref<any>({ examTitle: '', duration: 0, startTime: '', deadline: '', questions: [], savedAnswers: [] })
  const answers = reactive<Record<number, string>>({})
  const multiAnswers = ref<string[]>([])
  const currentIdx = ref(0)
  const remainingSeconds = ref(0)
  let timer: any = null

  const currentQuestion = computed(() => examData.value.questions[currentIdx.value])

  watch(currentIdx, () => {
    if (currentQuestion.value?.questionType === 2) {
      multiAnswers.value = (answers[currentQuestion.value.questionId] || '').split(',').filter(Boolean)
    }
  })

  function onMultiChange(val: any[]) {
    answers[currentQuestion.value.questionId] = val.sort().join(',')
    saveCurrentAnswer()
  }

  async function saveCurrentAnswer() {
    const q = currentQuestion.value
    if (!q) return
    try { await saveAnswer(recordId.value, { questionId: q.questionId, answer: answers[q.questionId] || '' }) } catch {}
  }

  async function handleSubmit() {
    await ElMessageBox.confirm('确定交卷吗？交卷后不可修改答案。', '确认交卷', { type: 'warning' })
    await submitExam(recordId.value)
    ElMessage.success('交卷成功')
    router.push(`/exam/result/${recordId.value}`)
  }

  function formatTime(seconds: number) {
    const h = Math.floor(seconds / 3600)
    const m = Math.floor((seconds % 3600) / 60)
    const s = seconds % 60
    return `${h > 0 ? h + ':' : ''}${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
  }

  async function handleVisibilityChange() {
    if (document.hidden && recordId.value) {
      const res: any = await recordScreenSwitch(recordId.value)
      if (res?.data?.forceSubmit) {
        ElMessage.error('切屏次数超限，已强制交卷')
        router.push(`/exam/result/${recordId.value}`)
      } else if (res?.data?.switchCount) {
        ElMessage.warning(`切屏警告（${res.data.switchCount}/${res.data.maxCount}次）`)
      }
    }
  }

  function preventCopy(e: Event) { e.preventDefault() }

  onMounted(async () => {
    try {
      const res: any = await getExamTakeData(recordId.value)
      examData.value = res.data
      for (const sa of res.data.savedAnswers || []) {
        answers[sa.questionId] = sa.answer
      }
      const deadline = new Date(res.data.deadline).getTime()
      const updateTimer = () => {
        const now = Date.now()
        remainingSeconds.value = Math.max(0, Math.floor((deadline - now) / 1000))
        if (remainingSeconds.value <= 0) { clearInterval(timer); handleSubmit() }
      }
      updateTimer()
      timer = setInterval(updateTimer, 1000)
      // 防作弊：切屏检测
      document.addEventListener('visibilitychange', handleVisibilityChange)
      // 防作弊：禁止复制粘贴
      document.addEventListener('copy', preventCopy)
      document.addEventListener('paste', preventCopy)
      document.addEventListener('contextmenu', preventCopy)
    } finally { loading.value = false }
  })

  onUnmounted(() => {
    if (timer) clearInterval(timer)
    document.removeEventListener('visibilitychange', handleVisibilityChange)
    document.removeEventListener('copy', preventCopy)
    document.removeEventListener('paste', preventCopy)
    document.removeEventListener('contextmenu', preventCopy)
  })
</script>

<style scoped>
  .exam-take { padding: 20px; }
  .exam-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
  .exam-body { display: flex; gap: 20px; }
  .question-nav { width: 200px; display: flex; flex-wrap: wrap; gap: 8px; align-content: flex-start; }
  .nav-item { width: 36px; height: 36px; border: 1px solid #ddd; border-radius: 4px; display: flex; align-items: center; justify-content: center; cursor: pointer; font-size: 13px; }
  .nav-item.active { border-color: #409eff; color: #409eff; }
  .nav-item.answered { background-color: #67c23a; color: #fff; border-color: #67c23a; }
  .question-area { flex: 1; }
  .question-header { margin-bottom: 12px; }
  .question-content { font-size: 16px; line-height: 1.8; margin-bottom: 16px; }
  .option-radio { display: block; margin: 8px 0; }
  .question-actions { margin-top: 20px; }
</style>
