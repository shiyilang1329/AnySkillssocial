const api = require('../../api/index.js')

Page({
  data: {
    id: null,
    service: {},
    provider: {},
    contact: {},
    loading: true,
    ordering: false
  },

  onLoad(options) {
    // 严格校验服务 id，拦截 undefined / null / 非数字，避免打到后端触发 500
    const raw = options && options.id
    const id = raw != null ? String(raw).trim() : ''
    if (!id || id === 'undefined' || id === 'null' || !/^\d+$/.test(id)) {
      wx.showToast({ title: '缺少服务ID', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1200)
      return
    }
    this.setData({ id })
    this.loadDetail()
  },

  loadDetail() {
    this.setData({ loading: true })
    wx.showLoading({ title: '加载中...' })
    api.service.getDetail(this.data.id).then(result => {
      const nickname = result.userNickname || '服务者'
      const provider = {
        avatar: result.userAvatar,
        nickname,
        avatarText: nickname.substring(0, 1),
        memberLevelText: ['普通用户', '白银会员', '黄金会员', '黑金会员'][result.memberLevel] || '普通用户'
      }

      this.setData({
        service: this.formatService(result),
        contact: {
          unlocked: result.contactUnlocked === 1,
          phone: result.contactPhone || '',
          contacts: normalizeContacts(result.contacts, result.contactPhone)
        },
        provider,
        loading: false
      })
    }).catch(err => {
      wx.showToast({ title: err.msg || '加载失败', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1200)
    }).finally(() => {
      wx.hideLoading()
      wx.stopPullDownRefresh()
    })
  },

  formatService(item) {
    return {
      ...item,
      price: Math.round(Number(item.price || 0)),
      rating: Number(item.rating || 5).toFixed(1),
      tags: item.tags && item.tags.length ? item.tags : ['普通服务'],
      images: item.images || [],
      priceUnit: item.priceUnit || '次',
      serviceArea: item.serviceArea || '区域待定',
      content: item.content || '服务者暂未填写详细说明'
    }
  },

  unlockContact() {
    if (this.data.contact.unlocked) {
      this.callContact()
      return
    }

    wx.showModal({
      title: '解锁联系方式',
      content: '优先消耗1次联系方式解锁权益；权益不足时将扣除现金账户10元，确定继续吗？',
      success: (res) => {
        if (!res.confirm) {
          return
        }

        wx.showLoading({ title: '解锁中...' })
        api.service.unlockContact(this.data.id).then(result => {
          wx.hideLoading()
          this.setData({
            contact: {
              unlocked: true,
              phone: result.phone || '',
              contacts: normalizeContacts(result.contacts, result.phone)
            },
            'service.contactUnlocked': 1,
            'service.contactPhone': result.phone || '',
            'service.contacts': normalizeContacts(result.contacts, result.phone)
          })
          const title = result.costType === 'cash'
            ? '已扣现金10元'
            : result.costType === 'rights'
              ? `已消耗${result.costRights || 1}次权益`
              : result.costType === 'member'
                ? '会员免费解锁'
                : '解锁成功'
          wx.showToast({ title, icon: 'success' })
        }).catch(err => {
          wx.hideLoading()
          wx.showToast({ title: err.msg || '解锁失败', icon: 'none' })
        })
      }
    })
  },

  callContact() {
    const phone = this.data.contact.phone || this.data.service.contactPhone
    if (!phone) {
      const contacts = this.data.contact.contacts || []
      if (contacts.length > 0) {
        wx.setClipboardData({ data: contacts[0].contactValue })
        return
      }
      wx.showToast({ title: '对方暂未填写联系方式', icon: 'none' })
      return
    }

    wx.makePhoneCall({
      phoneNumber: phone
    })
  },

  copyContact(e) {
    const value = e.currentTarget.dataset.value
    if (!value) return
    wx.setClipboardData({ data: value })
  },

  createOrder() {
    if (this.data.ordering) return
    wx.showModal({
      title: '确认下单',
      content: `确认购买该服务？订单金额 ¥${this.data.service.price}`,
      success: (res) => {
        if (!res.confirm) {
          return
        }
        this.setData({ ordering: true })
        wx.showLoading({ title: '下单中...' })
        api.service.order(this.data.id).then(orderId => {
          wx.hideLoading()
          wx.showToast({ title: '下单成功', icon: 'success' })
          setTimeout(() => {
            wx.navigateTo({ url: `/pages/order/detail?id=${orderId}` })
          }, 600)
        }).catch(err => {
          wx.hideLoading()
          wx.showToast({ title: err.msg || '下单失败', icon: 'none' })
        }).finally(() => {
          this.setData({ ordering: false })
        })
      }
    })
  },

  previewImage(e) {
    const url = e.currentTarget.dataset.url
    wx.previewImage({
      current: url,
      urls: this.data.service.images
    })
  },

  onPullDownRefresh() {
    this.loadDetail()
  },

  onShareAppMessage() {
    return {
      title: this.data.service.title || '服务详情',
      path: `/pages/service/detail?id=${this.data.id}`
    }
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
