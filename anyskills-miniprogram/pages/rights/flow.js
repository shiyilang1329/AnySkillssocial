const request = require('../../utils/request.js')

Page({
  data: {
    tabs: [
      { label: '全部', value: 0 },
      { label: '发布', value: 1 },
      { label: '浏览', value: 2 },
      { label: '解锁', value: 3 },
      { label: '通用', value: 4 },
      { label: '置顶', value: 5 }
    ],
    packages: [
      { id: 1, name: '首购体验包', price: 5, count: 1, desc: '仅限首购' },
      { id: 2, name: '单次权益包', price: 10, count: 1, desc: '日常补充' },
      { id: 3, name: '轻量权益包', price: 50, count: 15, desc: '折合约3.3元/次' },
      { id: 4, name: '超值权益包', price: 100, count: 50, desc: '折合2元/次' }
    ],
    activeType: 0,
    flows: [],
    page: 1,
    size: 20,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.loadFlows(true)
  },

  changeType(e) {
    const value = Number(e.currentTarget.dataset.value || 0)
    if (value === this.data.activeType) return
    this.setData({
      activeType: value,
      page: 1,
      flows: [],
      hasMore: true
    })
    this.loadFlows(true)
  },

  buyPackage(e) {
    const packageId = Number(e.currentTarget.dataset.id)
    const plan = this.data.packages.find(item => item.id === packageId)
    if (!plan) return
    wx.showModal({
      title: plan.name,
      content: `将从现金账户扣除${plan.price}元，购买通用权益${plan.count}次，确认继续？`,
      success: (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '购买中...' })
        request.post(`/api/sign/rights/package?packageId=${packageId}`)
          .then(() => {
            wx.hideLoading()
            wx.showToast({ title: '购买成功', icon: 'success' })
            this.setData({ activeType: 4, page: 1, flows: [], hasMore: true })
            this.loadFlows(true)
          })
          .catch(err => {
            wx.hideLoading()
            wx.showToast({ title: err.msg || '购买失败', icon: 'none' })
          })
      }
    })
  },

  loadFlows(refresh = false) {
    if (this.data.loading || this.data.refreshing) return

    const nextPage = refresh ? 1 : this.data.page
    this.setData({
      loading: !refresh,
      refreshing: refresh
    })

    const params = {
      page: nextPage,
      size: this.data.size
    }
    if (this.data.activeType > 0) {
      params.rightsType = this.data.activeType
    }

    request.get('/api/sign/rights/flow', params)
      .then(result => {
        const records = (result.records || []).map(normalizeFlow)
        this.setData({
          flows: refresh ? records : this.data.flows.concat(records),
          page: nextPage + 1,
          hasMore: records.length >= this.data.size,
          loading: false,
          refreshing: false
        })
      })
      .catch(() => {
        this.setData({
          loading: false,
          refreshing: false
        })
      })
  },

  onPullDownRefresh() {
    this.loadFlows(true)
    setTimeout(() => wx.stopPullDownRefresh(), 500)
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.loadFlows()
    }
  }
})

function normalizeFlow(item) {
  const income = item.flowType !== 2
  return {
    ...item,
    amountClass: income ? 'income' : 'expense',
    amountText: item.amountText || `${income ? '+' : '-'}${item.amount || 0}`,
    createTimeText: formatTime(item.createTime),
    title: item.remark || `${item.rightsTypeText || '权益'}${item.flowTypeText || '变动'}`
  }
}

function formatTime(value) {
  if (!value) return ''
  if (typeof value === 'string') {
    return value.replace('T', ' ').slice(0, 19)
  }
  return String(value)
}
