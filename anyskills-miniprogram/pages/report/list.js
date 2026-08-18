const request = require('../../utils/request.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
    activeTab: 'report',
    allList: [],
    list: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.refresh()
  },

  onPullDownRefresh() {
    this.refresh().finally(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadList(this.data.page)
    }
  },

  refresh() {
    this.setData({ page: 1, list: [], hasMore: true })
    return this.loadList(1)
  },

  loadList(page) {
    this.setData({ loading: true })
    return request.get('/api/report/my/list', { page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(item => ({
          ...item,
          images: item.images || [],
          targetTypeText: targetTypeText(item.targetType),
          targetTitleText: targetTitleText(item),
          createTimeText: formatTime(item.createTime)
        }))
        const allList = page === 1 ? records : this.data.allList.concat(records)
        this.setData({
          allList,
          list: this.filterByTab(allList),
          page: page + 1,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  filterByTab(all) {
    if (this.data.activeTab === 'appeal') {
      return all.filter(item => Number(item.targetType) === 3)
    }
    return all.filter(item => Number(item.targetType) === 1)
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    if (tab === this.data.activeTab) return
    this.setData({ activeTab: tab, list: this.filterByTab(this.data.allList) })
  },

  goTarget(e) {
    const item = this.data.list.find(report => report.id === Number(e.currentTarget.dataset.id))
    if (item && item.targetType === 3 && item.targetId) {
      wx.navigateTo({ url: `/pages/order/detail?id=${item.targetId}` })
      return
    }
    if (item && item.targetType === 1 && item.targetId) {
      wx.navigateTo({ url: `/pages/user/profile?id=${item.targetId}` })
    }
  },

  previewImage(e) {
    const reportId = Number(e.currentTarget.dataset.id)
    const url = e.currentTarget.dataset.url
    const item = this.data.list.find(report => report.id === reportId)
    if (!item || !item.images || !item.images.length) return
    wx.previewImage({
      current: url,
      urls: item.images
    })
  }
})

function targetTypeText(type) {
  if (Number(type) === 1) return '用户'
  if (Number(type) === 3) return '订单'
  return '对象'
}

function targetTitleText(item) {
  return item.targetTitle || item.targetId || '-'
}
