import request from '@/utils/request'

export interface BackupRecord {
  id: number
  fileName: string
  filePath: string
  fileSize: number
  triggerType: string
  status: number
  errorMsg?: string
  operator?: string
  createTime: string
}

export function createBackupApi() {
  return request.post('/admin/backup')
}

export function getBackupListApi() {
  return request.get('/admin/backup')
}

export function deleteBackupApi(id: number) {
  return request.delete(`/admin/backup/${id}`)
}
