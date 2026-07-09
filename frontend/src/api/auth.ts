import request from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
  /** 验证码 ID（仅当该 IP 触发验证码要求时需要） */
  captchaId?: string
  /** 验证码答案 */
  captchaCode?: string
}

export interface AdminLoginParams {
  username: string
  password: string
  secretKey: string
  captchaId?: string
  captchaCode?: string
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

export interface CaptchaResult {
  captchaId: string
  imageBase64: string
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

/** 获取一张图形验证码（返回 captchaId + base64 图片） */
export function getCaptchaApi() {
  return request.get('/auth/captcha')
}

/** 查询当前客户端 IP 是否已被要求输入验证码 */
export function captchaRequiredApi() {
  return request.get('/auth/captcha/required')
}
