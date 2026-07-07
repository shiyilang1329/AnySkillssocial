const request = require('../../utils/request.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    orderId: null,
    typeIndex: 0,
    typeOptions: [
      { label: '订单争议', value: 4 },
      { label: '联系方式异常', value: 1 },
      { label: '中介/诱导', value: 2 },
      { label: '服务违规', value: 3 }
    ],
    content: '',
    images: [],
    submitting: false
  },

  onLoad(options) {
    this.setData({ orderId: options.orderId || options.id })
  },

  onTypeChange(e) {
    this.setData({ typeIndex: Number(e.detail.value) })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  chooseImages() {
    uploadUtil.chooseImages(this, { maxCount: 3, maxToast: '最多上传3张凭证' })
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
      wx.showToast({ title: '请填写申诉说明', icon: 'none' })
      return
    }
    if (this.data.typeOptions[this.data.typeIndex].value === 1 && this.data.images.length === 0) {
      wx.showToast({ title: '联系方式异常需上传截图凭证', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })

    this.uploadImages()
      .then(images => request.post('/api/report/order-appeal', {
        orderId: Number(this.data.orderId),
        type: this.data.typeOptions[this.data.typeIndex].value,
        content: this.data.content.trim(),
        images
      }))
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '已提交', icon: 'success' })
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/report/list' })
        }, 800)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '提交失败', icon: 'none' })
      })
      .finally(() => {
        this.setData({ submitting: false })
      })
  },

  uploadImages() {
    return uploadUtil.uploadImages(this)
  }
})
