import request from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
}

export interface AdminLoginParams {
  username: string
  password: string
  secretKey: string
}

export interface RegisterParams {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
}

export interface ChangePasswordParams {
  oldPassword: string
  newPassword: string
}

export function loginApi(data: LoginParams) {
  return request.post('/auth/login', data)
}

export function adminLoginApi(data: AdminLoginParams) {
  return request.post('/auth/admin-login', data)
}

export function registerApi(data: RegisterParams) {
  return request.post('/auth/register', data)
}

export function getMeApi() {
  return request.get('/auth/me')
}

export function changePasswordApi(data: ChangePasswordParams) {
  return request.put('/auth/password', data)
}

export function refreshTokenApi() {
  return request.post('/auth/refresh')
}
