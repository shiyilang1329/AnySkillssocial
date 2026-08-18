const api = require('../../api/index.js')
const store = require('../../store/index.js')

const common = require('../../utils/common.js')

Page({
  data: {
    userInfo: {},
    rights: {},
    avatarText: '未',
    memberLevelText: '普通用户',
    banners: [],
    recommendedServices: [],
    recommendedDemands: [],
    loading: false
  },

  onShow() {
    this.ensureLogin()
    this.loadBanners()
    this.loadRights()
    this.loadRecommendedServices()
    this.loadRecommendedDemands()
  },

  loadRights() {
    store.loadRights()
      .then(rights => this.setData({ rights: rights || {} }))
      .catch(() => {})
  },

  ensureLogin() {
    store.ensureLogin()
      .then(result => {
        this.setUserInfo(result)
      })
      .catch(() => {
        wx.showToast({ title: '登录失败，请检查服务', icon: 'none' })
      })
  },

  setUserInfo(userInfo) {
    const nickname = userInfo.nickname || '未登录用户'
    this.setData({
      userInfo,
      avatarText: store.getAvatarText(nickname),
      memberLevelText: store.getMemberLevelText(userInfo.memberLevel)
    })
  },

  loadBanners() {
    api.banner.getList()
      .then(banners => this.setData({ banners: banners || [] }))
      .catch(() => {})
  },

  onBannerTap(e) {
    const item = e.currentTarget.dataset.item
    if (!item || !item.linkUrl) return
    const url = item.linkUrl
    if (common.TAB_PAGES.indexOf(url) !== -1) {
      wx.switchTab({ url })
    } else {
      wx.navigateTo({ url })
    }
  },

  loadRecommendedDemands() {
    api.demand.getList({ page: 1, size: 6 })
      .then(result => this.setData({ recommendedDemands: result.records || [] }))
      .catch(() => {})
  },

  loadRecommendedServices() {
    api.service.getList({ page: 1, size: 4, level: 0 })
      .then(result => this.setData({
        recommendedServices: (result.records || []).map(item => {
          const nickname = item.userNickname || '用户'
          return {
            ...item,
            nickname,
            avatarText: nickname.substring(0, 1),
            price: Math.round(Number(item.price || 0)),
            tags: item.tags && item.tags.length ? item.tags : ['普通服务']
          }
        })
      }))
      .catch(() => {})
  },

  goSignin() {
    wx.navigateTo({ url: '/pages/signin/signin' })
  },

  goSearch() {
    wx.navigateTo({ url: '/pages/search/search' })
  },

  goPage(e) {
    const url = e.currentTarget.dataset.url
    if (url) {
      if (common.TAB_PAGES.indexOf(url) !== -1) {
        wx.switchTab({ url })
      } else {
        wx.navigateTo({ url })
      }
    }
  },

  onDemandTap(e) {
    wx.navigateTo({ url: `/pages/demand/detail?id=${e.detail.id}` })
  },

  onServiceTap(e) {
    wx.navigateTo({ url: `/pages/service/detail?id=${e.detail.id}` })
  }
})
