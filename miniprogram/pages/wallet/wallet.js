const { request } = require('../../utils/request')

Page({
  data: {
    balance: '0.00',
    rechargeAmount: 100,
    customAmount: '',
    loading: false,
    orders: [],
    statusMap: { 0: '待支付', 1: '已完成', 2: '已退款', 3: '已取消' }
  },

  onShow() { this.loadData() },

  async loadData() {
    try {
      const [walletRes, orderRes] = await Promise.all([
        request('/my/wallet'),
        request('/my/orders?page=1&size=20')
      ])
      this.setData({
        balance: Number(walletRes.data.balance).toFixed(2),
        orders: orderRes.data.records || []
      })
    } catch (e) {}
  },

  selectAmount(e) {
    this.setData({ rechargeAmount: e.currentTarget.dataset.amount, customAmount: '' })
  },

  onCustomAmount(e) {
    const val = parseFloat(e.detail.value)
    if (val > 0) this.setData({ rechargeAmount: val, customAmount: e.detail.value })
  },

  async handleRecharge() {
    if (!this.data.rechargeAmount || this.data.rechargeAmount <= 0) {
      wx.showToast({ title: '请选择充值金额', icon: 'none' }); return
    }
    this.setData({ loading: true })
    try {
      await request('/my/recharge', {
        method: 'POST',
        data: { amount: this.data.rechargeAmount, channel: 'BALANCE' }
      })
      wx.showToast({ title: '充值成功', icon: 'success' })
      this.loadData()
    } catch (e) {} finally { this.setData({ loading: false }) }
  }
})
