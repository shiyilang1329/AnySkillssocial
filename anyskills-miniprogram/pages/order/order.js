const request = require('../../utils/request.js')

Page({
  data: {
    role: 0,
    orders: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },

  onShow() {
    this.loadOrders(true)
  },

  changeRole(e) {
    this.setData({ role: Number(e.currentTarget.dataset.role) })
    this.loadOrders(true)
  },

  loadOrders(refresh = false) {
    if (this.data.loading) return
    const page = refresh ? 1 : this.data.page
    const params = { page, size: this.data.size }
    if (this.data.role) params.role = this.data.role

    this.setData({ loading: true })
    request.get('/api/order/my/list', params)
      .then(result => {
        const records = (result.records || []).map(item => ({
          ...item,
          ...this.buildOrderMeta(item)
        }))
        this.setData({
          orders: refresh ? records : this.data.orders.concat(records),
          page: page + 1,
          hasMore: records.length >= this.data.size,
          loading: false
        })
      })
      .catch(() => this.setData({ loading: false }))
  },

  getStatusText(status) {
    return ['待打卡', '服务中', '待确认', '已完成', '已取消', '已违约', '已退款'][status] || '未知'
  },

  buildOrderMeta(order) {
    const roleText = order.currentUserRole === 1 ? '我发起' : '我服务'
    const orderTypeText = order.orderType === 2 ? '服务订单' : '需求订单'
    const hasStarted = order.currentUserRole === 1 ? order.demanderCheckin === 1 : order.providerCheckin === 1
    const hasEnded = order.currentUserRole === 1 ? order.demanderCheckout === 1 : order.providerCheckout === 1
    let actionText = ''
    let actionType = 0
    let canCheckin = false
    let progressText = ''

    if (order.status === 0) {
      actionType = 1
      canCheckin = !hasStarted
      actionText = hasStarted ? '等待对方开始打卡' : '现场打卡'
      progressText = `开始打卡：需求方${order.demanderCheckin ? '已完成' : '待完成'} / 服务方${order.providerCheckin ? '已完成' : '待完成'}`
    } else if (order.status === 1) {
      if (!hasStarted) {
        // 用户尚未开始打卡（兼容脏数据），仍显示开始打卡
        actionType = 1
        canCheckin = true
        actionText = '开始打卡'
        progressText = `开始打卡：需求方${order.demanderCheckin ? '已完成' : '待完成'} / 服务方${order.providerCheckin ? '已完成' : '待完成'}`
      } else {
        actionType = 2
        canCheckin = !hasEnded
        actionText = hasEnded ? '等待对方结束打卡' : '结束打卡'
        progressText = `结束打卡：需求方${order.demanderCheckout ? '已完成' : '待完成'} / 服务方${order.providerCheckout ? '已完成' : '待完成'}`
      }
    } else if (order.status === 2) {
      progressText = order.currentUserRole === 1 ? '双方已结束打卡，请确认服务完成' : '等待需求方确认完成'
    }

    return {
      amount: Math.round(Number(order.amount || 0)),
      statusText: this.getStatusText(order.status),
      roleText,
      orderTypeText,
      actionText,
      actionType,
      canCheckin,
      progressText,
      serviceTimeText: order.serviceTime || '下单后协商',
      serviceAddressText: order.serviceAddress || '下单后协商'
    }
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/order/detail?id=${e.currentTarget.dataset.id}` })
  },

  goCheckin(e) {
    const order = this.data.orders.find(item => item.id === e.currentTarget.dataset.id)
    if (!order || !order.canCheckin) {
      wx.showToast({ title: order ? order.actionText : '当前无法打卡', icon: 'none' })
      return
    }
    const type = order.actionType || (order.status === 1 ? 2 : 1)
    wx.navigateTo({ url: `/pages/order/checkin?orderId=${e.currentTarget.dataset.id}&type=${type}` })
  },

  onPullDownRefresh() {
    this.loadOrders(true)
    setTimeout(() => wx.stopPullDownRefresh(), 800)
  },

  onReachBottom() {
    if (this.data.hasMore) this.loadOrders(false)
  }
})
