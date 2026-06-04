const { request } = require('../../utils/request')
Page({
  data: {
    recordId: 0, examTitle: '', questions: [], answers: {},
    currentIdx: 0, currentQuestion: null, remainingSeconds: 0, formatTime: '00:00',
    tfOptions: [{ optionLabel: 'TRUE', optionContent: '正确' }, { optionLabel: 'FALSE', optionContent: '错误' }]
  },
  timer: null,

  onLoad(options) {
    this.setData({ recordId: Number(options.recordId) })
    this.loadExam()
  },

  async loadExam() {
    const res = await request(`/records/${this.data.recordId}/take`)
    const d = res.data
    const answers = {}
    ;(d.savedAnswers || []).forEach(a => { answers[a.questionId] = a.answer })
    this.setData({
      examTitle: d.examTitle, questions: d.questions, answers,
      currentQuestion: d.questions[0]
    })
    // 倒计时
    const deadline = new Date(d.deadline).getTime()
    this.timer = setInterval(() => {
      const remaining = Math.max(0, Math.floor((deadline - Date.now()) / 1000))
      const m = Math.floor(remaining / 60), s = remaining % 60
      this.setData({ remainingSeconds: remaining, formatTime: `${m}:${s < 10 ? '0' : ''}${s}` })
      if (remaining <= 0) { clearInterval(this.timer); this.submitExam() }
    }, 1000)
  },

  onRadioChange(e) { this.saveAnswer(e.detail.value) },
  onCheckChange(e) { this.saveAnswer(e.detail.value.sort().join(',')) },
  onTextInput(e) { this.saveAnswer(e.detail.value) },

  async saveAnswer(answer) {
    const qid = this.data.currentQuestion.questionId
    const answers = { ...this.data.answers, [qid]: answer }
    this.setData({ answers })
    await request(`/records/${this.data.recordId}/answers`, { method: 'POST', data: { questionId: qid, answer } })
  },

  prevQuestion() { const idx = this.data.currentIdx - 1; this.setData({ currentIdx: idx, currentQuestion: this.data.questions[idx] }) },
  nextQuestion() { const idx = this.data.currentIdx + 1; this.setData({ currentIdx: idx, currentQuestion: this.data.questions[idx] }) },

  submitExam() {
    wx.showModal({
      title: '确认交卷', content: '交卷后不可修改，确定吗？',
      success: async (res) => {
        if (res.confirm) {
          await request(`/records/${this.data.recordId}/submit`, { method: 'POST' })
          clearInterval(this.timer)
          wx.redirectTo({ url: `/pages/exam-result/exam-result?recordId=${this.data.recordId}` })
        }
      }
    })
  },

  onUnload() { if (this.timer) clearInterval(this.timer) },
  onHide() {
    // 切屏检测
    request(`/records/${this.data.recordId}/switch`, { method: 'POST' }).then(res => {
      if (res.data && res.data.forceSubmit) {
        wx.showToast({ title: '切屏超限，已强制交卷', icon: 'none' })
        wx.redirectTo({ url: `/pages/exam-result/exam-result?recordId=${this.data.recordId}` })
      }
    })
  }
})
