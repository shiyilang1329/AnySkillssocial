// pages/demand/detail.js
const api = require('../../api/index.js')

Page({
  data: {
    id: null,
    demand: {},
    publisher: {},
    canEnroll: true,
    hasEnrolled: false,
    loading: true
  },

  onLoad(options) {
    // 严格校验需求 id，拦截 undefined / null / 非数字 等非法值，
    // 避免拼出 /api/demand/undefined 打到后端触发 500。
    const raw = options && options.id
    const id = raw != null ? String(raw).trim() : ''
    if (!id || id === 'undefined' || id === 'null' || !/^\d+$/.test(id)) {
      wx.showToast({ title: '需求参数无效', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1200)
      return
    }
    this.setData({ id })
    this.loadDetail()
  },

  // 加载需求详情
  loadDetail() {
    wx.showLoading({ title: '加载中...' })

    api.demand.getDetail(this.data.id).then(result => {
      wx.hideLoading()
      result.images = result.images || []
      result.rewardAmount = Math.round(Number(result.rewardAmount || 0))
      result.interviewAmount = Math.round(Number(result.interviewAmount || 0))
      const publisher = {
        avatar: result.userAvatar,
        nickname: result.userNickname || '发布者',
        memberLevelText: ['普通用户', '白银会员', '黄金会员', '黑金会员'][result.memberLevel] || '普通用户'
      }
      this.setData({
        demand: result,
        publisher,
        hasEnrolled: !!result.hasEnrolled,
        isFavorited: !!result.isFavorited,
        loading: false
      })

      // 检查是否可以报名
      this.checkCanEnroll()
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

  // 检查是否可以报名
  checkCanEnroll() {
    const { demand } = this.data

    // 如果是自己发布的需求，不能报名
    const userId = wx.getStorageSync('yljn_userId')
    if (demand.userId === userId) {
      this.setData({ canEnroll: false })
      return
    }

    // 如果需求已关闭，不能报名
    if (demand.status !== 1) {
      this.setData({ canEnroll: false })
      return
    }

    // 如果报名人数已满，不能报名
    if (demand.enrollLimit > 0 && demand.enrollCount >= demand.enrollLimit) {
      this.setData({ canEnroll: false })
      return
    }
  },

  // 报名需求
  goEnroll() {
    if (!this.data.canEnroll) {
      wx.showToast({
        title: '当前无法报名',
        icon: 'none'
      })
      return
    }

    if (this.data.hasEnrolled) {
      wx.showToast({
        title: '您已报名过该需求',
        icon: 'none'
      })
      return
    }

    // 跳转到报名页面
    wx.navigateTo({
      url: `/pages/enroll/enroll?demandId=${this.data.id}`
    })
  },

  // 拨打电话
  callPhone() {
    if (this.data.publisher.phone) {
      wx.makePhoneCall({
        phoneNumber: this.data.publisher.phone
      })
    } else {
      wx.showToast({
        title: '联系方式未公开',
        icon: 'none'
      })
    }
  },

  // 查看位置
  viewLocation() {
    const { demand } = this.data
    if (demand.latitude && demand.longitude) {
      wx.openLocation({
        latitude: demand.latitude,
        longitude: demand.longitude,
        name: demand.serviceAddress,
        address: demand.serviceAddress
      })
    } else {
      wx.showToast({
        title: '暂无位置信息',
        icon: 'none'
      })
    }
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url
    const images = this.data.demand.images || []
    if (!images.length) return
    wx.previewImage({
      current: url || images[0],
      urls: images
    })
  },

  // 分享
  onShareAppMessage() {
    return {
      title: this.data.demand.title,
      path: `/pages/demand/detail?id=${this.data.id}`
    }
  },

  // 收藏/取消收藏
  toggleCollect() {
    const { id, isFavorited } = this.data
    const action = isFavorited
      ? api.demand.unfavorite(id)
      : api.demand.favorite(id)

    action.then(() => {
      this.setData({ isFavorited: !isFavorited })
      wx.showToast({
        title: isFavorited ? '已取消收藏' : '已收藏',
        icon: 'success'
      })
    })
  }
})
