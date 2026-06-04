App({
  globalData: {
    baseUrl: 'https://your-domain.com/api/mini',  // 生产环境替换
    // baseUrl: 'http://localhost:8080/api/mini',  // 开发环境
    token: ''
  },

  onLaunch() {
    this.globalData.token = wx.getStorageSync('token') || ''

    // 检查登录态
    if (!this.globalData.token) {
      wx.redirectTo({ url: '/pages/login/login' })
    }
  }
})
