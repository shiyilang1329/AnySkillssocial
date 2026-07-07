const api = require('../../api/index.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
    moments: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadMoments(true)
  },

  loadMoments(refresh = false) {
    if (this.data.loading) return
    const page = refresh ? 1 : this.data.page
    this.setData({ loading: true })
    api.moment.getList({ page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(formatMoment)
        this.setData({
          moments: refresh ? records : this.data.moments.concat(records),
          page: page + 1,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => {
        this.setData({ loading: false })
        wx.stopPullDownRefresh()
      })
  },

  publish() {
    wx.navigateTo({ url: '/pages/moment/publish' })
  },

  toggleLike(e) {
    const id = Number(e.currentTarget.dataset.id)
    const index = this.data.moments.findIndex(item => item.id === id)
    if (index < 0) return
    api.moment.toggleLike(id).then(liked => {
      const item = this.data.moments[index]
      const delta = liked ? 1 : -1
      this.setData({
        [`moments[${index}].liked`]: liked,
        [`moments[${index}].likeCount`]: Math.max(0, Number(item.likeCount || 0) + delta)
      })
    })
  },

  comment(e) {
    const id = Number(e.currentTarget.dataset.id)
    const index = this.data.moments.findIndex(item => item.id === id)
    if (index < 0) return
    wx.showModal({
      title: '评论',
      editable: true,
      placeholderText: '写下你的评论',
      success: (res) => {
        if (!res.confirm) return
        const content = (res.content || '').trim()
        if (!content) {
          wx.showToast({ title: '请输入评论内容', icon: 'none' })
          return
        }
        api.moment.comment(id, { content, parentId: 0 }).then(comment => {
          const item = this.data.moments[index]
          const comments = (item.comments || []).concat(comment).slice(-3)
          this.setData({
            [`moments[${index}].comments`]: comments,
            [`moments[${index}].commentCount`]: Number(item.commentCount || 0) + 1
          })
          wx.showToast({ title: '评论成功', icon: 'success' })
        })
      }
    })
  },

  reward(e) {
    const id = Number(e.currentTarget.dataset.id)
    const index = this.data.moments.findIndex(item => item.id === id)
    if (index < 0) return
    wx.showActionSheet({
      itemList: ['1元', '5元', '10元', '自定义'],
      success: (res) => {
        const presets = [1, 5, 10]
        if (res.tapIndex < 3) {
          this.submitReward(index, id, presets[res.tapIndex])
          return
        }
        wx.showModal({
          title: '自定义打赏',
          editable: true,
          placeholderText: '请输入金额',
          success: amountRes => {
            if (!amountRes.confirm) return
            this.submitReward(index, id, Number(amountRes.content))
          }
        })
      }
    })
  },

  submitReward(index, id, amount) {
    if (!amount || amount < 1) {
      wx.showToast({ title: '打赏金额最低1元', icon: 'none' })
      return
    }
    api.moment.reward(id, { amount }).then(() => {
      const item = this.data.moments[index]
      this.setData({ [`moments[${index}].rewardCount`]: Number(item.rewardCount || 0) + 1 })
      wx.showToast({ title: '打赏成功', icon: 'success' })
    })
  },

  previewImage(e) {
    const momentIndex = Number(e.currentTarget.dataset.momentIndex)
    const index = Number(e.currentTarget.dataset.index)
    const moment = this.data.moments[momentIndex] || {}
    const urls = moment.images || []
    if (!urls.length) return
    wx.previewImage({ urls, current: urls[index] || urls[0] })
  },

  goUser(e) {
    wx.navigateTo({ url: `/pages/user/profile?id=${e.currentTarget.dataset.id}` })
  },

  onPullDownRefresh() {
    this.setData({ page: 1, hasMore: true })
    this.loadMoments(true)
  },

  onReachBottom() {
    if (this.data.hasMore) this.loadMoments(false)
  }
})

function formatMoment(item = {}) {
  return {
    ...item,
    createTimeText: formatTime(item.createTime),
    images: item.images || [],
    comments: item.comments || []
  }
}
