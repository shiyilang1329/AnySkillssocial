Page({
  goReport() {
    wx.navigateTo({ url: '/pages/report/list' })
  },

  copySupport() {
    wx.setClipboardData({
      data: 'support@anyskills.local',
      success: () => wx.showToast({ title: '已复制', icon: 'success' })
    })
  }
})
