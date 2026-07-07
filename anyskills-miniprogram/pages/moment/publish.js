const api = require('../../api/index.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    content: '',
    images: [],
    submitting: false
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  chooseImages() {
    uploadUtil.chooseImages(this, { maxCount: 9 })
  },

  previewImage(e) {
    uploadUtil.previewImage(this, Number(e.currentTarget.dataset.index))
  },

  removeImage(e) {
    uploadUtil.removeImage(this, Number(e.currentTarget.dataset.index))
  },

  submit() {
    const content = this.data.content.trim()
    if (!content && this.data.images.length === 0) {
      wx.showToast({ title: '写点内容或上传图片吧', icon: 'none' })
      return
    }
    if (this.data.submitting) return

    this.setData({ submitting: true })
    wx.showLoading({ title: '发布中...' })
    uploadUtil.uploadImages(this)
      .then(images => api.moment.publish({ content, images }))
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '发布成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 600)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '发布失败', icon: 'none' })
      })
      .finally(() => this.setData({ submitting: false }))
  }
})
