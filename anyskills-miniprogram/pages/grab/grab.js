const api = require('../../api/index.js')
const categoryUtil = require('../../utils/category.js')

Page({
  data: {
    tab: -1,
    demands: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    orderBy: 1,
    latitude: null,
    longitude: null,
    keyword: '',
    categories: [],
    categoryId: 0,
    selectedCategoryName: '全部分类'
  },

  onLoad(options) {
    if (options.keyword) {
      this.setData({ keyword: decodeURIComponent(options.keyword) })
    }
    this.loadCategories()
    this.initLocation()
  },

  loadCategories() {
    categoryUtil.loadCategories(1).then(categories => {
      this.setData({ categories })
    }).catch(() => {})
  },

  onShow() {
    this.loadDemands(true)
  },

  changeTab(e) {
    this.setData({ tab: Number(e.currentTarget.dataset.tab) })
    this.loadDemands(true)
  },

  changeSort(e) {
    const orderBy = Number(e.currentTarget.dataset.order)
    if (orderBy === 3 && (!this.data.latitude || !this.data.longitude)) {
      this.initLocation(() => {
        this.setData({ orderBy })
        this.loadDemands(true)
      })
      return
    }
    this.setData({ orderBy })
    this.loadDemands(true)
  },

  changeCategory(e) {
    const index = Number(e.detail.value)
    const category = this.data.categories[index]
    if (!category) return
    this.setData({
      categoryId: category.id,
      selectedCategoryName: category.name
    })
    this.loadDemands(true)
  },

  clearCategory() {
    if (!this.data.categoryId) return
    this.setData({
      categoryId: 0,
      selectedCategoryName: '全部分类'
    })
    this.loadDemands(true)
  },

  initLocation(callback) {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        this.setData({
          latitude: res.latitude,
          longitude: res.longitude,
          orderBy: this.data.orderBy === 1 ? 3 : this.data.orderBy
        })
        if (callback) callback()
      },
      fail: () => {
        if (callback) {
          wx.showToast({ title: '获取位置失败，已按最新排序', icon: 'none' })
          callback()
        }
      }
    })
  },

  loadDemands(refresh = false) {
    if (this.data.loading) return
    const page = refresh ? 1 : this.data.page
    const params = {
      page,
      size: this.data.size,
      orderBy: this.data.orderBy
    }
    if (this.data.tab !== -1) params.hasInterview = this.data.tab
    if (this.data.categoryId) params.categoryId = this.data.categoryId
    if (this.data.keyword) params.keyword = this.data.keyword
    if (this.data.orderBy === 3 && this.data.latitude && this.data.longitude) {
      params.latitude = this.data.latitude
      params.longitude = this.data.longitude
    }

    this.setData({ loading: true })
    api.demand.getList(params)
      .then(result => {
        const records = (result.records || []).map(formatDemand)
        this.setData({
          demands: refresh ? records : this.data.demands.concat(records),
          page: page + 1,
          hasMore: records.length >= this.data.size,
          loading: false
        })
      })
      .catch(() => this.setData({ loading: false }))
  },

  onDemandTap(e) {
    wx.navigateTo({ url: `/pages/demand/detail?id=${e.detail.id}` })
  },

  goSearch() {
    wx.navigateTo({ url: `/pages/search/search?keyword=${encodeURIComponent(this.data.keyword || '')}&tab=0` })
  },

  onPullDownRefresh() {
    this.loadDemands(true)
    setTimeout(() => wx.stopPullDownRefresh(), 800)
  },

  onReachBottom() {
    if (this.data.hasMore) this.loadDemands(false)
  }
})

function formatDemand(item) {
  return {
    ...item,
    serviceTimeText: formatTime(item.serviceTime)
  }
}

function formatTime(value) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  return text.length > 16 ? text.slice(0, 16) : text
}
