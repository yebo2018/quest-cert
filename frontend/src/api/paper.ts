import request from '@/utils/request'

export interface PaperQuestionItem {
  questionId: number
  score: number
  sort?: number
}

export interface PaperForm {
  title: string
  passScore?: number
  questions: PaperQuestionItem[]
}

export interface AutoComposeRule {
  questionType: number
  difficulty: number
  count: number
  scorePerQuestion: number
}

export interface AutoComposeForm {
  title: string
  passScore?: number
  categoryId?: number
  rules: AutoComposeRule[]
}

export function getPaperList(params: { page?: number; size?: number; status?: number; keyword?: string }) {
  return request.get('/paper/papers', { params })
}

export function getPaperDetail(id: number) {
  return request.get(`/paper/papers/${id}`)
}

export function createPaper(data: PaperForm) {
  return request.post('/paper/papers', data)
}

export function updatePaper(id: number, data: PaperForm) {
  return request.put(`/paper/papers/${id}`, data)
}

export function deletePaper(id: number) {
  return request.delete(`/paper/papers/${id}`)
}

export function copyPaper(id: number) {
  return request.post(`/paper/papers/${id}/copy`)
}

export function autoComposePaper(data: AutoComposeForm) {
  return request.post('/paper/papers/auto', data)
}

export function updatePaperStatus(id: number, status: number) {
  return request.put(`/paper/papers/${id}/status`, { status })
}
