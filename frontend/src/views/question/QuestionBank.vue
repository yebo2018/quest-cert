<template>
  <div class="question-bank">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>题库管理</span>
          <div>
            <el-button type="success" @click="handleImport">导入</el-button>
            <el-button type="warning" @click="handleExport">导出</el-button>
            <el-button type="primary" @click="showCreateForm">新增题目</el-button>
          </div>
        </div>
      </template>

      <!-- 筛选栏 -->
      <el-form :inline="true" class="search-form">
        <el-form-item>
          <el-tree-select
            v-model="query.categoryId"
            :data="categoryTree"
            :props="{ label: 'name', children: 'children' }" node-key="id" value-key="id"
            placeholder="选择分类"
            clearable
            check-strictly
          />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.questionType" placeholder="题型" clearable>
            <el-option label="单选题" :value="1" />
            <el-option label="多选题" :value="2" />
            <el-option label="判断题" :value="3" />
            <el-option label="填空题" :value="4" />
            <el-option label="简答题" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.difficulty" placeholder="难度" clearable>
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索题干" clearable @keyup.enter="loadQuestions" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadQuestions">搜索</el-button>
        </el-form-item>
      </el-form>

      <!-- 题目列表 -->
      <el-table :data="questionList" v-loading="loading" stripe>
        <el-table-column prop="content" label="题干" show-overflow-tooltip min-width="200" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column label="题型" width="80">
          <template #default="{ row }">{{ typeLabels[row.questionType] }}</template>
        </el-table-column>
        <el-table-column label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="diffColors[row.difficulty]" size="small">{{ diffLabels[row.difficulty] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" @change="handleToggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="showEditForm(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        class="pagination"
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadQuestions"
        @current-change="loadQuestions"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="formVisible" :title="editingId ? '编辑题目' : '新增题目'" width="700px" destroy-on-close>
      <QuestionForm
        :id="editingId"
        :category-tree="categoryTree"
        @success="onFormSuccess"
        @cancel="formVisible = false"
      />
    </el-dialog>

    <!-- 导入对话框 -->
    <input ref="importInput" type="file" accept=".xlsx,.xls" style="display:none" @change="onFileSelected" />
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import {
    getCategoryTree,
    getQuestionList,
    deleteQuestion,
    toggleQuestionStatus,
    importQuestions,
  } from '@/api/question'
  import QuestionForm from './QuestionForm.vue'

  const typeLabels: Record<number, string> = { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }
  const diffLabels: Record<number, string> = { 1: '简单', 2: '中等', 3: '困难' }
  const diffColors: Record<number, 'success' | 'warning' | 'danger'> = { 1: 'success', 2: 'warning', 3: 'danger' }

  const loading = ref(false)
  const categoryTree = ref<any[]>([])
  const questionList = ref<any[]>([])
  const total = ref(0)
  const query = reactive({ page: 1, size: 10, categoryId: undefined as number | undefined, questionType: undefined as number | undefined, difficulty: undefined as number | undefined, keyword: '' })

  const formVisible = ref(false)
  const editingId = ref<number | null>(null)
  const importInput = ref<HTMLInputElement>()

  async function loadCategories() {
    const res: any = await getCategoryTree()
    categoryTree.value = res.data
  }

  async function loadQuestions() {
    loading.value = true
    try {
      const res: any = await getQuestionList(query)
      questionList.value = res.data.records
      total.value = res.data.total
    } finally {
      loading.value = false
    }
  }

  function showCreateForm() {
    editingId.value = null
    formVisible.value = true
  }

  function showEditForm(row: any) {
    editingId.value = row.id
    formVisible.value = true
  }

  function onFormSuccess() {
    formVisible.value = false
    loadQuestions()
  }

  async function handleToggleStatus(row: any) {
    await toggleQuestionStatus(row.id, row.status === 1 ? 0 : 1)
    loadQuestions()
  }

  async function handleDelete(row: any) {
    await ElMessageBox.confirm('确定删除该题目吗？', '确认', { type: 'warning' })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    loadQuestions()
  }

  function handleImport() {
    importInput.value?.click()
  }

  async function onFileSelected(e: Event) {
    const file = (e.target as HTMLInputElement).files?.[0]
    if (!file) return
    try {
      const res: any = await importQuestions(file)
      ElMessage.success(`导入成功 ${res.data.success} 题`)
      if (res.data.errors?.length) {
        ElMessage.warning(`${res.data.errors.length} 行有错误`)
      }
      loadQuestions()
    } finally {
      if (importInput.value) importInput.value.value = ''
    }
  }

  function handleExport() {
    const params = new URLSearchParams()
    if (query.categoryId) params.append('categoryId', String(query.categoryId))
    if (query.questionType) params.append('questionType', String(query.questionType))
    if (query.difficulty) params.append('difficulty', String(query.difficulty))
    const token = localStorage.getItem('token')
    window.open(`/api/question/questions/export?${params.toString()}&token=${token}`)
  }

  onMounted(() => {
    loadCategories()
    loadQuestions()
  })
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .search-form { margin-bottom: 16px; }
  .pagination { margin-top: 16px; justify-content: flex-end; }
</style>
