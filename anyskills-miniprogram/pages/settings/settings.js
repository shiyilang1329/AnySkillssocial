const api = require('../../api/index.js')
const store = require('../../store/index.js')

Page({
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
