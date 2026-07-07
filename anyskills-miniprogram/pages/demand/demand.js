const api = require('../../api/index.js')
const categoryUtil = require('../../utils/category.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    id: null,
    isEdit: false,
    form: {
      title: '',
      demandType: 1,
      categoryId: 1,
      content: '',
      serviceTime: '',
      serviceAddress: '',
      rewardAmount: '',
      interviewEnabled: 0,
      interviewAmount: '',
      enrollLimit: 1,
      genderLimit: 0,
      ageMin: '',
      ageMax: '',
      skillText: '',
      isTop: 0
    },
    categories: [],
    selectedCategoryName: '请选择分类',
    rights: {
      publishCount: 0,
      topCount: 0
    },
    images: [],
    topDisabled: true,
    submitting: false
  },

  onLoad(options = {}) {
    this.loadCategories()
    this.loadRights()
    if (options.id) {
      this.enterEditMode(options.id)
    }
  },

  onShow() {
    const editId = wx.getStorageSync('yljn_edit_demand_id')
    wx.removeStorageSync('yljn_edit_demand_id')
    if (!editId || String(editId) === String(this.data.id)) return
    this.enterEditMode(editId)
  },

  enterEditMode(id) {
    this.setData({ id, isEdit: true })
    wx.setNavigationBarTitle({ title: '编辑需求' })
    this.loadDemand(id)
  },

  resetCreateMode() {
    this.setData({
      id: null,
      isEdit: false,
      form: {
        title: '',
        demandType: 1,
        categoryId: this.data.form.categoryId || 1,
        content: '',
        serviceTime: '',
        serviceAddress: '',
        rewardAmount: '',
        interviewEnabled: 0,
        interviewAmount: '',
        enrollLimit: 1,
        genderLimit: 0,
        ageMin: '',
        ageMax: '',
        skillText: '',
        isTop: 0
      },
      images: []
    })
    wx.setNavigationBarTitle({ title: '发布需求' })
  },

  loadCategories() {
    categoryUtil.loadCategories(1).then(categories => {
      const categoryId = this.data.form.categoryId || (categories[0] && categories[0].id) || ''
      this.setData({
        categories,
        'form.categoryId': categoryId,
        selectedCategoryName: categoryUtil.categoryName(categories, categoryId)
      })
    }).catch(() => {})
  },

  loadRights() {
    api.sign.getRights().then(rights => {
      const topCount = Number(rights.topCount || 0)
      this.setData({
        rights,
        topDisabled: topCount <= 0
      })
    }).catch(() => {})
  },

  loadDemand(id) {
    api.demand.getMyDetail(id).then(detail => {
      const serviceTime = detail.serviceTime ? String(detail.serviceTime).replace('T', ' ').slice(0, 19) : ''
      this.setData({
        form: {
          title: detail.title || '',
          demandType: detail.demandType || 1,
          categoryId: detail.categoryId || 1,
          content: detail.content || '',
          serviceTime,
          serviceAddress: detail.serviceAddress || '',
          longitude: detail.longitude,
          latitude: detail.latitude,
          rewardAmount: detail.rewardAmount === 0 ? 0 : (detail.rewardAmount || ''),
          interviewEnabled: detail.interviewEnabled || 0,
          interviewAmount: detail.interviewAmount || '',
          enrollLimit: detail.enrollLimit || 0,
          genderLimit: detail.genderLimit || 0,
          ageMin: detail.ageMin || '',
          ageMax: detail.ageMax || '',
          skillText: Array.isArray(detail.skillTags) ? detail.skillTags.join(' ') : '',
          isTop: detail.isTop || 0
        },
        images: (detail.images || []).map(url => ({
          path: url,
          url,
          uploading: false
        }))
      })
      this.setData({
        selectedCategoryName: categoryUtil.categoryName(this.data.categories, detail.categoryId)
      })
    }).catch(err => {
      wx.showToast({ title: err.msg || '加载失败', icon: 'none' })
    })
  },

  onInput(e) {
    const key = e.currentTarget.dataset.key
    this.setData({ [`form.${key}`]: e.detail.value })
  },

  onCategoryChange(e) {
    const category = this.data.categories[Number(e.detail.value)]
    if (!category) return
    this.setData({
      'form.categoryId': category.id,
      selectedCategoryName: category.name
    })
  },

  onDemandTypeChange(e) {
    this.setData({ 'form.demandType': Number(e.detail.value) + 1 })
  },

  onGenderChange(e) {
    this.setData({ 'form.genderLimit': Number(e.detail.value) })
  },

  toggleInterview(e) {
    this.setData({ 'form.interviewEnabled': e.detail.value ? 1 : 0 })
  },

  toggleTop(e) {
    const checked = !!e.detail.value
    if (checked && this.data.topDisabled) {
      this.setData({ 'form.isTop': 0 })
      wx.showToast({ title: '暂无置顶次数，可开通黄金/黑金会员获取', icon: 'none' })
      return
    }
    this.setData({ 'form.isTop': checked ? 1 : 0 })
  },

  chooseLocation() {
    wx.chooseLocation({
      success: (res) => {
        this.setData({
          'form.serviceAddress': res.address || res.name,
          'form.latitude': res.latitude,
          'form.longitude': res.longitude
        })
      }
    })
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
    const form = this.data.form
    if (!form.title || !form.categoryId || !form.serviceTime || !form.serviceAddress || form.rewardAmount === '' || form.rewardAmount === null || form.rewardAmount === undefined) {
      wx.showToast({ title: '请补全必填信息', icon: 'none' })
      return
    }
    const rewardAmount = Number(form.rewardAmount)
    if (Number.isNaN(rewardAmount) || rewardAmount < 0 || (rewardAmount > 0 && rewardAmount < 10)) {
      wx.showToast({ title: '悬赏填0表示无悬赏；有悬赏最低10元', icon: 'none' })
      return
    }
    const payload = {
      ...form,
      categoryId: Number(form.categoryId),
      rewardAmount,
      interviewAmount: form.interviewEnabled ? Number(form.interviewAmount) : null,
      enrollLimit: Number(form.enrollLimit) || 0,
      ageMin: form.ageMin ? Number(form.ageMin) : null,
      ageMax: form.ageMax ? Number(form.ageMax) : null,
      skillTags: form.skillText ? form.skillText.split(/[,，\s]+/).filter(Boolean) : [],
      isTop: this.data.isEdit ? 0 : Number(form.isTop || 0)
    }

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })

    this.uploadImages()
      .then(images => {
        payload.images = images
        return this.data.isEdit
          ? api.demand.update(this.data.id, payload).then(() => this.data.id)
          : api.demand.publish(payload)
      })
      .then(id => {
        wx.hideLoading()
        wx.showToast({ title: this.data.isEdit ? '保存成功' : '发布成功', icon: 'success' })
        setTimeout(() => wx.redirectTo({ url: `/pages/demand/detail?id=${id}` }), 1000)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || (this.data.isEdit ? '保存失败' : '发布失败'), icon: 'none' })
      })
      .finally(() => this.setData({ submitting: false }))
  },

  uploadImages() {
    return uploadUtil.uploadImages(this)
  },

  goPreview() {
    const form = this.data.form
    if (!form.title) {
      wx.showToast({ title: '请先填写标题', icon: 'none' })
      return
    }
    const app = getApp()
    app.globalData.demandPreviewData = {
      ...form,
      images: this.data.images
    }
    wx.navigateTo({ url: '/pages/demand/preview' })
  }
})
