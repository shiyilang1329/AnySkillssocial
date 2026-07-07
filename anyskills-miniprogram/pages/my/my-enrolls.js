// pages/my/my-enrolls.js
const api = require('../../api/index.js')

Page({
  data: {
    enrollList: [],
    currentStatus: 0, // 0-全部 1-待审核 2-已通过 3-已拒绝 4-已取消
    statusOptions: [
      { label: '全部', value: 0 },
      { label: '待审核', value: 1 },
      { label: '已通过', value: 2 },
      { label: '已拒绝', value: 3 },
      { label: '已取消', value: 4 }
    ],
    page: 1,
    size: 10,
    total: 0,
    hasMore: true,
    loading: false,
    refreshing: false
  },

  onLoad() {
    this.loadEnrollList()
  },

  // 加载报名列表
  loadEnrollList(isRefresh = false) {
    const { loading, refreshing, currentStatus, page, size, enrollList } = this.data

    // 防止重复加载
    if (loading || refreshing) {
      return
    }

    if (isRefresh) {
      this.setData({
        refreshing: true,
        page: 1,
        enrollList: [],
        hasMore: true
      })
    } else {
      this.setData({ loading: true })
    }

    const params = {
      page: isRefresh ? 1 : page,
      size: size
    }

    // 添加状态筛选
    if (currentStatus > 0) {
      params.status = currentStatus - 1 // 0-待审核 1-已通过 2-已拒绝 3-已取消
    }

    api.enroll.getMyList(params).then(result => {
      const newList = (result.records || []).map(normalizeEnroll)
      const currentPage = isRefresh ? 1 : page

      this.setData({
        enrollList: isRefresh ? newList : [...enrollList, ...newList],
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

  // 切换状态
  changeStatus(e) {
    const status = parseInt(e.currentTarget.dataset.status)

    if (status === this.data.currentStatus) {
      return
    }

    this.setData({
      currentStatus: status,
      page: 1,
      enrollList: [],
      hasMore: true
    })

    this.loadEnrollList(true)
  },

  // 查看需求详情
  viewDemand(e) {
    const demandId = e.currentTarget.dataset.demandId
    wx.navigateTo({
      url: `/pages/demand/detail?id=${demandId}`
    })
  },

  viewOrder(e) {
    const orderId = e.currentTarget.dataset.orderId
    if (!orderId) {
      wx.switchTab({ url: '/pages/order/order' })
      return
    }
    wx.navigateTo({ url: `/pages/order/detail?id=${orderId}` })
  },

  goBrowse() {
    wx.switchTab({ url: '/pages/grab/grab' })
  },

  // 取消报名
  cancelEnroll(e) {
    const id = e.currentTarget.dataset.id

    wx.showModal({
      title: '取消报名',
      content: '确定要取消该报名吗？',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '处理中...' })

          api.enroll.cancel(id).then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '取消成功',
              icon: 'success'
            })

            // 刷新列表
            setTimeout(() => {
              this.loadEnrollList(true)
            }, 1500)
          }).catch(err => {
            wx.hideLoading()
            wx.showToast({
              title: err.msg || '取消失败',
              icon: 'none'
            })
          })
        }
      }
    })
  },

  // 查看视频
  viewVideo(e) {
    const videoUrl = e.currentTarget.dataset.video
    if (videoUrl) {
      wx.previewMedia({
        sources: [{ url: videoUrl, type: 'video' }]
      })
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadEnrollList(true)
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 上拉加载更多
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadEnrollList()
    }
  }
})

function normalizeEnroll(item) {
  const statusTextMap = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝',
    3: '已取消'
  }
  return {
    ...item,
    rewardAmount: Math.round(Number(item.rewardAmount || 0)),
    interviewAmount: Math.round(Number(item.interviewAmount || 0)),
    statusText: statusTextMap[item.status] || '未知'
  }
}
