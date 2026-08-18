const api = require('../../api/index.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    orderId: null,
    score: 5,
    content: '',
    images: [],
    anonymous: 0,
    submitting: false
  },

  onLoad(options) {
    this.setData({ orderId: options.orderId || null })
  },

  pickScore(e) {
    this.setData({ score: Number(e.currentTarget.dataset.score) })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  toggleAnonymous(e) {
    this.setData({ anonymous: e.detail.value ? 1 : 0 })
  },

  chooseImages() {
    uploadUtil.chooseImages(this, { maxCount: 6 })
  },

  previewImage(e) {
    uploadUtil.previewImage(this, Number(e.currentTarget.dataset.index))
  },

  removeImage(e) {
    uploadUtil.removeImage(this, Number(e.currentTarget.dataset.index))
  },

  submit() {
    if (this.data.submitting) return
    if (!this.data.orderId) {
      wx.showToast({ title: '缺少订单ID', icon: 'none' })
      return
    }
    if (!this.data.content.trim()) {
      wx.showToast({ title: '请填写评价内容', icon: 'none' })
      return
    }
    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })

    this.uploadImages()
      .then(images => api.evaluation.submit({
        orderId: Number(this.data.orderId),
        rating: this.data.score,
        content: this.data.content.trim(),
        anonymous: this.data.anonymous,
        images
      }))
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '评价成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1000)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '评价失败', icon: 'none' })
      })
      .finally(() => this.setData({ submitting: false }))
  },

  uploadImages() {
    return uploadUtil.uploadImages(this)
  }
})
