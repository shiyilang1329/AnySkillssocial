const api = require('../../api/index.js')

Page({
  data: {
    peerId: null,
    nickname: '用户',
    messages: [],
    page: 1,
    size: 30,
    hasMore: true,
    loading: false,
    sendingImage: false,
    content: ''
  },

  onLoad(options) {
    if (!options.peerId) {
      wx.showToast({ title: '缺少聊天对象', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1000)
      return
    }
    const nickname = options.nickname ? decodeURIComponent(options.nickname) : '用户'
    this.setData({ peerId: Number(options.peerId), nickname })
    wx.setNavigationBarTitle({ title: nickname })
    this.refresh()
  },

  onPullDownRefresh() {
    this.loadMessages(this.data.page + 1, false).finally(() => wx.stopPullDownRefresh())
  },

  refresh() {
    this.setData({ page: 1, hasMore: true, messages: [] })
    return this.loadMessages(1, true).then(() => this.markRead())
  },

  loadMessages(page, replace) {
    if (this.data.loading || (!replace && !this.data.hasMore)) return Promise.resolve()
    this.setData({ loading: true })
    return api.chat.getMessages(this.data.peerId, { page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(formatMessage)
        this.setData({
          messages: replace ? records : records.concat(this.data.messages),
          page,
          hasMore: records.length >= this.data.size
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  markRead() {
    return api.chat.markRead(this.data.peerId).catch(() => {})
  },

  onInput(e) {
    this.setData({ content: e.detail.value })
  },

  send() {
    const content = (this.data.content || '').trim()
    if (!content) {
      wx.showToast({ title: '请输入消息', icon: 'none' })
      return
    }
    api.chat.sendMessage(this.data.peerId, { messageType: 1, content })
      .then(message => {
        this.setData({
          content: '',
          messages: this.data.messages.concat(formatMessage(message))
        })
      })
      .catch(err => wx.showToast({ title: err.msg || '发送失败', icon: 'none' }))
  },

  sendImage() {
    if (this.data.sendingImage) return
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['album', 'camera'],
      success: res => {
        const filePath = res.tempFiles && res.tempFiles[0] && res.tempFiles[0].tempFilePath
        if (!filePath) return
        this.setData({ sendingImage: true })
        api.file.upload(filePath, { scene: 'chat' })
          .then(url => api.chat.sendMessage(this.data.peerId, { messageType: 2, content: url }))
          .then(message => {
            this.setData({
              messages: this.data.messages.concat(formatMessage(message))
            })
          })
          .catch(err => wx.showToast({ title: err.msg || '图片发送失败', icon: 'none' }))
          .finally(() => this.setData({ sendingImage: false }))
      }
    })
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url
    if (!url) return
    const urls = this.data.messages
      .filter(item => item.messageType === 2 && item.content)
      .map(item => item.content)
    wx.previewImage({ current: url, urls: urls.length ? urls : [url] })
  }
})

function formatMessage(item = {}) {
  return {
    ...item,
    messageType: item.messageType || 1,
    timeText: formatTime(item.createTime)
  }
}

function formatTime(value) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  return text.length > 16 ? text.slice(5, 16) : text
}
