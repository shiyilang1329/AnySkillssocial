const request = require('../../utils/request.js')

Page({
  data: {
    form: {
      nickname: '',
      avatar: '',
      phone: '',
      gender: 0,
      birthday: ''
    },
    avatarText: '用',
    uploadingAvatar: false,
    genderOptions: ['未知', '男', '女'],
    authItems: [
      { type: 1, key: 'realNameAuth', title: '实名认证', desc: '用于提升交易可信度', tips: [], authed: false, status: -1, statusText: '未认证', buttonText: '去认证', disabled: false },
      { type: 2, key: 'carAuth', title: '车产认证', desc: '展示出行与服务能力', tips: ['手持车钥匙，以方向盘为背景', '做对应手势，拍照验证'], authed: false, status: -1, statusText: '未认证', buttonText: '去认证', disabled: false },
      { type: 3, key: 'houseAuth', title: '房产认证', desc: '展示资产信用背书', tips: ['拍摄房产证封面', '确保证件清晰完整'], authed: false, status: -1, statusText: '未认证', buttonText: '去认证', disabled: false },
      { type: 4, key: 'talentAuth', title: '达人认证', desc: '展示技能与影响力身份', tips: ['上传作品、技能证明或证书照片'], authed: false, status: -1, statusText: '未认证', buttonText: '去认证', disabled: false }
    ],
    authForm: {
      realName: '',
      idCard: ''
    },
    certPhotos: {},
    saving: false
  },

  onLoad() {
    this.loadProfile()
  },

  loadProfile() {
    Promise.all([
      request.get('/api/auth/info'),
      request.get('/api/auth/certifications').catch(() => [])
    ]).then(([user, authRecords]) => {
      const recordMap = {}
      ;(authRecords || []).forEach(record => {
        recordMap[record.authType] = record
      })
      this.setData({
        form: {
          nickname: user.nickname || '',
          avatar: user.avatar || '',
          phone: user.phone || '',
          gender: user.gender || 0,
          birthday: user.birthday || ''
        },
        avatarText: (user.nickname || '用户').substring(0, 1),
        authItems: this.data.authItems.map(item => ({
          ...item,
          ...this.buildAuthState(item, user, recordMap[item.type])
        }))
      })
    })
  },

  buildAuthState(item, user, record) {
    if (user[item.key] === 1 || (record && record.auditStatus === 1)) {
      return {
        authed: true,
        status: 1,
        statusText: '已认证',
        buttonText: '已认证',
        disabled: true,
        remark: record ? record.auditRemark : ''
      }
    }
    if (record && record.auditStatus === 0) {
      return {
        authed: false,
        status: 0,
        statusText: '审核中',
        buttonText: '审核中',
        disabled: true,
        remark: record.auditRemark || ''
      }
    }
    if (record && record.auditStatus === 2) {
      return {
        authed: false,
        status: 2,
        statusText: '已驳回',
        buttonText: '重新提交',
        disabled: false,
        remark: record.auditRemark || ''
      }
    }
    return {
      authed: false,
      status: -1,
      statusText: '未认证',
      buttonText: '去认证',
      disabled: false,
      remark: ''
    }
  },

  onInput(e) {
    const key = e.currentTarget.dataset.key
    this.setData({ [`form.${key}`]: e.detail.value })
  },

  onGenderChange(e) {
    this.setData({ 'form.gender': Number(e.detail.value) })
  },

  onBirthdayChange(e) {
    this.setData({ 'form.birthday': e.detail.value })
  },

  chooseAvatar() {
    if (this.data.uploadingAvatar) return
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: res => {
        const path = res.tempFilePaths && res.tempFilePaths[0]
        if (path) this.uploadAvatar(path)
      }
    })
  },

  uploadAvatar(path) {
    this.setData({ uploadingAvatar: true })
    request.upload('/api/file/upload', path)
      .then(url => {
        this.setData({ 'form.avatar': url })
        wx.showToast({ title: '头像已上传', icon: 'success' })
      })
      .catch(err => {
        wx.showToast({ title: err.msg || err.message || '头像上传失败', icon: 'none' })
      })
      .finally(() => this.setData({ uploadingAvatar: false }))
  },

  onAuthInput(e) {
    const key = e.currentTarget.dataset.key
    this.setData({ [`authForm.${key}`]: e.detail.value })
  },

  saveProfile() {
    if (this.data.saving) return
    const form = this.data.form
    if (!form.nickname.trim()) {
      wx.showToast({ title: '请输入昵称', icon: 'none' })
      return
    }

    this.setData({ saving: true })
    request.put('/api/auth/profile', {
      ...form,
      nickname: form.nickname.trim(),
      phone: form.phone.trim(),
      avatar: form.avatar.trim(),
      birthday: form.birthday || null
    }).then(user => {
      wx.setStorageSync('yljn_userinfo', user)
      this.setData({
        avatarText: (user.nickname || '用户').substring(0, 1),
        form: {
          nickname: user.nickname || '',
          avatar: user.avatar || '',
          phone: user.phone || '',
          gender: user.gender || 0,
          birthday: user.birthday || ''
        }
      })
      wx.showToast({ title: '已保存', icon: 'success' })
    }).finally(() => {
      this.setData({ saving: false })
    })
  },

  submitAuth(e) {
    const type = Number(e.currentTarget.dataset.type)
    const item = this.data.authItems.find(auth => auth.type === type)
    if (item && item.disabled) return

    const authForm = this.data.authForm
    const authTipMap = {
      2: { title: '车产认证拍照要求', tips: ['手持车钥匙，以方向盘为背景', '做对应手势，拍照验证'] },
      3: { title: '房产认证拍照要求', tips: ['拍摄房产证封面', '确保证件清晰完整'] },
      4: { title: '达人认证材料要求', tips: ['上传作品、技能证明或证书照片', '材料需清晰完整，便于平台审核'] }
    }

    if (!authForm.realName.trim() || !authForm.idCard.trim()) {
      wx.showToast({ title: '请填写真实姓名和证件号', icon: 'none' })
      return
    }

    if (type === 1) {
      this._doSubmitAuth(type, authForm.realName.trim(), authForm.idCard.trim(), [])
      return
    }

    if (type === 2 || type === 3 || type === 4) {
      const photo = this.data.certPhotos[type]
      if (!photo) {
        const info = authTipMap[type]
        wx.showModal({
          title: info.title,
          content: info.tips.join('\n'),
          confirmText: '拍照',
          success: (res) => {
            if (res.confirm) this.chooseCertPhoto(type)
          }
        })
        return
      }
      this._doSubmitAuth(type, authForm.realName.trim(), authForm.idCard.trim(), [photo])
      return
    }

    this._doSubmitAuth(type, authForm.realName.trim(), authForm.idCard.trim(), [])
  },

  _doSubmitAuth(type, realName, idCard, certImages) {
    request.post('/api/auth/certification', {
      authType: type,
      realName,
      idCard,
      certImages
    }).then(() => {
      wx.showToast({ title: '已提交审核', icon: 'success' })
      this.loadProfile()
    })
  },

  chooseCertPhoto(type) {
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: res => {
        const path = res.tempFilePaths && res.tempFilePaths[0]
        if (!path) return
        wx.showLoading({ title: '上传中...' })
        request.upload('/api/file/upload', path)
          .then(url => {
            this.setData({ [`certPhotos.${type}`]: url })
            wx.showToast({ title: '照片已上传', icon: 'success' })
          })
          .catch(() => wx.showToast({ title: '上传失败', icon: 'none' }))
          .finally(() => wx.hideLoading())
      }
    })
  },

  removeCertPhoto(e) {
    const type = Number(e.currentTarget.dataset.type)
    this.setData({ [`certPhotos.${type}`]: '' })
  },
})
