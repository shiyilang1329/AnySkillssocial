// pages/order/detail.js
const api = require('../../api/index.js')

Page({
  data: {
    id: null,
    order: {},
    demand: {},
    provider: {},
    demander: {},
    checkinRecords: [],
    currentUserRole: 0, // 1-需求方 2-服务方
    otherUserId: null,
    blockedOther: false,
    confirming: false,
    canceling: false,
    loading: true
  },

  onLoad(options) {
    // 严格校验订单 id，拦截 undefined / null / 非数字，避免打到后端触发 500
    const raw = options && options.id
    const id = raw != null ? String(raw).trim() : ''
    if (!id || id === 'undefined' || id === 'null' || !/^\d+$/.test(id)) {
      wx.showToast({ title: '订单参数无效', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1200)
      return
    }
    this.setData({ id })
    this.loadDetail()
  },

  onShow() {
    // 打卡/评价等操作返回后刷新按钮状态
    if (this.data.id && !this.data.loading) {
      this.loadDetail()
    }
  },

  // 加载订单详情
  loadDetail() {
    wx.showLoading({ title: '加载中...' })

    api.order.getDetail(this.data.id).then(result => {
      wx.hideLoading()
      const provider = result.provider || {
        avatar: result.providerAvatar,
        nickname: result.providerNickname || '服务方',
        phone: result.providerPhone
      }
      const demander = result.demander || {
        avatar: result.demanderAvatar,
        nickname: result.demanderNickname || '需求方',
        phone: result.demanderPhone
      }
      const order = {
        ...result,
        ...this.buildOrderMeta(result)
      }
      const otherUserId = result.currentUserRole === 1 ? result.providerId : result.demanderId
      order.evaluations = (result.evaluations || []).map(formatEvaluation)
      if (order.evaluation) {
        order.evaluation = formatEvaluation(order.evaluation)
      }

      order.amount = Math.round(Number(order.amount || 0))
      this.setData({
        order,
        demand: result.demand || {},
        provider,
        demander,
        checkinRecords: result.checkinRecords || [],
        currentUserRole: result.currentUserRole,
        otherUserId,
        loading: false
      })
      this.loadBlockStatus(otherUserId)
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({
        title: err.msg || '加载失败',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    })
  },

  loadBlockStatus(otherUserId) {
    if (!otherUserId) return
    api.block.getStatus(otherUserId)
      .then(blocked => this.setData({ blockedOther: !!blocked }))
      .catch(() => {})
  },

  // 获取订单状态文本
  getStatusText(status) {
    const texts = ['待打卡', '服务中', '待确认', '已完成', '已取消', '已违约', '已退款']
    return texts[status] || '未知'
  },

  // 获取订单状态样式类
  getStatusClass(status) {
    return `status-${status}`
  },

  buildOrderMeta(order) {
    const hasStarted = order.currentUserRole === 1 ? order.demanderCheckin === 1 : order.providerCheckin === 1
    const hasEnded = order.currentUserRole === 1 ? order.demanderCheckout === 1 : order.providerCheckout === 1
    const roleText = order.currentUserRole === 1 ? '需求方' : '服务方'
    let statusTip = ''
    let checkinType = 0
    let canCheckin = false
    let checkinButtonText = ''
    let progressText = ''

    if (order.status === 0) {
      checkinType = 1
      canCheckin = !hasStarted
      checkinButtonText = hasStarted ? '等待对方开始打卡' : '开始打卡'
      statusTip = hasStarted ? '你已完成开始打卡，等待对方打卡后进入服务中' : '双方需现场开始打卡'
      progressText = `开始打卡：需求方${order.demanderCheckin ? '已完成' : '待完成'} / 服务方${order.providerCheckin ? '已完成' : '待完成'}`
    } else if (order.status === 1) {
      if (!hasStarted) {
        // 用户尚未开始打卡（兼容脏数据），仍显示开始打卡
        checkinType = 1
        canCheckin = true
        checkinButtonText = '开始打卡'
        statusTip = '服务已开始，请先完成开始打卡'
        progressText = `开始打卡：需求方${order.demanderCheckin ? '已完成' : '待完成'} / 服务方${order.providerCheckin ? '已完成' : '待完成'}`
      } else {
        checkinType = 2
        canCheckin = !hasEnded
        checkinButtonText = hasEnded ? '等待对方结束打卡' : '结束打卡'
        statusTip = hasEnded ? '你已完成结束打卡，等待对方结束打卡' : '服务进行中，完成后双方结束打卡'
        progressText = `结束打卡：需求方${order.demanderCheckout ? '已完成' : '待完成'} / 服务方${order.providerCheckout ? '已完成' : '待完成'}`
      }
    } else if (order.status === 2) {
      statusTip = order.currentUserRole === 1 ? '双方已结束打卡，请确认服务完成' : '等待需求方确认完成'
    } else if (order.status === 3) {
      statusTip = order.hasEvaluated ? '订单已完成，你已评价' : '订单已完成，可以评价对方'
    } else if (order.status === 4) {
      statusTip = '订单已取消'
    } else if (order.status === 5) {
      statusTip = '订单已标记违约，可发起申诉'
    }

    return {
      statusText: this.getStatusText(order.status),
      statusClass: this.getStatusClass(order.status),
      statusTip,
      roleText,
      checkinType,
      canCheckin,
      checkinButtonText,
      progressText,
      progressSteps: buildProgressSteps(order),
      serviceTimeText: order.serviceTime || '下单后协商',
      serviceAddressText: order.serviceAddress || '下单后协商'
    }
  },

  // 打卡
  goCheckin() {
    const { order } = this.data

    // 判断订单状态
    if (order.status !== 0 && order.status !== 1) {
      wx.showToast({
        title: '当前状态无法打卡',
        icon: 'none'
      })
      return
    }

    if (!order.canCheckin) {
      wx.showToast({
        title: order.checkinButtonText || '等待对方操作',
        icon: 'none'
      })
      return
    }

    // 跳转到打卡页面
    wx.navigateTo({
      url: `/pages/order/checkin?orderId=${this.data.id}&type=${order.checkinType || (order.status === 0 ? 1 : 2)}`
    })
  },

  // 确认完成
  confirmOrder() {
    const { order, currentUserRole } = this.data
    if (this.data.confirming) return

    // 只有需求方可以确认完成
    if (currentUserRole !== 1) {
      wx.showToast({
        title: '只有需求方可以确认',
        icon: 'none'
      })
      return
    }

    // 订单必须是待确认状态
    if (order.status !== 2) {
      wx.showToast({
        title: '订单状态不正确',
        icon: 'none'
      })
      return
    }

    wx.showModal({
      title: '确认完成',
      content: '确认服务已完成？完成后佣金将支付给服务方',
      success: (res) => {
        if (res.confirm) {
          this.setData({ confirming: true })
          wx.showLoading({ title: '处理中...' })

          api.order.confirm(this.data.id).then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '确认成功',
              icon: 'success'
            })

            // 重新加载订单详情
            setTimeout(() => {
              this.loadDetail()
            }, 1500)
          }).catch(err => {
            wx.hideLoading()
            wx.showToast({
              title: err.msg || '确认失败',
              icon: 'none'
            })
          }).finally(() => {
            this.setData({ confirming: false })
          })
        }
      }
    })
  },

  // 取消订单
  cancelOrder() {
    if (this.data.canceling) return
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ canceling: true })
          wx.showLoading({ title: '处理中...' })

          api.order.cancel(this.data.id).then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '取消成功',
              icon: 'success'
            })

            // 重新加载订单详情
            setTimeout(() => {
              this.loadDetail()
            }, 1500)
          }).catch(err => {
            wx.hideLoading()
            wx.showToast({
              title: err.msg || '取消失败',
              icon: 'none'
            })
          }).finally(() => {
            this.setData({ canceling: false })
          })
        }
      }
    })
  },

  // 评价
  goEvaluate() {
    const { order } = this.data

    if (order.status !== 3) {
      wx.showToast({
        title: '订单未完成，无法评价',
        icon: 'none'
      })
      return
    }

    // 检查是否已评价
    if (order.hasEvaluated) {
      wx.showToast({
        title: '您已评价过该订单',
        icon: 'none'
      })
      return
    }

    // 跳转到评价页面
    wx.navigateTo({
      url: `/pages/evaluation/evaluate?orderId=${this.data.id}`
    })
  },

  // 联系对方
  contactOther() {
    const { currentUserRole, provider, demander } = this.data
    const phone = currentUserRole === 1 ? provider.phone : demander.phone

    if (phone) {
      wx.makePhoneCall({
        phoneNumber: phone
      })
    } else {
      wx.showToast({
        title: '对方未公开联系方式',
        icon: 'none'
      })
    }
  },

  // 查看位置
  viewLocation() {
    const { order } = this.data
    if (order.serviceAddress) {
      // 如果有经纬度，打开地图
      if (order.latitude && order.longitude) {
        wx.openLocation({
          latitude: order.latitude,
          longitude: order.longitude,
          name: order.serviceAddress,
          address: order.serviceAddress
        })
      } else {
        wx.showToast({
          title: '该服务点暂未设置位置信息',
          icon: 'none',
          duration: 2000
        })
      }
    }
  },

  // 查看打卡照片
  previewImage(e) {
    const url = e.currentTarget.dataset.url
    wx.previewImage({
      urls: [url],
      current: url
    })
  },

  previewEvaluationImage(e) {
    const evalIndex = Number(e.currentTarget.dataset.evalIndex)
    const imageIndex = Number(e.currentTarget.dataset.imageIndex)
    const evaluation = (this.data.order.evaluations || [])[evalIndex]
    const urls = evaluation ? evaluation.images || [] : []
    if (!urls.length) return
    wx.previewImage({
      urls,
      current: urls[imageIndex]
    })
  },

  // 申诉
  complaint() {
    wx.navigateTo({ url: `/pages/order/appeal?orderId=${this.data.id}` })
  },

  toggleBlockOther() {
    const otherUserId = this.data.otherUserId
    if (!otherUserId) return
    const blocked = this.data.blockedOther
    wx.showModal({
      title: blocked ? '解除拉黑' : '拉黑对方',
      content: blocked ? '解除后可重新看到对方发布的需求和服务。' : '拉黑后，双方将互相看不到对方发布的需求和服务。',
      confirmColor: blocked ? '#5b6ee1' : '#d94b4b',
      success: (res) => {
        if (!res.confirm) return
        const action = blocked
          ? api.block.unblock(otherUserId)
          : api.block.block(otherUserId)
        action.then(() => {
          this.setData({ blockedOther: !blocked })
          wx.showToast({ title: blocked ? '已解除' : '已拉黑', icon: 'success' })
        }).catch(err => {
          wx.showToast({ title: err.msg || '操作失败', icon: 'none' })
        })
      }
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadDetail()
    wx.stopPullDownRefresh()
  }
})

function formatEvaluation(item = {}) {
  const displayName = item.anonymous === 1 ? '匿名用户' : (item.evaluatorNickname || '用户')
  return {
    ...item,
    images: item.images || [],
    displayName,
    avatarText: displayName.substring(0, 1),
    roleText: item.role === 1 ? '需求方评价' : '服务方评价'
  }
}

function buildProgressSteps(order = {}) {
  const started = order.demanderCheckin === 1 && order.providerCheckin === 1
  const ended = order.demanderCheckout === 1 && order.providerCheckout === 1
  const status = Number(order.status)
  return [
    { label: '接单', active: status >= 0, done: status >= 0 },
    { label: '出发', active: status >= 0, done: started || status >= 1 },
    { label: '到达', active: started || status >= 1, done: started || status >= 1 },
    { label: '服务', active: status >= 1, done: ended || status >= 2 },
    { label: '完成', active: status >= 2, done: status === 3 }
  ]
}
