// pages/account/flow.js
const request = require('../../utils/request.js')

Page({
  data: {
    account: {
      cashBalance: 0,
      pointBalance: 0,
      frozenAmount: 0,
      availableBalance: 0,
      totalAssets: 0
    },
    flowList: [],
    currentType: 0, // 0-全部 1-收入 2-支出 3-冻结 4-解冻
    typeOptions: [
      { label: '全部', value: 0 },
      { label: '收入', value: 1 },
      { label: '支出', value: 2 },
      { label: '冻结', value: 3 },
      { label: '解冻', value: 4 }
    ],
    page: 1,
    size: 20,
    total: 0,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.loadAccount()
    this.loadFlowList()
  },

  // 加载账户信息
  loadAccount() {
    request.get('/api/account/info').then(result => {
      const cashBalance = Math.round(Number(result.cashBalance || 0))
      const pointBalance = Math.round(Number(result.pointBalance || 0))
      const frozenAmount = Math.round(Number(result.frozenAmount || 0))
      const availableBalance = Math.round(Number(result.availableBalance || cashBalance - frozenAmount))
      this.setData({
        account: {
          ...result,
          cashBalance,
          pointBalance,
          frozenAmount,
          availableBalance,
          totalAssets: cashBalance + pointBalance + frozenAmount
        }
      })
    }).catch(() => {})
  },

  // 加载流水列表
  loadFlowList(isRefresh = false) {
    const { loading, refreshing, currentType, page, size, flowList } = this.data

    // 防止重复加载
    if (loading || refreshing) {
      return
    }

    if (isRefresh) {
      this.setData({
        refreshing: true,
        page: 1,
        flowList: [],
        hasMore: true
      })
    } else {
      this.setData({ loading: true })
    }

    const params = {
      page: isRefresh ? 1 : page,
      size: size
    }

    // 添加收支类型筛选
    if (currentType > 0) {
      params.flowType = currentType
    }

    request.get('/api/account/flow/list', params).then(result => {
      const newList = (result.records || []).map(normalizeFlow)
      const currentPage = isRefresh ? 1 : page

      this.setData({
        flowList: isRefresh ? newList : [...flowList, ...newList],
        page: currentPage + 1,
        total: result.total || 0,
        hasMore: newList.length >= size,
        loading: false,
        refreshing: false
      })
    }).catch(err => {
      this.setData({
        loading: false,
        refreshing: false
      })
      wx.showToast({
        title: err.msg || '加载失败',
        icon: 'none'
      })
    })
  },

  // 切换类型
  changeType(e) {
    const type = parseInt(e.currentTarget.dataset.type)

    if (type === this.data.currentType) {
      return
    }

    this.setData({
      currentType: type,
      page: 1,
      flowList: [],
      hasMore: true
    })

    this.loadFlowList(true)
  },

  // 查看详情
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/account/flow-detail?id=${id}`
    })
  },

  // 提现
  goWithdraw() {
    const { cashBalance, pointBalance } = this.data.account

    if (cashBalance <= 0 && pointBalance <= 0) {
      wx.showToast({
        title: '余额不足',
        icon: 'none'
      })
      return
    }

    wx.navigateTo({
      url: '/pages/account/withdraw'
    })
  },

  // 充值
  goRecharge() {
    wx.navigateTo({
      url: '/pages/account/recharge'
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadAccount()
    this.loadFlowList(true)
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 上拉加载更多
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadFlowList()
    }
  }
})

function normalizeFlow(item) {
  const direction = item.flowType === 1 || item.flowType === 4 ? 'income' : 'expense'
  const prefix = direction === 'income' ? '+' : '-'
  const types = {
    recharge: '充值',
    withdraw: '提现',
    order_income: '订单收入',
    demand_publish: '需求发布',
    demand_order: '需求订单',
    demand_order_cancel: '需求订单取消',
    demand_order_settle: '需求订单结算',
    service_order: '服务订单',
    service_order_cancel: '服务订单取消',
    service_order_settle: '服务订单结算',
    member_open: '开通会员',
    refund: '退款'
  }
  return {
    ...item,
    direction,
    iconClass: direction === 'income' ? 'in' : 'out',
    titleText: item.remark || types[item.bizType] || '账户流水',
    amountText: `${prefix}${Math.abs(Math.round(Number(item.amount || 0)))}`,
    unitText: item.accountType === 1 ? '元' : item.accountType === 2 ? '积分' : '冻结'
  }
}
