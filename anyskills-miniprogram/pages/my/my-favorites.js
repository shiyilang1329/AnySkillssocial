const api = require('../../api/index.js')
const { formatDemand } = require('../../utils/common.js')

Page({
  data: {
    favoriteList: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.loadFavorites(true)
  },

  onPullDownRefresh() {
    this.loadFavorites(true).finally(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadFavorites(false)
    }
  },

  loadFavorites(isRefresh = false) {
    if (this.data.loading || this.data.refreshing) {
      return Promise.resolve()
    }

    const page = isRefresh ? 1 : this.data.page
    this.setData(isRefresh
      ? { refreshing: true, page: 1, hasMore: true }
      : { loading: true })

    return api.demand.getMyFavorites({
      page,
      size: this.data.size
    }).then(result => {
      const records = (result.records || []).map(formatDemand)
      this.setData({
        favoriteList: isRefresh ? records : this.data.favoriteList.concat(records),
        page: page + 1,
        hasMore: records.length >= this.data.size
      })
    }).finally(() => {
      this.setData({ loading: false, refreshing: false })
    })
  },

  viewDetail(e) {
    wx.navigateTo({ url: `/pages/demand/detail?id=${e.currentTarget.dataset.id}` })
  },

  removeFavorite(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消收藏',
      content: '确定从收藏中移除这个需求吗？',
      success: (res) => {
        if (!res.confirm) return
        api.demand.unfavorite(id).then(() => {
          this.setData({
            favoriteList: this.data.favoriteList.filter(item => item.id !== id)
          })
          wx.showToast({ title: '已取消收藏', icon: 'success' })
        })
      }
    })
  }
})
