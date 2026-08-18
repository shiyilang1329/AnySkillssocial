const api = require('../../api/index.js')

const TYPE_OPTIONS = [
  { value: 1, label: '微信' },
  { value: 2, label: 'QQ' },
  { value: 3, label: '手机' },
  { value: 4, label: '与你APP' }
]

Page({
  data: {
    list: [],
    typeOptions: TYPE_OPTIONS,
    typeLabels: TYPE_OPTIONS.map(item => item.label),
    form: {
      id: null,
      contactType: 1,
      contactTypeIndex: 0,
      contactTypeText: '微信',
      contactValue: ''
    },
    editing: false,
    loading: false
  },

  onLoad() {
    this.loadList()
  },

  onPullDownRefresh() {
    this.loadList().finally(() => wx.stopPullDownRefresh())
  },

  loadList() {
    this.setData({ loading: true })
    return api.contact.getList()
      .then(result => {
        this.setData({ list: (result || []).map(formatContact) })
      })
      .catch(err => wx.showToast({ title: err.msg || '加载失败', icon: 'none' }))
      .finally(() => this.setData({ loading: false }))
  },

  onTypeChange(e) {
    const index = Number(e.detail.value || 0)
    const option = TYPE_OPTIONS[index]
    this.setData({
      'form.contactTypeIndex': index,
      'form.contactType': option.value,
      'form.contactTypeText': option.label
    })
  },

  onValueInput(e) {
    this.setData({ 'form.contactValue': e.detail.value })
  },

  edit(e) {
    const id = Number(e.currentTarget.dataset.id)
    const item = this.data.list.find(contact => contact.id === id)
    if (!item) return
    const index = TYPE_OPTIONS.findIndex(option => option.value === item.contactType)
    this.setData({
      editing: true,
      form: {
        id: item.id,
        contactType: item.contactType,
        contactTypeIndex: index >= 0 ? index : 0,
        contactTypeText: item.contactTypeText,
        contactValue: item.contactValue
      }
    })
  },

  resetForm() {
    this.setData({
      editing: false,
      form: {
        id: null,
        contactType: 1,
        contactTypeIndex: 0,
        contactTypeText: '微信',
        contactValue: ''
      }
    })
  },

  save() {
    const form = this.data.form
    const value = (form.contactValue || '').trim()
    if (!value) {
      wx.showToast({ title: '请填写联系方式', icon: 'none' })
      return
    }
    const payload = {
      contactType: form.contactType,
      contactValue: value
    }
    wx.showLoading({ title: '保存中...' })
    const task = this.data.editing
      ? api.contact.update(form.id, payload)
      : api.contact.create(payload)
    task.then(() => {
      wx.showToast({ title: '已保存', icon: 'success' })
      this.resetForm()
      this.loadList()
    }).catch(err => {
      wx.showToast({ title: err.msg || '保存失败', icon: 'none' })
    }).finally(() => wx.hideLoading())
  },

  remove(e) {
    const id = Number(e.currentTarget.dataset.id)
    if (!id) return
    wx.showModal({
      title: '删除联系方式',
      content: '删除后，别人解锁联系方式时将不再看到这一项。',
      success: (res) => {
        if (!res.confirm) return
        api.contact.delete(id)
          .then(() => {
            wx.showToast({ title: '已删除', icon: 'success' })
            this.setData({ list: this.data.list.filter(item => item.id !== id) })
            if (this.data.form.id === id) {
              this.resetForm()
            }
          })
          .catch(err => wx.showToast({ title: err.msg || '删除失败', icon: 'none' }))
      }
    })
  },

  copy(e) {
    const value = e.currentTarget.dataset.value
    if (!value) return
    wx.setClipboardData({ data: value })
  }
})

function formatContact(item = {}) {
  const typeText = item.contactTypeText || typeTextOf(item.contactType)
  return {
    ...item,
    contactTypeText: typeText
  }
}

function typeTextOf(type) {
  const option = TYPE_OPTIONS.find(item => item.value === Number(type))
  return option ? option.label : '未知'
}
