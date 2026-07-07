const store = require('./store/index.js')

App({
  globalData: {
    userInfo: null,
    store
  },

  onLaunch() {
    // 初始化：尝试加载用户信息
    store.getUserInfo().then(info => {
      this.globalData.userInfo = info
    }).catch(() => {})
  },

  onShow() {
    // 每次切换到前台时刷新未读数
    if (store.isLoggedIn()) {
      store.loadUnreadCounts().catch(() => {})
    }
  },

  // 全局登录方法
  ensureLogin() {
    return store.ensureLogin().then(info => {
      this.globalData.userInfo = info
      return info
    })
  },

  // 全局登出
  logout() {
    store.clearAuth()
    this.globalData.userInfo = null
  }
})
