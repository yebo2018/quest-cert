import request from '@/utils/request'

export function getPendingRecords(examId: number) { return request.get('/exam/grading/records', { params: { examId } }) }
export function gradeRecord(recordId: number, grades: { questionId: number; score: number }[]) { return request.post(`/exam/grading/records/${recordId}/grade`, grades) }
export function getExamStatistics(examId: number) { return request.get(`/exam/statistics/${examId}`) }
export function getMyRecords() { return request.get('/exam/my/records') }
export function getWrongQuestions() { return request.get('/exam/my/wrong-questions') }
