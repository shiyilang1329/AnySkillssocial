const request = require('../../utils/request.js')

Page({
  data: {
    status: {},
    loading: false,
    plans: [
      {
        id: 1,
        name: '白银会员',
        subtitle: 'VIP 会员特权，尊享超值体验',
        price: '68/月',
        priceValue: 68,
        theme: 'silver',
        rights: ['服务广场无限浏览', '联系方式解锁资格 1 次', '通用权益 5 次', '会员身份标签']
      },
      {
        id: 2,
        name: '黄金会员',
        subtitle: '限时优惠，尊享高级权益',
        price: '128/月',
        priceValue: 128,
        theme: 'gold',
        rights: ['服务广场无限浏览', '联系方式解锁资格 10 次', '通用权益 30 次', '置顶发布资格 1 次']
      },
      {
        id: 3,
        name: '黑金会员',
        subtitle: '尊享权益，无限荣耀，畅享专区',
        price: '2999/永久',
        priceValue: 2999,
        theme: 'black',
        rights: ['服务广场无限浏览', '联系方式无限解锁', '通用权益无限', '名人服务专区', '专属客服 VIP 通道', '私人定制服务']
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
    return {
      ...status,
      headTheme: themes[status.memberLevel] || 'default',
      expireText: status.permanent
        ? '永久有效'
        : expireTime
          ? `有效期至 ${expireTime}`
          : '暂未开通会员'
    }
  }
})
