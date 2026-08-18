const request = require('../../utils/request.js')
const { formatTime } = require('../../utils/common.js')

Page({
  data: {
    inviteCode: '',
    inviteCount: 0,
    recentInvitees: [],
    loading: false
  },

  onLoad() {
    this.loadInviteInfo()
  },

  onPullDownRefresh() {
    this.loadInviteInfo().finally(() => wx.stopPullDownRefresh())
  },

  loadInviteInfo() {
    this.setData({ loading: true })
    return request.get('/api/auth/invite-info')
      .then(info => {
        this.setData({
          inviteCode: info.inviteCode || '',
          inviteCount: info.inviteCount || 0,
          recentInvitees: (info.recentInvitees || []).map(formatInvitee)
        })
      })
      .finally(() => this.setData({ loading: false }))
  },

  copyCode() {
    if (!this.data.inviteCode) return
    wx.setClipboardData({
      data: this.data.inviteCode,
      success: () => wx.showToast({ title: '已复制邀请码', icon: 'success' })
    })
  },

  onShareAppMessage() {
    return {
      title: '来 AnySkills 接单或发布技能服务',
      path: `/pages/index/index?inviteCode=${this.data.inviteCode || ''}`
    }
  }
})

function formatInvitee(item) {
  const nickname = item.nickname || '新用户'
  return {
    ...item,
    nickname,
    avatarText: nickname.substring(0, 1),
    createTimeText: formatTime(item.createTime)
  }
}
