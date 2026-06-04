const { request } = require('../../utils/request')

Page({
  data: {
    questions: [],
    typeMap: { 1: '单选', 2: '多选', 3: '判断', 4: '填空', 5: '简答' }
  },

  onShow() { this.loadData() },

  async loadData() {
    try {
      const res = await request('/my/wrong-questions')
      this.setData({ questions: res.data || [] })
    } catch (e) {}
  }
})
