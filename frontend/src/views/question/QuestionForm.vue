<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
    <el-form-item label="分类" prop="categoryId">
      <el-tree-select
        v-model="form.categoryId"
        :data="categoryTree"
        :props="{ label: 'name', children: 'children' }" node-key="id" value-key="id"
        placeholder="选择分类"
        check-strictly
      />
    </el-form-item>
    <el-form-item label="题型" prop="questionType">
      <el-select v-model="form.questionType" @change="onTypeChange">
        <el-option label="单选题" :value="1" />
        <el-option label="多选题" :value="2" />
        <el-option label="判断题" :value="3" />
        <el-option label="填空题" :value="4" />
        <el-option label="简答题" :value="5" />
      </el-select>
    </el-form-item>
    <el-form-item label="难度" prop="difficulty">
      <el-select v-model="form.difficulty">
        <el-option label="简单" :value="1" />
        <el-option label="中等" :value="2" />
        <el-option label="困难" :value="3" />
      </el-select>
    </el-form-item>
    <el-form-item label="题干" prop="content">
      <el-input v-model="form.content" type="textarea" :rows="3" />
    </el-form-item>

    <!-- 选择题选项 -->
    <template v-if="form.questionType === 1 || form.questionType === 2">
      <el-form-item v-for="(opt, idx) in form.options" :key="idx" :label="'选项' + opt.optionLabel">
        <el-input v-model="opt.optionContent" style="flex:1">
          <template #append>
            <el-button @click="removeOption(idx)" :disabled="form.options.length <= 2">删除</el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item>
        <el-button @click="addOption" :disabled="form.options.length >= 6">添加选项</el-button>
      </el-form-item>
    </template>

    <el-form-item label="答案" prop="answer">
      <template v-if="form.questionType === 1">
        <el-select v-model="form.answer" placeholder="选择正确答案">
          <el-option v-for="opt in form.options" :key="opt.optionLabel" :label="opt.optionLabel" :value="opt.optionLabel" />
        </el-select>
      </template>
      <template v-else-if="form.questionType === 2">
        <el-select v-model="multiAnswer" multiple placeholder="选择正确答案（多选）">
          <el-option v-for="opt in form.options" :key="opt.optionLabel" :label="opt.optionLabel" :value="opt.optionLabel" />
        </el-select>
      </template>
      <template v-else-if="form.questionType === 3">
        <el-select v-model="form.answer">
          <el-option label="正确" value="TRUE" />
          <el-option label="错误" value="FALSE" />
        </el-select>
      </template>
      <template v-else>
        <el-input v-model="form.answer" type="textarea" :rows="2" placeholder="填写标准答案" />
      </template>
    </el-form-item>

    <el-form-item label="解析">
      <el-input v-model="form.analysis" type="textarea" :rows="2" />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
      <el-button @click="$emit('cancel')">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
  import { ref, reactive, watch, onMounted } from 'vue'
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage } from 'element-plus'
  import { createQuestion, updateQuestion, getQuestionDetail } from '@/api/question'

  const props = defineProps<{ id: number | null; categoryTree: any[] }>()
  const emit = defineEmits(['success', 'cancel'])

  const formRef = ref<FormInstance>()
  const submitting = ref(false)
  const labels = ['A', 'B', 'C', 'D', 'E', 'F']

  const form = reactive({
    categoryId: undefined as number | undefined,
    questionType: 1,
    difficulty: 1,
    content: '',
    answer: '',
    analysis: '',
    options: [
      { optionLabel: 'A', optionContent: '' },
      { optionLabel: 'B', optionContent: '' },
      { optionLabel: 'C', optionContent: '' },
      { optionLabel: 'D', optionContent: '' },
    ],
  })

  const multiAnswer = ref<string[]>([])
  watch(multiAnswer, (val) => { form.answer = val.join(',') })

  const rules: FormRules = {
    categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
    questionType: [{ required: true, message: '请选择题型', trigger: 'change' }],
    difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }],
    content: [{ required: true, message: '请输入题干', trigger: 'blur' }],
    answer: [{ required: true, message: '请填写答案', trigger: 'blur' }],
  }

  function onTypeChange() {
    form.answer = ''
    multiAnswer.value = []
    if (form.questionType === 1 || form.questionType === 2) {
      if (form.options.length === 0) {
        form.options = labels.slice(0, 4).map((l) => ({ optionLabel: l, optionContent: '' }))
      }
    }
  }

  function addOption() {
    const nextLabel = labels[form.options.length]
    if (nextLabel) form.options.push({ optionLabel: nextLabel, optionContent: '' })
  }

  function removeOption(idx: number) {
    form.options.splice(idx, 1)
    form.options.forEach((opt, i) => { opt.optionLabel = labels[i] })
  }

  async function handleSubmit() {
    if (!formRef.value) return
    await formRef.value.validate(async (valid) => {
      if (!valid) return
      submitting.value = true
      try {
        const data: any = { ...form }
        if (form.questionType !== 1 && form.questionType !== 2) {
          data.options = []
        }
        if (props.id) {
          await updateQuestion(props.id, data)
          ElMessage.success('更新成功')
        } else {
          await createQuestion(data)
          ElMessage.success('创建成功')
        }
        emit('success')
      } finally {
        submitting.value = false
      }
    })
  }

  onMounted(async () => {
    if (props.id) {
      const res: any = await getQuestionDetail(props.id)
      const q = res.data
      form.categoryId = q.categoryId
      form.questionType = q.questionType
      form.difficulty = q.difficulty
      form.content = q.content
      form.answer = q.answer
      form.analysis = q.analysis || ''
      form.options = q.options?.map((o: any) => ({ optionLabel: o.optionLabel, optionContent: o.optionContent })) || []
      if (q.questionType === 2) {
        multiAnswer.value = q.answer.split(',')
      }
    }
  })
</script>
