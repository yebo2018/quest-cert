import request from '@/utils/request'

export interface ExamForm {
  title: string
  paperId: number
  startTime: string
  endTime: string
  duration?: number
  maxAttempts?: number
}

export function createExam(data: ExamForm) { return request.post('/exam/exams', data) }
export function getExamList(params: { page?: number; size?: number; keyword?: string }) { return request.get('/exam/exams', { params }) }
export function getAvailableExams() { return request.get('/exam/exams/available') }
export function deleteExam(id: number) { return request.delete(`/exam/exams/${id}`) }

export function startExam(examId: number) { return request.post('/exam/records/start', null, { params: { examId } }) }
export function saveAnswer(recordId: number, data: { questionId: number; answer: string }) { return request.post(`/exam/records/${recordId}/answers`, data) }
export function submitExam(recordId: number) { return request.post(`/exam/records/${recordId}/submit`) }
export function getExamResult(recordId: number) { return request.get(`/exam/records/${recordId}`) }

export function getExamTakeData(recordId: number) { return request.get(`/exam/records/${recordId}/take`) }


export function recordScreenSwitch(recordId: number) { return request.post(`/exam/records/${recordId}/switch`) }

