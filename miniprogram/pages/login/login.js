const { request } = require('../../utils/request')
const app = getApp()

Page({
  data: {
    mode: 'login',
    form: { username: '', password: '' },
    regForm: { username: '', password: '', nickname: '', phone: '' },
    loading: false
  },

  onInput(e) { this.setData({ [`form.${e.currentTarget.dataset.field}`]: e.detail.value }) },
  onRegInput(e) { this.setData({ [`regForm.${e.currentTarget.dataset.field}`]: e.detail.value }) },
  switchToRegister() { this.setData({ mode: 'register' }) },
  switchToLogin() { this.setData({ mode: 'login' }) },

  async handleLogin() {
    const { username, password } = this.data.form
    if (!username || !password) { wx.showToast({ title: '请填写完整', icon: 'none' }); return }
    this.setData({ loading: true })
    try {
      // 先尝试普通登录
      const res = await request('/login', { method: 'POST', data: { username, password } })
      this.saveTokenAndRedirect(res.data)
    } catch (e) {} finally { this.setData({ loading: false }) }
  },

  async handleWechatLogin() {
    wx.login({
      success: async (loginRes) => {
        try {
          const res = await request('/login', { method: 'POST', data: { code: loginRes.code } })
          this.saveTokenAndRedirect(res.data)
        } catch (e) {
          if (e.message && e.message.includes('未绑定')) {
            this.setData({ mode: 'register' })
            wx.showToast({ title: '请先注册绑定', icon: 'none' })
          }
        }
      }
    })
  },

  async handleRegister() {
    const { username, password, nickname, phone } = this.data.regForm
    if (!username || !password) { wx.showToast({ title: '请填写用户名和密码', icon: 'none' }); return }
    if (password.length < 6) { wx.showToast({ title: '密码至少6位', icon: 'none' }); return }
    this.setData({ loading: true })
    try {
      wx.login({
        success: async (loginRes) => {
          const res = await request('/register', {
            method: 'POST',
            data: { code: loginRes.code, username, password, nickname, phone }
          })
          this.saveTokenAndRedirect(res.data)
        }
      })
    } catch (e) {} finally { this.setData({ loading: false }) }
  },

  saveTokenAndRedirect(data) {
    app.globalData.token = data.token
    wx.setStorageSync('token', data.token)
    wx.setStorageSync('userInfo', data.userInfo)
    wx.switchTab({ url: '/pages/exam-list/exam-list' })
  }
})
