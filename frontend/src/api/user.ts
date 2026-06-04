import request from '@/utils/request'

export interface UserQueryParams {
  page?: number
  size?: number
  keyword?: string
  status?: number
}

export interface CreateUserParams {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
  roleIds: number[]
}

export interface UpdateUserParams {
  nickname?: string
  email?: string
  phone?: string
}

export function getUserListApi(params: UserQueryParams) {
  return request.get('/admin/users', { params })
}

export function createUserApi(data: CreateUserParams) {
  return request.post('/admin/users', data)
}

export function updateUserApi(id: number, data: UpdateUserParams) {
  return request.put(`/admin/users/${id}`, data)
}

export function deleteUserApi(id: number) {
  return request.delete(`/admin/users/${id}`)
}

export function toggleUserStatusApi(id: number, status: number) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function resetPasswordApi(id: number, password: string) {
  return request.put(`/admin/users/${id}/password`, { password })
}

export function assignRolesApi(id: number, roleIds: number[]) {
  return request.put(`/admin/users/${id}/roles`, { roleIds })
}
