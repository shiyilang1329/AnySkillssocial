const request = require('../../utils/request.js')

Page({
  data: {
    amounts: [100, 200, 500, 1000],
    amount: 100,
    payMethod: 'wechat',
    submitting: false
  },

  pickAmount(e) {
    this.setData({ amount: Number(e.currentTarget.dataset.amount) })
  },

  onAmountInput(e) {
    this.setData({ amount: e.detail.value })
  },

  selectPay(e) {
    this.setData({ payMethod: e.currentTarget.dataset.method })
  },

  submit() {
    const amount = Number(this.data.amount)
    if (!amount || amount <= 0) {
      wx.showToast({ title: '请输入充值金额', icon: 'none' })
      return
    }
    this.setData({ submitting: true })
    request.post(`/api/account/recharge?amount=${amount}&method=${this.data.payMethod}`)
      .then(() => {
        wx.showToast({ title: '充值成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      })
      .catch(err => wx.showToast({ title: err.msg || '充值失败', icon: 'none' }))
      .finally(() => this.setData({ submitting: false }))
  }
})
