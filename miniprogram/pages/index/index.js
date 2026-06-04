const { request } = require('../../utils/request')
const app = getApp()

Page({
  data: { userInfo: {} },

  onShow() {
    const userInfo = wx.getStorageSync('userInfo') || {}
    this.setData({ userInfo })
    // 刷新用户信息
    this.refreshUserInfo()
  },

  async refreshUserInfo() {
    if (!app.globalData.token) return
    try {
      const res = await request('/user/info')
      this.setData({ userInfo: res.data })
      wx.setStorageSync('userInfo', res.data)
    } catch (e) {}
  },

  goTo(e) {
    wx.navigateTo({ url: e.currentTarget.dataset.url })
  },

  showChangePwd() {
    wx.showModal({
      title: '修改密码',
      editable: true,
      placeholderText: '请输入新密码',
      success: async (res) => {
        if (res.confirm && res.content) {
          // 小程序 showModal 不支持多输入，简化为只输入新密码
          // 实际建议做独立页面
          wx.showToast({ title: '请在网页端修改密码', icon: 'none' })
        }
      }
    })
  },

  showAbout() {
    wx.showModal({
      title: 'Quest-Cert',
      content: '认证在线考试系统 v1.0\n支持在线考试、自动评分、错题复习',
      showCancel: false
    })
  },

  logout() {
    wx.showModal({
      title: '确认退出',
      content: '确定退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          app.globalData.token = ''
          wx.redirectTo({ url: '/pages/login/login' })
        }
      }
    })
  }
})
