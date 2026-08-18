const api = require('../../api/index.js')
const categoryUtil = require('../../utils/category.js')
const uploadUtil = require('../../utils/upload.js')

Page({
  data: {
    id: '',
    mode: 'create',
    form: {
      title: '',
      categoryId: 1,
      price: '',
      priceUnit: '次',
      serviceArea: '',
      tagText: '',
      content: '',
      level: 0
    },
    categories: [],
    selectedCategoryName: '请选择分类',
    levelOptions: ['普通服务', '官方认证', '名人服务（平台开通）'],
    canOfficial: false,
    images: [],
    submitting: false
  },

  onLoad(options = {}) {
    this.loadCategories()
    this.loadPublishPermission()
    if (options.id) {
      this.setData({
        id: options.id,
        mode: 'edit'
      })
      wx.setNavigationBarTitle({ title: '编辑服务' })
      this.loadService(options.id)
    }
  },

  loadPublishPermission() {
    api.auth.getInfo().then(user => {
      const canOfficial = Number(user.talentAuth || 0) === 1
      this.setData({ canOfficial, levelOptions: canOfficial
        ? ['普通服务', '官方认证', '名人服务（平台开通）']
        : ['普通服务', '名人服务（平台开通）']
      })
    }).catch(() => {})
  },

  loadCategories() {
    categoryUtil.loadCategories(2).then(categories => {
      const categoryId = this.data.form.categoryId || (categories[0] && categories[0].id) || ''
      this.setData({
        categories,
        'form.categoryId': categoryId,
        selectedCategoryName: categoryUtil.categoryName(categories, categoryId)
      })
    }).catch(() => {})
  },

  loadService(id) {
    wx.showLoading({ title: '加载中...' })
    api.service.getMyDetail(id)
      .then(service => {
        this.setData({
          form: {
            title: service.title || '',
            categoryId: service.categoryId || 1,
            price: service.price || '',
            priceUnit: service.priceUnit || '次',
            serviceArea: service.serviceArea || '',
            tagText: service.tags ? service.tags.join(',') : '',
            content: service.content || '',
            level: service.level || 0,
            longitude: service.longitude,
            latitude: service.latitude
          },
          images: (service.images || []).map(url => ({
            path: url,
            url,
            uploading: false
          }))
        })
        this.setData({
          selectedCategoryName: categoryUtil.categoryName(this.data.categories, service.categoryId)
        })
      })
      .catch(err => wx.showToast({ title: err.msg || '加载失败', icon: 'none' }))
      .finally(() => wx.hideLoading())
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

  onLevelChange(e) {
    const index = Number(e.detail.value)
    const selected = this.data.levelOptions[index] || '普通服务'
    if (selected.indexOf('名人服务') === 0) {
      wx.showToast({ title: '名人服务需由平台审核开通', icon: 'none' })
      this.setData({ 'form.level': 0 })
      return
    }
    const level = selected === '官方认证' ? 1 : 0
    if (level === 1 && !this.data.canOfficial) {
      wx.showToast({ title: '请先通过达人认证', icon: 'none' })
      this.setData({ 'form.level': 0 })
      return
    }
    this.setData({ 'form.level': level })
  },

  chooseLocation() {
    wx.chooseLocation({
      success: (res) => {
        this.setData({
          'form.serviceArea': res.address || res.name,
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
    if (!form.title || !form.categoryId || !form.price || !form.serviceArea) {
      wx.showToast({ title: '请补全标题、分类、价格和区域', icon: 'none' })
      return
    }

    const price = Number(form.price)
    if (Number.isNaN(price) || price < 0) {
      wx.showToast({ title: '服务价格不正确', icon: 'none' })
      return
    }

    const payload = {
      title: form.title.trim(),
      categoryId: Number(form.categoryId),
      content: form.content,
      price,
      priceUnit: form.priceUnit || '次',
      serviceArea: form.serviceArea,
      longitude: form.longitude,
      latitude: form.latitude,
      tags: form.tagText ? form.tagText.split(/[,，\s]+/).filter(Boolean) : [],
      level: Number(form.level || 0)
    }
    // 名人分区只能由后台授予，发布者编辑时保留已有后台等级。
    if (this.data.mode === 'edit' && Number(form.level) === 2) delete payload.level

    this.setData({ submitting: true })
    wx.showLoading({ title: '提交中...' })

    this.uploadImages()
      .then(images => {
        payload.images = images
        return this.data.mode === 'edit'
          ? api.service.update(this.data.id, payload).then(() => this.data.id)
          : api.service.publish(payload)
      })
      .then(id => {
        wx.hideLoading()
        wx.showToast({ title: this.data.mode === 'edit' ? '保存成功' : '发布成功', icon: 'success' })
        setTimeout(() => {
          wx.redirectTo({ url: `/pages/service/detail?id=${id}` })
        }, 800)
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({ title: err.msg || '提交失败', icon: 'none' })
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
    app.globalData.servicePreviewData = {
      form: this.data.form,
      images: this.data.images,
      categories: this.data.categories,
      selectedCategoryName: this.data.selectedCategoryName
    }
    wx.navigateTo({ url: '/pages/service/preview' })
  }
})
