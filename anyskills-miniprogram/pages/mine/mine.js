const api = require('../../api/index.js')
const store = require('../../store/index.js')

Page({
  data: {
    userInfo: {},
    avatarText: '我',
    account: {},
    rights: {},
    memberLevelText: '普通用户',
    unreadTotal: 0
  },

  onShow() {
    this.loadData()
  },

  loadData() {
    api.auth.getInfo()
      .then(userInfo => {
        const nickname = userInfo.nickname || '未登录用户'
        this.setData({
          userInfo,
          avatarText: store.getAvatarText(nickname),
          memberLevelText: store.getMemberLevelText(userInfo.memberLevel)
        })
      })
      .catch(() => {})
    api.account.getInfo().then(account => {
      account.cashBalance = Math.round(Number(account.cashBalance || 0))
      account.pointBalance = Math.round(Number(account.pointBalance || 0))
      account.frozenAmount = Math.round(Number(account.frozenAmount || 0))
      this.setData({ account })
    }).catch(() => {})
    store.loadRights().then(rights => this.setData({ rights })).catch(() => {})
    store.loadUnreadCounts().then(res => {
      this.setData({ unreadTotal: (res.message || 0) + (res.chat || 0) })
    }).catch(() => {})
  },

  goPage(e) {
    wx.navigateTo({ url: e.currentTarget.dataset.url })
  },

  logout() {
    wx.showModal({
      title: '退出登录',
      content: '确定退出当前账号吗？',
      success: (res) => {
        if (!res.confirm) return
        api.auth.logout().finally(() => {
          store.clearAuth()
          wx.reLaunch({ url: '/pages/index/index' })
        })
      }
    })
  }
})
