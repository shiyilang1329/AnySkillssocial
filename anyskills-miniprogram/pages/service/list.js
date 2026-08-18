const api = require('../../api/index.js')
const categoryUtil = require('../../utils/category.js')

Page({
  data: {
    tab: 0,
    tabs: ['普通服务', '官方认证', '名人服务'],
    services: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    keyword: '',
    categories: [],
    categoryId: 0,
    selectedCategoryName: '全部分类',
    priceRange: 0,
    priceRanges: [
      { label: '全部价格', minPrice: '', maxPrice: '' },
      { label: '100以内', minPrice: '', maxPrice: 100 },
      { label: '100-300', minPrice: 100, maxPrice: 300 },
      { label: '300以上', minPrice: 300, maxPrice: '' }
    ]
  },

  onLoad(options) {
    if (options.keyword) {
      this.setData({ keyword: decodeURIComponent(options.keyword) })
    }
    this.loadCategories()
    this.loadServices()
  },

  loadCategories() {
    categoryUtil.loadCategories(2).then(categories => {
      this.setData({ categories })
    }).catch(() => {})
  },

  changeTab(e) {
    this.setData({ tab: Number(e.currentTarget.dataset.tab), page: 1, hasMore: true })
    this.loadServices()
  },

  changeCategory(e) {
    const category = this.data.categories[Number(e.detail.value)]
    if (!category) return
    this.setData({
      categoryId: category.id,
      selectedCategoryName: category.name,
      page: 1,
      hasMore: true
    })
    this.loadServices()
  },

  clearCategory() {
    if (!this.data.categoryId) return
    this.setData({
      categoryId: 0,
      selectedCategoryName: '全部分类',
      page: 1,
      hasMore: true
    })
    this.loadServices()
  },

  changePriceRange(e) {
    this.setData({
      priceRange: Number(e.currentTarget.dataset.index),
      page: 1,
      hasMore: true
    })
    this.loadServices()
  },

  loadServices() {
    if (this.data.loading) {
      return
    }
    this.setData({ loading: true })
    const priceRange = this.data.priceRanges[this.data.priceRange] || this.data.priceRanges[0]
    const params = {
      page: this.data.page,
      size: this.data.size,
      level: this.data.tab,
      keyword: this.data.keyword
    }
    if (this.data.categoryId) params.categoryId = this.data.categoryId
    if (priceRange.minPrice !== '') params.minPrice = priceRange.minPrice
    if (priceRange.maxPrice !== '') params.maxPrice = priceRange.maxPrice
    api.service.getList(params).then(pageData => {
      const records = (pageData.records || []).map(this.formatService)
      this.setData({
        services: this.data.page === 1 ? records : this.data.services.concat(records),
        hasMore: this.data.page < Math.ceil((pageData.total || 0) / this.data.size)
      })
    }).catch(() => {
      this.setData({
        services: this.data.page === 1 ? [] : this.data.services
      })
    }).finally(() => {
      this.setData({ loading: false })
      wx.stopPullDownRefresh()
    })
  },

  onServiceTap(e) {
    wx.navigateTo({ url: `/pages/service/detail?id=${e.detail.id}` })
  },

  goSearch() {
    wx.navigateTo({ url: `/pages/search/search?keyword=${encodeURIComponent(this.data.keyword || '')}&tab=1` })
  },

  onPullDownRefresh() {
    this.setData({ page: 1, hasMore: true })
    this.loadServices()
  },

  onReachBottom() {
    if (!this.data.hasMore || this.data.loading) {
      return
    }
    this.setData({ page: this.data.page + 1 })
    this.loadServices()
  },

  formatService(item) {
    const nickname = item.userNickname || '用户'
    return {
      ...item,
      nickname,
      price: Math.round(Number(item.price || 0)),
      tags: item.tags && item.tags.length ? item.tags : ['普通服务'],
      avatarText: nickname.substring(0, 1)
    }
  }
})
