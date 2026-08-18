// pages/order/checkin.js
const request = require('../../utils/request.js')

Page({
  data: {
    orderId: null,
    type: 1, // 1-开始打卡 2-结束打卡
    latitude: 0,
    longitude: 0,
    address: '',
    markers: [],
    photoPath: '',
    loading: false,
    locationLoaded: false
  },

  onLoad(options) {
    if (options.orderId) {
      this.setData({
        orderId: options.orderId,
        type: parseInt(options.type) || 1
      })
    }

    // 获取位置信息
    this.getLocation()
  },

  // 获取地理位置
  getLocation() {
    wx.showLoading({ title: '获取位置中...' })

    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        this.applyLocation(res.latitude, res.longitude, '')

        wx.hideLoading()
      },
      fail: (err) => {
        wx.hideLoading()

        wx.showModal({
          title: '位置权限',
          content: '需要获取您的位置信息才能打卡，请授权',
          success: (res) => {
            if (res.confirm) {
              // 打开设置页面
              wx.openSetting({
                success: (settingRes) => {
                  if (settingRes.authSetting['scope.userLocation']) {
                    // 重新获取位置
                    this.getLocation()
                  }
                }
              })
            } else {
              // 用户拒绝，返回上一页
              wx.navigateBack()
            }
          }
        })
      }
    })
  },

  applyLocation(latitude, longitude, address) {
    this.setData({
      latitude,
      longitude,
      address: address || '',
      locationLoaded: true,
      markers: [{
        id: 1,
        latitude,
        longitude,
        width: 30,
        height: 30,
        callout: {
          content: address || '打卡位置',
          color: '#333333',
          fontSize: 13,
          borderRadius: 6,
          bgColor: '#ffffff',
          padding: 8,
          display: 'BYCLICK'
        }
      }]
    })
  },

  chooseLocation() {
    wx.chooseLocation({
      latitude: this.data.latitude || undefined,
      longitude: this.data.longitude || undefined,
      success: (res) => {
        this.applyLocation(res.latitude, res.longitude, res.address || res.name || '')
      },
      fail: (err) => {
        if (err && err.errMsg && err.errMsg.includes('cancel')) return
        wx.showToast({
          title: '位置选择失败',
          icon: 'none'
        })
      }
    })
  },

  // 刷新位置
  refreshLocation() {
    this.getLocation()
  },

  // 拍照
  takePhoto() {
    wx.chooseImage({
      count: 1,
      sourceType: ['camera'], // 只允许拍照
      sizeType: ['compressed'],
      success: (res) => {
        const tempFilePath = res.tempFilePaths[0]
        this.setData({
          photoPath: tempFilePath
        })
      },
      fail: (err) => {
        wx.showToast({
          title: '拍照失败',
          icon: 'none'
        })
      }
    })
  },

  // 从相册选择
  choosePhoto() {
    wx.chooseImage({
      count: 1,
      sourceType: ['album'],
      sizeType: ['compressed'],
      success: (res) => {
        const tempFilePath = res.tempFilePaths[0]
        this.setData({
          photoPath: tempFilePath
        })
      }
    })
  },

  // 预览照片
  previewPhoto() {
    if (this.data.photoPath) {
      wx.previewImage({
        urls: [this.data.photoPath],
        current: this.data.photoPath
      })
    }
  },

  // 删除照片
  deletePhoto() {
    this.setData({
      photoPath: ''
    })
  },

  // 提交打卡
  submitCheckin() {
    const { orderId, type, latitude, longitude, address, photoPath, loading } = this.data

    // 防止重复提交
    if (loading) {
      return
    }

    // 验证
    if (!latitude || !longitude) {
      wx.showToast({
        title: '请先获取位置',
        icon: 'none'
      })
      return
    }

    if (!photoPath) {
      wx.showToast({
        title: '请先拍照',
        icon: 'none'
      })
      return
    }

    wx.showModal({
      title: '确认打卡',
      content: `确定要${type === 1 ? '开始' : '结束'}打卡吗？`,
      success: (res) => {
        if (res.confirm) {
          this.doCheckin()
        }
      }
    })
  },

  // 执行打卡
  doCheckin() {
    const { orderId, type, latitude, longitude, address, photoPath } = this.data

    this.setData({ loading: true })
    wx.showLoading({ title: '打卡中...' })

    // 先上传照片（使用 request.upload 支持 401 自动重试）
    request.upload('/api/file/upload', photoPath)
      .then(photoUrl => request.post('/api/order/checkin', {
        orderId,
        checkinType: type,
        latitude,
        longitude,
        address,
        photoUrl: photoUrl
      }))
      .then(() => {
        wx.hideLoading()
        this.setData({ loading: false })
        wx.showToast({ title: '打卡成功', icon: 'success' })
        setTimeout(() => wx.navigateBack(), 1500)
      })
      .catch(err => {
        wx.hideLoading()
        this.setData({ loading: false })
        wx.showToast({ title: (err && err.msg) || '打卡失败', icon: 'none' })
      })
  },

  // 地图标记点击
  onMarkerTap() {
    // 打开内置地图
    wx.openLocation({
      latitude: this.data.latitude,
      longitude: this.data.longitude,
      name: '打卡位置',
      address: this.data.address
    })
  }
})
