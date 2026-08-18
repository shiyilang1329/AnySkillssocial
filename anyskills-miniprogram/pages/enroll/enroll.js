const request = require('../../utils/request.js')
const api = require('../../api/index.js')

Page({
  data: {
    demandId: null,
    videoPath: '',
    uploadedVideoUrl: '',
    message: '',
    submitting: false
  },

  onLoad(options) {
    this.setData({ demandId: options.demandId || null })
  },

  chooseVideo() {
    wx.chooseVideo({
      sourceType: ['album', 'camera'],
      maxDuration: 15,
      compressed: true,
      success: (res) => {
        this.setData({ videoPath: res.tempFilePath, uploadedVideoUrl: '' })
      }
    })
  },

  onMessageInput(e) {
    this.setData({ message: e.detail.value })
  },

  submitEnroll() {
    if (this.data.submitting) return
    if (!this.data.demandId) {
      wx.showToast({ title: '缺少需求ID', icon: 'none' })
      return
    }
    if (!this.data.videoPath) {
      wx.showToast({ title: '请先上传面试视频', icon: 'none' })
      return
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })

    request.upload('/api/file/upload', this.data.videoPath)
      .then(videoUrl => api.enroll.apply({
        demandId: Number(this.data.demandId),
        videoUrl,
        message: this.data.message
      }))
      .then(() => {
        wx.hideLoading()
        wx.showToast({ title: '报名成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1200)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '提交失败', icon: 'none' })
      })
      .finally(() => {
        this.setData({ submitting: false })
      })
  }
})
