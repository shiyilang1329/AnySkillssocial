const request = require('../../utils/request.js')

Page({
  data: {
    status: {},
    loading: false,
    // 黄金会员尊享权益矩阵（6 宫格）
    privileges: [
      { icon: '👁️', name: '浏览不限', desc: '服务广场随心看' },
      { icon: '🎫', name: '通用 30/月', desc: '解锁联系方式' },
      { icon: '🚀', name: '优先曝光', desc: '需求服务靠前' },
      { icon: '📌', name: '置顶 1 次', desc: '每月优先展示' },
      { icon: '⭐', name: '达人专区', desc: '专属才艺圈' },
      { icon: '🎧', name: '专属客服', desc: 'VIP 通道' }
    ],
    plans: [
      {
        id: 1,
        name: '白银会员',
        subtitle: '基础畅享',
        price: '68/月',
        priceValue: 68,
        theme: 'silver',
        rights: ['浏览次数不限', '通用权益 5 次/月', '会员身份标识']
      },
      {
        id: 2,
        name: '黄金会员',
        subtitle: '达人专区 · 优先曝光',
        price: '128/月',
        priceValue: 128,
        theme: 'gold',
        rights: ['浏览次数不限', '通用权益 30 次/月', '达人专区 / 优先曝光', '置顶 1 次/月']
      },
      {
        id: 3,
        name: '黑金会员',
        subtitle: '永久尊享 · 明星专区',
        price: '2999/永久',
        priceValue: 2999,
        theme: 'black',
        rights: ['浏览 / 通用权益不限', '达人 + 明星专区', '置顶 1 次/日', '1v1 专属客服']
      }
    ]
  },

  onShow() {
    this.loadStatus()
  },

  loadStatus() {
    request.get('/api/member/status')
      .then(status => this.setData({ status: this.formatStatus(status) }))
      .catch(() => {})
  },

  openPlan(e) {
    const plan = this.data.plans.find(item => item.id === e.currentTarget.dataset.id)
    if (!plan || this.data.loading) return

    wx.showModal({
      title: plan.name,
      content: `将从现金账户扣除${plan.priceValue}元开通${plan.name}，确认继续？`,
      success: (res) => {
        if (!res.confirm) return
        this.setData({ loading: true })
        wx.showLoading({ title: '开通中...' })
        request.post(`/api/member/open?level=${plan.id}`)
          .then(status => {
            wx.hideLoading()
            this.setData({ status: this.formatStatus(status), loading: false })
            wx.showToast({ title: '开通成功', icon: 'success' })
          })
          .catch(err => {
            wx.hideLoading()
            this.setData({ loading: false })
            wx.showToast({ title: err.msg || '开通失败', icon: 'none' })
          })
      }
    })
  },

  formatStatus(status = {}) {
    const themes = ['default', 'silver', 'gold', 'black']
    const expireTime = status.memberExpire ? status.memberExpire.replace('T', ' ') : ''
    // 有效期进度（仅非永久会员且存在过期时间时计算）
    let daysLeft = null
    let progressPct = 0
    let progressVisible = false
    if (!status.permanent && status.memberExpire) {
      const exp = new Date(status.memberExpire.replace(/-/g, '/').replace('T', ' '))
      const diff = exp.getTime() - Date.now()
      if (!isNaN(diff)) {
        daysLeft = Math.max(0, Math.ceil(diff / 86400000))
        progressPct = Math.max(6, Math.min(100, Math.round(daysLeft / 90 * 100)))
        progressVisible = true
      }
    }
    return {
      ...status,
      headTheme: themes[status.memberLevel] || 'default',
      expireText: status.permanent
        ? '永久有效'
        : expireTime
          ? `有效期至 ${expireTime}`
          : '暂未开通会员',
      daysLeft,
      progressPct,
      progressVisible
    }
  }
})
