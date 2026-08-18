const api = require('../../api/index.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    reportedId: null,
    nickname: '用户',
    typeIndex: 0,
    typeOptions: [
      { label: '联系方式异常', value: 1 },
      { label: '中介/诱导', value: 2 },
      { label: '服务违规', value: 3 },
      { label: '其他', value: 4 }
    ],
    content: '',
    images: [],
    submitting: false
  },

  onLoad(options = {}) {
    this.setData({
      reportedId: options.reportedId || null,
      nickname: options.nickname ? decodeURIComponent(options.nickname) : '用户'
    })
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
    const type = this.data.typeOptions[this.data.typeIndex].value
    const content = this.data.content.trim()
    if (!this.data.reportedId) {
      wx.showToast({ title: '缺少用户信息', icon: 'none' })
      return
    }
    if (!content) {
      wx.showToast({ title: '请填写举报说明', icon: 'none' })
      return
    }
    if (type === 1 && this.data.images.length === 0) {
      wx.showToast({ title: '联系方式异常建议上传截图凭证', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })
    uploadUtil.uploadImages(this)
      .then(images => api.report.submitUser({
        reportedId: Number(this.data.reportedId),
        type,
        content,
        images
      }))
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '举报已提交', icon: 'success' })
        setTimeout(() => wx.redirectTo({ url: '/pages/report/list' }), 800)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '提交失败', icon: 'none' })
      })
      .finally(() => this.setData({ submitting: false }))
  }
})
