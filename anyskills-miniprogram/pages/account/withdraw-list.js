const request = require('../../utils/request.js')

const STATUS_OPTIONS = [
  { label: '全部', value: -1 },
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已驳回', value: 3 }
]

Page({
  data: {
    records: [],
    statusOptions: STATUS_OPTIONS,
    currentStatus: -1,
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.loadRecords(true)
  },

  changeStatus(e) {
    const status = Number(e.currentTarget.dataset.status)
    if (status === this.data.currentStatus) return
    this.setData({
      currentStatus: status,
      page: 1,
      records: [],
      hasMore: true
    })
    this.loadRecords(true)
  },

  loadRecords(isRefresh = false) {
    const { loading, refreshing, page, size, records, currentStatus } = this.data
    if (loading || refreshing) return

    const nextPage = isRefresh ? 1 : page
    this.setData(isRefresh ? { refreshing: true } : { loading: true })

    const params = { page: nextPage, size }
    if (currentStatus >= 0) {
      params.status = currentStatus
    }

    request.get('/api/account/withdraw/list', params)
      .then(result => {
        const newRecords = (result.records || []).map(normalizeWithdraw)
        this.setData({
          records: isRefresh ? newRecords : records.concat(newRecords),
          page: nextPage + 1,
          hasMore: newRecords.length >= size,
          loading: false,
          refreshing: false
        })
      })
      .catch(err => {
        this.setData({ loading: false, refreshing: false })
        wx.showToast({ title: err && err.msg ? err.msg : '加载失败', icon: 'none' })
      })
  },

  onPullDownRefresh() {
    this.loadRecords(true)
    setTimeout(() => wx.stopPullDownRefresh(), 600)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadRecords()
    }
  }
})

function normalizeWithdraw(item) {
  const statusTextMap = {
    0: '待审核',
    1: '已通过',
    2: '已完成',
    3: '已驳回'
  }
  const statusClassMap = {
    0: 'pending',
    1: 'approved',
    2: 'done',
    3: 'rejected'
  }
  return {
    ...item,
    amount: formatAmount(item.amount),
    fee: formatAmount(item.fee),
    actualAmount: formatAmount(item.actualAmount),
    accountTypeText: item.accountType === 1 ? '现金账户' : '积分账户',
    statusText: statusTextMap[item.status] || '未知',
    statusClass: statusClassMap[item.status] || 'pending'
  }
}

function formatAmount(value) {
  const amount = Number(value)
  return Number.isFinite(amount) ? amount.toFixed(2) : '0.00'
}
