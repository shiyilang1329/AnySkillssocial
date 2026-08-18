const api = require('../../api/index.js')

Page({
  data: {
    tabs: ['需求', '服务', '用户'],
    tab: 0,
    keyword: '',
    inputValue: '',
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    demands: [],
    services: [],
    users: []
  },

  onLoad(options) {
    const keyword = options.keyword ? decodeURIComponent(options.keyword) : ''
    const tab = options.tab !== undefined ? Number(options.tab) : 0
    this.setData({
      keyword,
      inputValue: keyword,
      tab: [0, 1, 2].includes(tab) ? tab : 0
    })
    if (keyword) {
      this.search(true)
    }
  },

  onInput(e) {
    this.setData({ inputValue: e.detail.value })
  },

  submitSearch() {
    const keyword = (this.data.inputValue || '').trim()
    if (!keyword) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' })
      return
    }
    this.setData({ keyword })
    this.search(true)
  },

  changeTab(e) {
    const tab = Number(e.currentTarget.dataset.tab)
    if (tab === this.data.tab) return
    this.setData({ tab })
    if (this.data.keyword) {
      this.search(true)
    }
  },

  search(refresh = false) {
    if (this.data.loading || !this.data.keyword) return
    const page = refresh ? 1 : this.data.page
    const params = {
      page,
      size: this.data.size,
      keyword: this.data.keyword
    }
    this.setData({ loading: true })

    const task = this.data.tab === 0
      ? api.demand.getList({ ...params, orderBy: 1 })
      : this.data.tab === 1
        ? api.service.getList({ ...params, level: null })
        : api.search.searchUsers(params)

    task.then(result => {
      const records = this.formatRecords(result.records || [])
      const patch = {
        page: page + 1,
        hasMore: records.length >= this.data.size
      }
      if (this.data.tab === 0) {
        patch.demands = refresh ? records : this.data.demands.concat(records)
      } else if (this.data.tab === 1) {
        patch.services = refresh ? records : this.data.services.concat(records)
      } else {
        patch.users = refresh ? records : this.data.users.concat(records)
      }
      this.setData(patch)
    }).catch(err => {
      wx.showToast({ title: err.msg || '搜索失败', icon: 'none' })
    }).finally(() => {
      this.setData({ loading: false })
      wx.stopPullDownRefresh()
    })
  },

  formatRecords(records) {
    if (this.data.tab === 0) {
      return records.map(item => ({
        ...item,
        serviceTimeText: formatTime(item.serviceTime)
      }))
    }
    if (this.data.tab === 1) {
      return records.map(item => {
        const nickname = item.userNickname || '用户'
        return {
          ...item,
          nickname,
          avatarText: nickname.substring(0, 1),
          price: Math.round(Number(item.price || 0)),
          tags: item.tags && item.tags.length ? item.tags : ['普通服务']
        }
      })
    }
    return records.map(item => {
      const nickname = item.nickname || '用户'
      return {
        ...item,
        nickname,
        avatarText: nickname.substring(0, 1),
        memberLevelText: ['普通用户', '白银会员', '黄金会员', '黑金会员'][item.memberLevel] || '普通用户',
        authText: buildAuthText(item)
      }
    })
  },

  onDemandTap(e) {
    wx.navigateTo({ url: `/pages/demand/detail?id=${e.detail.id}` })
  },

  onServiceTap(e) {
    wx.navigateTo({ url: `/pages/service/detail?id=${e.detail.id}` })
  },

  onUserTap(e) {
    wx.navigateTo({ url: `/pages/user/profile?id=${e.detail.id}` })
  },

  onPullDownRefresh() {
    this.search(true)
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.search(false)
    }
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

function formatTime(value) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  return text.length > 16 ? text.slice(0, 16) : text
}
