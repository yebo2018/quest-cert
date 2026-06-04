const { request } = require('../../utils/request')

Page({
  data: { result: { totalScore: 0, paperTotalScore: 0, objectiveScore: 0, subjectiveScore: 0, status: 0, answers: [] } },

  onLoad(options) {
    this.loadResult(options.recordId)
  },

  async loadResult(recordId) {
    try {
      const res = await request(`/records/${recordId}/result`)
      this.setData({ result: res.data })
    } catch (e) {}
  }
})
