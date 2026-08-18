// pages/signin/signin.js
const request = require('../../utils/request.js')

Page({
  data: {
    userInfo: {},
    rights: {},
    signInInfo: {
      hasSigned: false,
      continuousDays: 0,
      monthSignCount: 0,
      daysToReward: 7
    },
    signInRecords: [],
    currentYear: 0,
    currentMonth: 0,
    calendarDays: [],
    rewardRules: [
      { days: 1, reward: '每日签到：发布机会+1，浏览次数刷新至20次' },
      { days: 1, reward: '首日签到：通用权益+1' },
      { days: 7, reward: '连续7天：联系方式解锁次数+1' }
    ],
    loading: true
  },

  onLoad() {
    const now = new Date()
    this.setData({
      currentYear: now.getFullYear(),
      currentMonth: now.getMonth() + 1
    })
    // 首次加载由 onShow 触发 loadData，避免重复请求
  },

  onShow() {
    // 每次显示页面时刷新数据
    this.loadData()
  },

  // 加载数据
  loadData() {
    this.loadUserInfo()
    this.loadRights()
    this.loadSignInInfo()
    this.loadSignInRecords()
  },

  // 加载用户信息
  loadUserInfo() {
    request.get('/api/auth/info').then(result => {
      this.setData({ userInfo: result })
    }).catch(() => {})
  },

  // 加载权益信息
  loadRights() {
    request.get('/api/sign/rights').then(result => {
      this.setData({ rights: result })
    }).catch(() => {})
  },

  // 加载签到信息
  loadSignInInfo() {
    request.get('/api/sign/info').then(result => {
      this.setData({
        signInInfo: this.normalizeSignInfo(result),
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  // 加载签到记录
  loadSignInRecords() {
    const { currentYear, currentMonth } = this.data
    const monthStr = `${currentYear}-${String(currentMonth).padStart(2, '0')}`

    request.get('/api/sign/history', {
      month: monthStr
    }).then(result => {
      this.setData({
        signInRecords: result || []
      })

      // 生成日历
      this.generateCalendar()
    }).catch(() => {})
  },

  // 生成日历
  generateCalendar() {
    const { currentYear, currentMonth, signInRecords } = this.data

    // 获取当月第一天是星期几
    const firstDay = new Date(currentYear, currentMonth - 1, 1).getDay()

    // 获取当月总天数
    const daysInMonth = new Date(currentYear, currentMonth, 0).getDate()

    // 获取今天
    const today = new Date()
    const isCurrentMonth = today.getFullYear() === currentYear && today.getMonth() + 1 === currentMonth
    const todayDate = today.getDate()

    const calendar = []

    // 添加当月日期
    for (let i = 1; i <= daysInMonth; i++) {
      const dateStr = `${currentYear}-${String(currentMonth).padStart(2, '0')}-${String(i).padStart(2, '0')}`
      const isSigned = signInRecords.some(record => {
        return typeof record === 'string' ? record === dateStr : record.signDate === dateStr
      })
      const isToday = isCurrentMonth && i === todayDate

      calendar.push({
        date: i,
        type: isToday ? 'today' : 'normal',
        signed: isSigned,
        gridColumnStart: i === 1 ? firstDay + 1 : ''
      })
    }

    this.setData({
      calendarDays: calendar
    })
  },

  // 签到
  signIn() {
    const { signInInfo, loading } = this.data

    if (loading) {
      return
    }

    if (signInInfo.hasSigned) {
      wx.showToast({
        title: '今日已签到',
        icon: 'none'
      })
      return
    }

    if (this.data.userInfo.realNameAuth !== 1) {
      wx.showModal({
        title: '需要实名认证',
        content: '完成实名认证后才可签到领取权益。',
        confirmText: '去认证',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/mine/profile' })
          }
        }
      })
      return
    }

    wx.showLoading({ title: '签到中...' })

    request.post('/api/sign/daily').then(result => {
      wx.hideLoading()

      // 显示签到成功动画和奖励
      this.showSignInSuccess(this.normalizeSignInfo(result))

      // 刷新数据
      setTimeout(() => {
        this.loadData()
      }, 1500)
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({
        title: err.msg || '签到失败',
        icon: 'none'
      })
    })
  },

  // 显示签到成功
  showSignInSuccess(result) {
    const { continuousDays } = result

    wx.showModal({
      title: '签到成功！',
      content: `已连续签到${continuousDays}天\n获得奖励：${result.rewardDesc || this.getRewardText(continuousDays)}`,
      showCancel: false,
      confirmText: '太棒了'
    })
  },

  // 获取奖励文本
  getRewardText(days) {
    if (days >= 7) return '发布机会+1，浏览次数刷新至20次，解锁次数+1'
    if (days === 1) return '发布机会+1，浏览次数刷新至20次，通用权益+1'
    return '发布机会+1，浏览次数刷新至20次'
  },

  normalizeSignInfo(result = {}) {
    return {
      ...result,
      hasSigned: !!result.hasSigned,
      continuousDays: Number(result.continuousDays || 0),
      monthSignCount: Number(result.monthSignCount || 0),
      daysToReward: Number(result.daysToReward || 0)
    }
  },

  // 查看签到记录
  viewRecords() {
    const { signInRecords, currentYear, currentMonth } = this.data
    wx.showToast({
      title: `${currentYear}年${currentMonth}月已签到 ${signInRecords.length} 天`,
      icon: 'none'
    })
  },

  // 切换月份
  changeMonth(e) {
    const type = e.currentTarget.dataset.type
    let { currentYear, currentMonth } = this.data

    if (type === 'prev') {
      currentMonth--
      if (currentMonth < 1) {
        currentMonth = 12
        currentYear--
      }
    } else {
      currentMonth++
      if (currentMonth > 12) {
        currentMonth = 1
        currentYear++
      }
    }

    this.setData({
      currentYear,
      currentMonth
    })

    this.loadSignInRecords()
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadData()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 1000)
  }
})
