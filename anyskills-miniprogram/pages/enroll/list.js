const api = require('../../api/index.js')

Page({
  data: {
    demandId: null,
    list: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    auditingId: null,
    unlockingId: null
  },

  onLoad(options) {
    this.setData({ demandId: options.demandId || null })
    this.loadList(true)
  },

  loadList(refresh = false) {
    if (!this.data.demandId || this.data.loading) return
    const page = refresh ? 1 : this.data.page
    this.setData({ loading: true })

    api.enroll.getByDemand(this.data.demandId, { page, size: this.data.size })
      .then(result => {
        const records = (result.records || []).map(item => ({
          ...item,
          statusText: item.status === 0 ? '待审核' : item.status === 1 ? '已通过' : item.status === 2 ? '已拒绝' : '已取消',
          contacts: normalizeContacts(item.contacts, item.userPhone)
        }))
        this.setData({
          list: refresh ? records : this.data.list.concat(records),
          page: page + 1,
          hasMore: records.length >= this.data.size,
          loading: false
        })
      })
      .catch(err => {
        this.setData({ loading: false })
        wx.showToast({ title: err.msg || '加载失败', icon: 'none' })
      })
  },

  audit(e) {
    const id = Number(e.currentTarget.dataset.id)
    const auditResult = Number(e.currentTarget.dataset.result)
    if (!id || this.data.auditingId) return
    this.setData({ auditingId: id })
    api.enroll.audit(id, auditResult)
      .then(() => {
        wx.showToast({ title: '操作成功', icon: 'success' })
        this.loadList(true)
      })
      .catch(err => wx.showToast({ title: err.msg || '操作失败', icon: 'none' }))
      .finally(() => this.setData({ auditingId: null }))
  },

  unlockContact(e) {
    const id = Number(e.currentTarget.dataset.id)
    if (!id || this.data.unlockingId) return

    wx.showModal({
      title: '解锁联系方式',
      content: '同一需求首位报名者免费解锁，之后每位消耗1次联系方式解锁权益。',
      success: (res) => {
        if (!res.confirm) return
        this.setData({ unlockingId: id })
        wx.showLoading({ title: '解锁中...' })
        api.enroll.unlockContact(id)
          .then(result => {
            wx.hideLoading()
            const cost = result.contactUnlockCost || 0
            wx.showToast({ title: cost > 0 ? '已消耗1次权益' : '解锁成功', icon: 'success' })
            this.loadList(true)
          })
          .catch(err => {
            wx.hideLoading()
            wx.showToast({ title: err.msg || '解锁失败', icon: 'none' })
          })
          .finally(() => this.setData({ unlockingId: null }))
      }
    })
  },

  callPhone(e) {
    const phone = e.currentTarget.dataset.phone
    if (!phone) {
      wx.showToast({ title: '对方暂未绑定手机号', icon: 'none' })
      return
    }
    wx.makePhoneCall({ phoneNumber: phone })
  },

  copyContact(e) {
    const value = e.currentTarget.dataset.value
    if (!value) return
    wx.setClipboardData({ data: value })
  },

  goOrder(e) {
    const orderId = e.currentTarget.dataset.id
    if (!orderId) return
    wx.navigateTo({ url: `/pages/order/detail?id=${orderId}` })
  },

  onPullDownRefresh() {
    this.loadList(true)
    setTimeout(() => wx.stopPullDownRefresh(), 800)
  },

  onReachBottom() {
    if (this.data.hasMore) this.loadList(false)
  }
})

function normalizeContacts(contacts, phone) {
  const list = (contacts || []).map(item => ({
    ...item,
    contactTypeText: item.contactTypeText || typeTextOf(item.contactType)
  }))
  if (phone && !list.some(item => Number(item.contactType) === 3 && item.contactValue === phone)) {
    list.push({
      contactType: 3,
      contactTypeText: '手机',
      contactValue: phone
    })
  }
  return list
}

function typeTextOf(type) {
  const value = Number(type)
  if (value === 1) return '微信'
  if (value === 2) return 'QQ'
  if (value === 3) return '手机'
  if (value === 4) return '与你APP'
  return '联系方式'
}
