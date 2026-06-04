<template>
  <div class="paper-compose">
    <el-card>
      <template #header>
        <span>{{ mode === 'auto' ? '智能组卷' : '手动组卷' }}</span>
      </template>

      <el-form :model="form" label-width="100px">
        <el-form-item label="试卷名称" required>
          <el-input v-model="form.title" placeholder="请输入试卷名称" />
        </el-form-item>
        <el-form-item label="及格分">
          <el-input-number v-model="form.passScore" :min="0" />
        </el-form-item>

        <!-- 智能组卷模式 -->
        <template v-if="mode === 'auto'">
          <el-form-item label="分类">
            <el-tree-select v-model="form.categoryId" :data="categoryTree"
              :props="{ label: 'name', children: 'children' }" node-key="id" value-key="id" placeholder="选择分类（可选）" clearable check-strictly />
          </el-form-item>
          <el-divider>组卷规则</el-divider>
          <div v-for="(rule, idx) in autoRules" :key="idx" class="rule-row">
            <el-select v-model="rule.questionType" placeholder="题型" style="width:120px">
              <el-option label="单选题" :value="1" /><el-option label="多选题" :value="2" />
              <el-option label="判断题" :value="3" /><el-option label="填空题" :value="4" /><el-option label="简答题" :value="5" />
            </el-select>
            <el-select v-model="rule.difficulty" placeholder="难度" style="width:100px">
              <el-option label="简单" :value="1" /><el-option label="中等" :value="2" /><el-option label="困难" :value="3" />
            </el-select>
            <el-input-number v-model="rule.count" :min="1" placeholder="数量" style="width:120px" />
            <el-input-number v-model="rule.scorePerQuestion" :min="1" placeholder="每题分值" style="width:140px" />
            <el-button type="danger" @click="autoRules.splice(idx, 1)" :disabled="autoRules.length <= 1">删除</el-button>
          </div>
          <el-button @click="autoRules.push({ questionType: 1, difficulty: 1, count: 5, scorePerQuestion: 2 })" style="margin-top:10px">添加规则</el-button>
        </template>

        <!-- 手动组卷模式 -->
        <template v-if="mode === 'manual'">
          <el-divider>选择题目</el-divider>
          <el-form :inline="true">
            <el-form-item>
              <el-tree-select v-model="questionQuery.categoryId" :data="categoryTree"
                :props="{ label: 'name', children: 'children' }" node-key="id" value-key="id" placeholder="分类" clearable check-strictly />
            </el-form-item>
            <el-form-item>
              <el-select v-model="questionQuery.questionType" placeholder="题型" clearable>
                <el-option label="单选" :value="1" /><el-option label="多选" :value="2" /><el-option label="判断" :value="3" />
                <el-option label="填空" :value="4" /><el-option label="简答" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item><el-button type="primary" @click="searchQuestions">搜索</el-button></el-form-item>
          </el-form>

          <el-table :data="availableQuestions" max-height="300" stripe size="small">
            <el-table-column prop="content" label="题干" show-overflow-tooltip />
            <el-table-column label="题型" width="70">
              <template #default="{ row }">{{ typeLabels[row.questionType] }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="addQuestion(row)">添加</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-divider>已选题目（{{ selectedQuestions.length }}题，总分{{ totalScore }}分）</el-divider>
          <el-table :data="selectedQuestions" size="small">
            <el-table-column type="index" label="#" width="50" />
            <el-table-column prop="content" label="题干" show-overflow-tooltip />
            <el-table-column label="分值" width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.score" :min="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button size="small" type="danger" @click="selectedQuestions.splice($index, 1)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>

        <el-form-item style="margin-top: 20px">
          <el-button type="primary" @click="handleSubmit" :loading="submitting">保存试卷</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, computed, onMounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { createPaper, autoComposePaper } from '@/api/paper'
  import { getCategoryTree, getQuestionList } from '@/api/question'

  const route = useRoute()
  const router = useRouter()
  const mode = ref((route.query.mode as string) || 'manual')
  const submitting = ref(false)
  const categoryTree = ref<any[]>([])
  const typeLabels: Record<number, string> = { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }

  const form = reactive({ title: '', passScore: 60, categoryId: undefined as number | undefined })
  const autoRules = ref([{ questionType: 1, difficulty: 1, count: 10, scorePerQuestion: 2 }])

  const questionQuery = reactive({ categoryId: undefined as number | undefined, questionType: undefined as number | undefined })
  const availableQuestions = ref<any[]>([])
  const selectedQuestions = ref<any[]>([])
  const totalScore = computed(() => selectedQuestions.value.reduce((sum, q) => sum + (q.score || 0), 0))

  async function searchQuestions() {
    const res: any = await getQuestionList({ ...questionQuery, page: 1, size: 100, status: 1 })
    availableQuestions.value = res.data.records
  }

  function addQuestion(q: any) {
    if (selectedQuestions.value.find((s) => s.id === q.id)) {
      ElMessage.warning('该题目已添加')
      return
    }
    selectedQuestions.value.push({ ...q, score: 2 })
  }

  async function handleSubmit() {
    if (!form.title.trim()) { ElMessage.warning('请输入试卷名称'); return }
    submitting.value = true
    try {
      if (mode.value === 'auto') {
        await autoComposePaper({ title: form.title, passScore: form.passScore, categoryId: form.categoryId, rules: autoRules.value })
      } else {
        if (selectedQuestions.value.length === 0) { ElMessage.warning('请至少选择一道题目'); return }
        await createPaper({
          title: form.title,
          passScore: form.passScore,
          questions: selectedQuestions.value.map((q, i) => ({ questionId: q.id, score: q.score, sort: i })),
        })
      }
      ElMessage.success('试卷创建成功')
      router.push('/paper/list')
    } finally { submitting.value = false }
  }

  onMounted(async () => {
    const res: any = await getCategoryTree()
    categoryTree.value = res.data
  })
</script>

<style scoped>
  .rule-row { display: flex; gap: 10px; margin-bottom: 10px; align-items: center; }
</style>
