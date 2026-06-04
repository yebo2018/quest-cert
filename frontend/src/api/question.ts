import request from '@/utils/request'

// 分类 API
export function getCategoryTree() {
  return request.get('/question/categories/tree')
}

export function createCategory(data: { name: string; parentId?: number; sort?: number }) {
  return request.post('/question/categories', data)
}

export function updateCategory(id: number, data: { name: string; sort?: number }) {
  return request.put(`/question/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete(`/question/categories/${id}`)
}

// 题目 API
export interface QuestionQueryParams {
  page?: number
  size?: number
  categoryId?: number
  questionType?: number
  difficulty?: number
  status?: number
  keyword?: string
}

export interface QuestionOption {
  optionLabel: string
  optionContent: string
}

export interface QuestionForm {
  categoryId: number
  questionType: number
  difficulty: number
  content: string
  answer: string
  analysis?: string
  options?: QuestionOption[]
}

export function getQuestionList(params: QuestionQueryParams) {
  return request.get('/question/questions', { params })
}

export function getQuestionDetail(id: number) {
  return request.get(`/question/questions/${id}`)
}

export function createQuestion(data: QuestionForm) {
  return request.post('/question/questions', data)
}

export function updateQuestion(id: number, data: QuestionForm) {
  return request.put(`/question/questions/${id}`, data)
}

export function deleteQuestion(id: number) {
  return request.delete(`/question/questions/${id}`)
}

export function toggleQuestionStatus(id: number, status: number) {
  return request.put(`/question/questions/${id}/status`, { status })
}

export function importQuestions(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/question/questions/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
