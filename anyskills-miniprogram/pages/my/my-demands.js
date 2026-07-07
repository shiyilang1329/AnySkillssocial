// pages/my/my-demands.js
const api = require('../../api/index.js')
const { formatDemand } = require('../../utils/common.js')

Page({
  data: {
    demandList: [],
    currentStatus: 0, // 0-全部 1-招募中 2-已满员 3-已完成 4-已取消
    statusOptions: [
      { label: '全部', value: 0 },
      { label: '招募中', value: 1 },
      { label: '已满员', value: 2 },
      { label: '已完成', value: 3 },
      { label: '已取消', value: 4 }
    ],
    page: 1,
    size: 10,
    total: 0,
    hasMore: true,
    loading: false,
    refreshing: false,
    cancelingId: null,
    deletingId: null
  },

  onLoad() {
    this.loadDemandList()
  },

  // 加载需求列表
  loadDemandList(isRefresh = false) {
    const { loading, refreshing, currentStatus, page, size, demandList } = this.data

    // 防止重复加载
    if (loading || refreshing) {
      return
    }

    if (isRefresh) {
      this.setData({
        refreshing: true,
        page: 1,
        demandList: [],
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
      params.status = currentStatus
    }

    api.demand.getMyPublished(params).then(result => {
      const newList = (result.records || []).map(formatDemand)
      const currentPage = isRefresh ? 1 : page

      this.setData({
        demandList: isRefresh ? newList : [...demandList, ...newList],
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
      demandList: [],
      hasMore: true
    })

    this.loadDemandList(true)
  },

  // 查看需求详情
  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/demand/detail?id=${id}`
    })
  },

  // 查看报名列表
  viewEnrollList(e) {
    const id = e.currentTarget.dataset.id
    const enrollCount = e.currentTarget.dataset.enrollCount

    if (enrollCount === 0) {
      wx.showToast({
        title: '暂无报名',
        icon: 'none'
      })
      return
    }

    wx.navigateTo({
      url: `/pages/enroll/list?demandId=${id}`
    })
  },

  // 取消需求
  cancelDemand(e) {
    const id = Number(e.currentTarget.dataset.id)
    if (!id || this.data.cancelingId) return

    wx.showModal({
      title: '取消需求',
      content: '确定要取消该需求吗？取消后将退还冻结金额',
      success: (res) => {
        if (res.confirm) {
          this.setData({ cancelingId: id })
          wx.showLoading({ title: '处理中...' })

          api.demand.cancel(id, '用户主动取消').then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '取消成功',
              icon: 'success'
            })

            // 刷新列表
            setTimeout(() => {
              this.loadDemandList(true)
            }, 1500)
          }).catch(err => {
            wx.hideLoading()
            wx.showToast({
              title: err.msg || '取消失败',
              icon: 'none'
            })
          }).finally(() => {
            this.setData({ cancelingId: null })
          })
        }
      }
    })
  },

  // 编辑需求（可选功能）
  editDemand(e) {
    const id = e.currentTarget.dataset.id
    wx.setStorageSync('yljn_edit_demand_id', id)
    wx.switchTab({ url: '/pages/demand/demand' })
  },

  goPublish() {
    wx.switchTab({ url: '/pages/demand/demand' })
  },

  // 删除需求
  deleteDemand(e) {
    const id = Number(e.currentTarget.dataset.id)
    if (!id || this.data.deletingId) return

    wx.showModal({
      title: '删除需求',
      content: '确定要删除该需求吗？删除后无法恢复',
      success: (res) => {
        if (res.confirm) {
          this.setData({ deletingId: id })
          wx.showLoading({ title: '删除中...' })

          api.demand.delete(id).then(() => {
            wx.hideLoading()
            wx.showToast({
              title: '删除成功',
              icon: 'success'
            })
            this.setData({
              demandList: this.data.demandList.filter(item => item.id !== id),
              total: Math.max(0, this.data.total - 1)
            })
          }).catch(err => {
            wx.hideLoading()
            wx.showToast({
              title: err.msg || '删除失败',
              icon: 'none'
            })
          }).finally(() => {
            this.setData({ deletingId: null })
          })
        }
      }
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadDemandList(true)
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  },

  // 上拉加载更多
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadDemandList()
    }
  }
})
