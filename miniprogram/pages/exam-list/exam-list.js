const { request } = require('../../utils/request')

Page({
  data: { exams: [] },

  onShow() { this.loadData() },

  async loadData() {
    try {
      const [examRes, orderRes] = await Promise.all([
        request('/exams/available'),
        request('/my/orders?page=1&size=100')
      ])

      const purchasedExamIds = new Set()
      ;(orderRes.data.records || []).forEach(o => {
        if (o.orderType === 2 && o.status === 1 && o.examId) purchasedExamIds.add(o.examId)
      })

      const exams = (examRes.data || []).map(e => ({
        ...e,
        purchased: purchasedExamIds.has(e.id)
      }))
      this.setData({ exams })
    } catch (e) {
      console.error(e)
    }
  },

  async handlePurchase(e) {
    const exam = e.currentTarget.dataset.exam
    wx.showModal({
      title: '确认购买',
      content: `购买「${exam.title}」需要 ¥${exam.price}，将从余额扣除。`,
      success: async (res) => {
        if (!res.confirm) return
        try {
          await request('/my/purchase', { method: 'POST', data: { examId: exam.id, channel: 'BALANCE' } })
          wx.showToast({ title: '购买成功', icon: 'success' })
          this.loadData()
        } catch (e) {}
      }
    })
  },

  async handleStart(e) {
    const exam = e.currentTarget.dataset.exam
    try {
      const res = await request(`/exams/${exam.id}/start`, { method: 'POST' })
      wx.navigateTo({ url: `/pages/exam-take/exam-take?recordId=${res.data.recordId}` })
    } catch (e) {}
  }
})
