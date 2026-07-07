const request = require('../../utils/request.js')

Page({
  data: {
    account: {},
    accountType: 1,
    realName: '',
    accountNo: '',
    amount: '',
    submitting: false
  },

  onLoad() {
    this.loadAccount()
  },

  loadAccount() {
    request.get('/api/account/info').then(account => {
      account.cashBalance = Math.round(Number(account.cashBalance || 0))
      account.frozenBalance = Math.round(Number(account.frozenBalance || 0))
      this.setData({ account })
    })
  },

  selectAccountType(e) {
    this.setData({ accountType: Number(e.currentTarget.dataset.type) })
  },

  goRecords() {
    wx.navigateTo({ url: '/pages/account/withdraw-list' })
  },

  onNameInput(e) { this.setData({ realName: e.detail.value }) },
  onAccountInput(e) { this.setData({ accountNo: e.detail.value }) },
  onAmountInput(e) { this.setData({ amount: e.detail.value }) },

  submit() {
    const { accountType, realName, accountNo, amount, submitting } = this.data
    const value = Number(amount)

    if (submitting) return
    if (!realName.trim()) {
      wx.showToast({ title: '请填写姓名', icon: 'none' })
      return
    }
    if (!accountNo.trim()) {
      wx.showToast({ title: '请填写收款账号', icon: 'none' })
      return
    }
    if (!value || value <= 0) {
      wx.showToast({ title: '请输入提现金额', icon: 'none' })
      return
    }
    if (accountType === 2 && value < 100) {
      wx.showToast({ title: '积分满100元可提现', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    request.post('/api/account/withdraw', {
      accountType,
      amount: value,
      realName: realName.trim(),
      accountNo: accountNo.trim()
    })
      .then(() => {
        wx.showToast({ title: '已提交申请', icon: 'success' })
        this.setData({ amount: '', submitting: false })
        this.loadAccount()
        setTimeout(() => {
          wx.navigateTo({ url: '/pages/account/withdraw-list' })
        }, 500)
      })
      .catch(err => {
        this.setData({ submitting: false })
        wx.showToast({ title: err && err.msg ? err.msg : '提交失败', icon: 'none' })
      })
  }
})
