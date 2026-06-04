const { request } = require('../../utils/request')

Page({
  data: { records: [] },

  onShow() {
    this.loadRecords()
  },

  async loadRecords() {
    try {
      const res = await request('/my/records')
      this.setData({ records: res.data || [] })
    } catch (e) {}
  },

  viewDetail(e) {
    const { id, status } = e.currentTarget.dataset
    if (status >= 1) {
      wx.navigateTo({ url: `/pages/exam-result/exam-result?recordId=${id}` })
    }
  }
})
