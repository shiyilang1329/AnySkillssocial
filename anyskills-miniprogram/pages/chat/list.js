const api = require('../../api/index.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
    list: [],
    page: 1,
    size: 20,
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
      this.loadList(this.data.page + 1)
    }
  },

  refresh() {
    this.setData({ page: 1, hasMore: true, list: [] })
    return this.loadList(1)
  },

  loadList(page) {
    this.setData({ loading: true })
    return api.chat.getConversations({ page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(formatConversation)
        this.setData({
          list: page === 1 ? records : this.data.list.concat(records),
          page,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  openChat(e) {
    const item = this.data.list.find(conversation => conversation.peerId === Number(e.currentTarget.dataset.id))
    if (!item) return
    wx.navigateTo({
      url: `/pages/chat/detail?peerId=${item.peerId}&nickname=${encodeURIComponent(item.peerNickname || '用户')}`
    })
  }
})

function formatConversation(item = {}) {
  const nickname = item.peerNickname || '用户'
  return {
    ...item,
    peerNickname: nickname,
    avatarText: nickname.substring(0, 1),
    lastContent: item.lastMessageType === 2 ? '[图片]' : (item.lastContent || ''),
    timeText: formatTime(item.lastTime)
  }
}
