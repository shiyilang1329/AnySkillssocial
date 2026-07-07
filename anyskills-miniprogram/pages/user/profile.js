const api = require('../../api/index.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
    id: null,
    profile: {},
    services: [],
    demands: [],
    stats: [],
    authTags: [],
    avatarText: '用',
    memberLevelText: '普通用户',
    authText: '未认证',
    followed: false,
    blocked: false,
    loading: true
  },

  onLoad(options) {
    if (!options.id) {
      wx.showToast({ title: '缺少用户ID', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1000)
      return
    }
    this.setData({ id: Number(options.id) })
    this.loadProfile()
  },

  loadProfile() {
    this.setData({ loading: true })
    const id = this.data.id
    Promise.all([
      api.search.getUserProfile(id),
      api.block.getStatus(id).catch(() => false)
    ]).then(([profile, blocked]) => {
      const nickname = profile.nickname || '用户'
      this.setData({
        profile,
        services: (profile.recentServices || []).map(formatService),
        demands: (profile.recentDemands || []).map(formatDemand),
        stats: buildStats(profile),
        authTags: buildAuthTags(profile),
        avatarText: nickname.substring(0, 1),
        memberLevelText: ['普通用户', '白银会员', '黄金会员', '黑金会员'][profile.memberLevel] || '普通用户',
        authText: buildAuthText(profile),
        followed: !!profile.followed,
        blocked,
        loading: false
      })
    }).catch(err => {
      wx.showToast({ title: err.msg || '加载失败', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).finally(() => {
      wx.stopPullDownRefresh()
    })
  },

  toggleBlock() {
    const id = this.data.id
    wx.showModal({
      title: this.data.blocked ? '解除拉黑' : '拉黑用户',
      content: this.data.blocked ? '解除后可重新看到对方发布的需求和服务。' : '拉黑后将不再看到对方发布的需求和服务。',
      success: (res) => {
        if (!res.confirm) return
        const task = this.data.blocked ? api.block.unblock(id) : api.block.block(id)
        task.then(() => {
          this.setData({ blocked: !this.data.blocked })
          wx.showToast({ title: this.data.blocked ? '已拉黑' : '已解除', icon: 'success' })
        }).catch(err => wx.showToast({ title: err.msg || '操作失败', icon: 'none' }))
      }
    })
  },

  goService(e) {
    wx.navigateTo({ url: `/pages/service/detail?id=${e.currentTarget.dataset.id}` })
  },

  goDemand(e) {
    wx.navigateTo({ url: `/pages/demand/detail?id=${e.currentTarget.dataset.id}` })
  },

  goChat() {
    wx.navigateTo({ url: `/pages/chat/detail?peerId=${this.data.id}&nickname=${encodeURIComponent(this.data.profile.nickname || '用户')}` })
  },

  toggleFollow() {
    const nextFollowed = !this.data.followed
    const task = nextFollowed
      ? api.follow.follow(this.data.id)
      : api.follow.unfollow(this.data.id)
    task.then(() => {
      const profile = {
        ...this.data.profile,
        followed: nextFollowed,
        followerCount: Math.max(0, Number(this.data.profile.followerCount || 0) + (nextFollowed ? 1 : -1))
      }
      this.setData({
        profile,
        followed: nextFollowed,
        stats: buildStats(profile)
      })
      wx.showToast({ title: nextFollowed ? '已关注' : '已取消关注', icon: 'success' })
    }).catch(err => {
      wx.showToast({ title: err.msg || '操作失败', icon: 'none' })
    })
  },

  unlockWechat() {
    const firstService = this.data.services[0]
    if (firstService && firstService.id) {
      wx.navigateTo({ url: `/pages/service/detail?id=${firstService.id}` })
      return
    }
    wx.showToast({ title: '该用户暂无可解锁服务', icon: 'none' })
  },

  trustQuery() {
    wx.showModal({
      title: '诚信查询',
      content: `信用分 ${this.data.profile.creditScore || 100}，违约 ${this.data.profile.violationCount || 0} 次。若联系方式异常，可在订单或举报页提交截图。`,
      showCancel: false
    })
  },

  reportUser() {
    wx.navigateTo({
      url: `/pages/report/user?reportedId=${this.data.id}&nickname=${encodeURIComponent(this.data.profile.nickname || '用户')}`
    })
  },

  onPullDownRefresh() {
    this.loadProfile()
  }
})

function buildAuthText(item) {
  const labels = []
  if (item.realNameAuth === 1) labels.push('实名')
  if (item.carAuth === 1) labels.push('车产')
  if (item.houseAuth === 1) labels.push('房产')
  if (item.talentAuth === 1) labels.push('达人')
  return labels.length ? labels.join(' / ') : '未认证'
}

function buildAuthTags(item) {
  const tags = []
  if (item.realNameAuth === 1) tags.push({ text: '实名', type: 'real' })
  if (item.talentAuth === 1) tags.push({ text: '达人', type: 'talent' })
  if (item.carAuth === 1) tags.push({ text: '车产', type: 'car' })
  if (item.houseAuth === 1) tags.push({ text: '房产', type: 'house' })
  if (!tags.length) tags.push({ text: '未认证', type: 'muted' })
  return tags
}

function buildStats(item) {
  const serviceCount = Number(item.serviceCount || 0)
  const demandCount = Number(item.demandCount || 0)
  return [
    { label: '粉丝', value: item.followerCount || 0 },
    { label: '关注', value: item.followingCount || 0 },
    { label: '在售', value: serviceCount },
    { label: '招募', value: demandCount },
    { label: '信用分', value: item.creditScore || 100 },
  ]
}

function formatService(item = {}) {
  return {
    ...item,
    priceText: Math.round(Number(item.price || 0)),
    tags: item.tags && item.tags.length ? item.tags : ['普通服务']
  }
}

function formatDemand(item = {}) {
  return {
    ...item,
    serviceTimeText: formatTime(item.serviceTime)
  }
}
