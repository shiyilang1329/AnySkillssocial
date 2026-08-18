const api = require('../../api/index.js')

Page({
  data: {
    serviceList: [],
    currentStatus: '',
    statusOptions: [
      { label: '全部', value: '' },
      { label: '上架中', value: 1 },
      { label: '已下架', value: 0 }
    ],
    page: 1,
    size: 10,
    total: 0,
    hasMore: true,
    loading: false,
    refreshing: false,
    statusUpdatingId: null
  },

  onLoad() {
    this.loadServiceList()
  },

  loadServiceList(isRefresh = false) {
    const { loading, refreshing, currentStatus, page, size, serviceList } = this.data
    if (loading || refreshing) {
      return
    }

    if (isRefresh) {
      this.setData({
        refreshing: true,
        page: 1,
        serviceList: [],
        hasMore: true
      })
    } else {
      this.setData({ loading: true })
    }

    const params = {
      page: isRefresh ? 1 : page,
      size
    }
    if (currentStatus !== '') {
      params.status = currentStatus
    }

    api.service.getMyPublished(params).then(result => {
      const newList = (result.records || []).map(item => ({
        ...item,
        price: Math.round(Number(item.price || 0))
      }))
      const currentPage = isRefresh ? 1 : page
      this.setData({
        serviceList: isRefresh ? newList : [...serviceList, ...newList],
        page: currentPage + 1,
        total: result.total || 0,
        hasMore: newList.length >= size,
        loading: false,
        refreshing: false
      })
    }).catch(err => {
      this.setData({
        loading: false,
        refreshing: false
      })
      wx.showToast({
        title: err.msg || '加载失败',
        icon: 'none'
      })
    })
  },

  changeStatus(e) {
    const rawStatus = e.currentTarget.dataset.status
    const status = rawStatus === '' ? '' : Number(rawStatus)
    if (status === this.data.currentStatus) {
      return
    }

    this.setData({
      currentStatus: status,
      page: 1,
      serviceList: [],
      hasMore: true
    })
    this.loadServiceList(true)
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/service/detail?id=${id}`
    })
  },

  publishService() {
    wx.navigateTo({
      url: '/pages/service/publish'
    })
  },

  updateStatus(e) {
    const id = Number(e.currentTarget.dataset.id)
    if (!id || this.data.statusUpdatingId) return
    const { status } = e.currentTarget.dataset
    const nextStatus = Number(status)
    wx.showModal({
      title: nextStatus === 1 ? '上架服务' : '下架服务',
      content: nextStatus === 1 ? '确定重新上架该服务吗？' : '下架后用户将无法在服务广场看到该服务，确定下架吗？',
      success: (res) => {
        if (!res.confirm) {
          return
        }

        this.setData({ statusUpdatingId: id })
        wx.showLoading({ title: '处理中...' })
        api.service.updateStatus(id, { status: nextStatus }).then(() => {
          wx.hideLoading()
          wx.showToast({
            title: nextStatus === 1 ? '已上架' : '已下架',
            icon: 'success'
          })
          setTimeout(() => {
            this.loadServiceList(true)
          }, 800)
        }).catch(err => {
          wx.hideLoading()
          wx.showToast({
            title: err.msg || '操作失败',
            icon: 'none'
          })
        }).finally(() => {
          this.setData({ statusUpdatingId: null })
        })
      }
    })
  },

  editService(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/service/publish?id=${id}`
    })
  },

  onPullDownRefresh() {
    this.loadServiceList(true)
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadServiceList()
    }
  }
})
