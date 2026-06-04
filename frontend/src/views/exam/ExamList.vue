<template>
  <el-card>
    <template #header><span>可参加的考试</span></template>
    <el-empty v-if="exams.length === 0" description="暂无可参加的考试" />
    <div v-for="exam in exams" :key="exam.id" class="exam-item">
      <div class="exam-info">
        <h4>{{ exam.title }}
          <el-tag v-if="exam.price > 0" type="warning" size="small" style="margin-left:8px">¥{{ exam.price }}</el-tag>
          <el-tag v-else type="success" size="small" style="margin-left:8px">免费</el-tag>
        </h4>
        <p>时长：{{ exam.duration }}分钟 | 允许次数：{{ exam.maxAttempts }} | 截止：{{ exam.endTime }}</p>
      </div>
      <div>
        <el-button v-if="exam.price > 0 && !purchasedExams.has(exam.id)" type="warning" @click="handlePurchase(exam)">购买 ¥{{ exam.price }}</el-button>
        <el-button type="primary" @click="handleStart(exam)" :disabled="exam.price > 0 && !purchasedExams.has(exam.id)">进入考试</el-button>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { getAvailableExams, startExam } from '@/api/exam'
  import { purchaseExam, getMyOrders } from '@/api/payment'

  const router = useRouter()
  const exams = ref<any[]>([])
  const purchasedExams = ref<Set<number>>(new Set())

  async function loadPurchased() {
    const r: any = await getMyOrders({ page: 1, size: 100 })
    const orders = r.data.records || []
    orders.filter((o: any) => o.orderType === 2 && o.status === 1).forEach((o: any) => purchasedExams.value.add(o.examId))
  }

  async function handlePurchase(exam: any) {
    try {
      await purchaseExam({ examId: exam.id, channel: 'BALANCE' })
      ElMessage.success('购买成功')
      purchasedExams.value.add(exam.id)
    } catch {}
  }

  async function handleStart(exam: any) {
    try {
      const res: any = await startExam(exam.id)
      router.push(`/exam/take/${res.data.recordId}`)
    } catch {}
  }

  onMounted(async () => {
    const r: any = await getAvailableExams()
    exams.value = r.data
    await loadPurchased()
  })
</script>

<style scoped>
  .exam-item { display: flex; justify-content: space-between; align-items: center; padding: 16px; border-bottom: 1px solid #eee; }
  .exam-info h4 { margin: 0 0 4px 0; }
  .exam-info p { margin: 0; color: #909399; font-size: 13px; }
</style>
