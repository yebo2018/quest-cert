import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, getMeApi, type LoginParams } from '@/api/auth'
import router from '@/router'

export interface UserInfo {
  id: number | null
  username: string
  nickname: string
  roles: string[]
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo>({
    id: null,
    username: '',
    nickname: '',
    roles: [],
  })

  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info: UserInfo) {
    userInfo.value = info
  }

  function clearAuth() {
    token.value = ''
    userInfo.value = { id: null, username: '', nickname: '', roles: [] }
    localStorage.removeItem('token')
  }

  async function login(params: LoginParams) {
    const res: any = await loginApi(params)
    setToken(res.data.token)
    setUserInfo(res.data.userInfo)
    return res
  }

  async function fetchUserInfo() {
    try {
      const res: any = await getMeApi()
      setUserInfo(res.data)
      return res.data
    } catch {
      clearAuth()
      router.push('/login')
    }
  }

  function logout() {
    clearAuth()
    router.push('/login')
  }

  function hasRole(role: string): boolean {
    return userInfo.value.roles.includes(role)
  }

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    clearAuth,
    login,
    fetchUserInfo,
    logout,
    hasRole,
  }
})
