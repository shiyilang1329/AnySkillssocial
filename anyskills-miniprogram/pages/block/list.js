const request = require('../../utils/request.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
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
    return request.get('/api/block/list', { page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(formatBlock)
        this.setData({
          list: page === 1 ? records : this.data.list.concat(records),
          page: page + 1,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  unblock(e) {
    const blockedId = Number(e.currentTarget.dataset.id)
    if (!blockedId) return
    wx.showModal({
      title: '解除拉黑',
      content: '解除后可重新看到对方发布的需求和服务。',
      success: (res) => {
        if (!res.confirm) return
        request.delete(`/api/block/${blockedId}`)
          .then(() => {
            wx.showToast({ title: '已解除', icon: 'success' })
            this.setData({
              list: this.data.list.filter(item => item.blockedId !== blockedId)
            })
          })
          .catch(err => wx.showToast({ title: err.msg || '操作失败', icon: 'none' }))
      }
    })
  }
})

function formatBlock(item = {}) {
  const nickname = item.nickname || '用户'
  return {
    ...item,
    nickname,
    avatarText: nickname.substring(0, 1),
    createTimeText: formatTime(item.createTime)
  }
}
