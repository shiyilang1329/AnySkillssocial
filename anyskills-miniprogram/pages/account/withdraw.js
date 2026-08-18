const request = require('../../utils/request.js')

Page({
  data: {
    account: {},
    accountType: 1,
    realName: '',
    accountNo: '',
    amount: '',
    amountLabel: '提现金额',
    amountPlaceholder: '请输入提现金额',
    accountHint: '现金提现免手续费，申请后由平台审核处理。每日最多提交 3 次。',
    feeText: '0.00',
    actualAmountText: '0.00',
    showEstimate: false,
    submitting: false
  },

  onLoad() {
    this.loadAccount()
  },

  loadAccount() {
    request.get('/api/account/info').then(account => {
      account.cashBalance = Number(account.cashBalance || 0)
      account.frozenBalance = Number(account.frozenBalance || 0)
      account.pointBalance = Number(account.pointBalance || 0)
      account.cashBalanceText = formatAmount(account.cashBalance)
      account.frozenBalanceText = formatAmount(account.frozenBalance)
      account.pointBalanceText = formatAmount(account.pointBalance)
      this.setData({ account }, () => this.updateEstimate(this.data.amount))
    })
  },

  selectAccountType(e) {
    const accountType = Number(e.currentTarget.dataset.type)
    this.setData({ accountType }, () => {
      this.updateAccountTypeCopy()
      this.updateEstimate(this.data.amount)
    })
  },

  goRecords() {
    wx.navigateTo({ url: '/pages/account/withdraw-list' })
  },

  onNameInput(e) { this.setData({ realName: e.detail.value }) },
  onAccountInput(e) { this.setData({ accountNo: e.detail.value }) },
  onAmountInput(e) {
    const amount = e.detail.value
    this.setData({ amount }, () => this.updateEstimate(amount))
  },

  updateAccountTypeCopy() {
    const isPoints = this.data.accountType === 2
    this.setData({
      amountLabel: isPoints ? '提现积分' : '提现金额',
      amountPlaceholder: isPoints ? '请输入提现积分' : '请输入提现金额',
      accountHint: isPoints
        ? '1 积分 = 1 元，满 100 分可提现；手续费为兑换金额的 10%。每日最多提交 3 次。'
        : '现金提现免手续费，申请后由平台审核处理。每日最多提交 3 次。'
    })
  },

  updateEstimate(rawAmount) {
    const amount = Number(rawAmount)
    if (!Number.isFinite(amount) || amount <= 0) {
      this.setData({ feeText: '0.00', actualAmountText: '0.00', showEstimate: false })
      return
    }
    const fee = this.data.accountType === 2 ? amount * 0.1 : 0
    this.setData({
      feeText: formatAmount(fee),
      actualAmountText: formatAmount(Math.max(0, amount - fee)),
      showEstimate: true
    })
  },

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
    if (!Number.isFinite(value) || value <= 0) {
      wx.showToast({ title: `请输入${accountType === 2 ? '提现积分' : '提现金额'}`, icon: 'none' })
      return
    }
    if (!/^\d+(\.\d{1,2})?$/.test(String(amount).trim())) {
      wx.showToast({ title: '最多保留2位小数', icon: 'none' })
      return
    }
    if (accountType === 2 && value < 100) {
      wx.showToast({ title: '积分满100分可提现', icon: 'none' })
      return
    }

    const balance = accountType === 2
      ? Number(this.data.account.pointBalance || 0)
      : Number(this.data.account.cashBalance || 0)
    if (value > balance) {
      wx.showToast({
        title: accountType === 2 ? '积分余额不足' : '现金可用余额不足',
        icon: 'none'
      })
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
      .catch(() => {
        this.setData({ submitting: false })
        // request.js 已展示接口错误，这里只恢复提交状态，避免重复弹窗。
      })
  }
})

function formatAmount(value) {
  const amount = Number(value)
  return Number.isFinite(amount) ? amount.toFixed(2) : '0.00'
}
