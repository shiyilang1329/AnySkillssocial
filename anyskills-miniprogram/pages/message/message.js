const api = require('../../api/index.js')
const store = require('../../store/index.js')
const { formatTime, smartNavigate } = require('../../utils/common.js')

const TYPE_TEXT = {
  1: '系统',
  2: '订单',
  3: '报名',
  4: '评价',
  5: '互动',
  6: '公告'
}

Page({
  data: {
    tabs: [
      { label: '全部', type: '' },
      { label: '公告', type: 6 },
      { label: '订单', type: 2 },
      { label: '报名', type: 3 },
      { label: '评价', type: 4 },
      { label: '互动', type: 5 },
      { label: '系统', type: 1 }
    ],
    tabIndex: 0,
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    unreadCount: 0,
    chatUnreadCount: 0,
    messages: []
  },

  onLoad() {
    this.refresh()
  },

  onShow() {
    this.loadUnreadCount()
  },

  onPullDownRefresh() {
    this.refresh().finally(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMessages(this.data.page + 1)
    }
  },

  changeTab(e) {
    const tabIndex = Number(e.currentTarget.dataset.index)
    if (tabIndex === this.data.tabIndex) return
    this.setData({ tabIndex, page: 1, hasMore: true, messages: [] })
    this.loadMessages(1)
  },

  refresh() {
    this.setData({ page: 1, hasMore: true, messages: [] })
    this.loadUnreadCount()
    return this.loadMessages(1)
  },

  loadUnreadCount() {
    return Promise.all([
      api.message.getUnreadCount().catch(() => ({ count: 0 })),
      api.chat.getUnreadCount().catch(() => ({ count: 0 }))
    ]).then(([messageResult, chatResult]) => {
      this.setData({
        unreadCount: messageResult && messageResult.count ? messageResult.count : 0,
        chatUnreadCount: chatResult && chatResult.count ? chatResult.count : 0
      })
    })
  },

  loadMessages(page = 1) {
    const tab = this.data.tabs[this.data.tabIndex]
    const params = { page, size: this.data.size }
    if (tab && tab.type) params.type = tab.type

    this.setData({ loading: true })
    return api.message.getList(params)
      .then(result => {
        const records = (result.records || []).map(this.normalizeMessage)
        this.setData({
          messages: page === 1 ? records : this.data.messages.concat(records),
          page,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  normalizeMessage(item) {
    return {
      ...item,
      typeText: TYPE_TEXT[item.type] || '消息',
      timeText: formatTime(item.createTime),
      unread: item.isRead === 0
    }
  },

  markAllRead() {
    if (!this.data.unreadCount) return
    api.message.markAllRead().then(() => {
      const messages = this.data.messages.map(item => ({ ...item, isRead: 1, unread: false }))
      this.setData({ messages, unreadCount: 0 })
      store.loadUnreadCounts().catch(() => {})
    })
  },

  openMessage(e) {
    const id = Number(e.currentTarget.dataset.id)
    const message = this.data.messages.find(item => item.id === id)
    if (!message) return

    const afterRead = () => {
      if (message.link) {
        smartNavigate(message.link)
      }
    }

    if (!message.unread) {
      afterRead()
      return
    }

    api.message.markRead(id).then(() => {
      const messages = this.data.messages.map(item => {
        if (item.id !== id) return item
        return { ...item, isRead: 1, unread: false }
      })
      this.setData({
        messages,
        unreadCount: Math.max(0, this.data.unreadCount - 1)
      })
      store.loadUnreadCounts().catch(() => {})
      afterRead()
    })
  },

  goChatList() {
    wx.navigateTo({ url: '/pages/chat/list' })
  }
})
