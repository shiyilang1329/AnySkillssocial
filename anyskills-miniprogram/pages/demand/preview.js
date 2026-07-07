Page({
  data: {
    form: null,
    images: [],
    genderText: '不限',
    demandTypeText: '短期',
    rewardUnitText: '元悬赏',
    skillTags: []
  },

  onLoad() {
    const app = getApp()
    const form = app.globalData.demandPreviewData
    if (!form) {
      wx.showToast({ title: '暂无预览数据', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
      return
    }
    delete app.globalData.demandPreviewData

    const genderMap = { 0: '不限', 1: '仅男', 2: '仅女' }
    const demandTypeMap = { 1: '短期需求', 2: '长期需求' }
    const skillTags = form.skillText ? form.skillText.split(/[,，\s]+/).filter(Boolean) : []

    this.setData({
      form,
      images: form.images || [],
      genderText: genderMap[form.genderLimit] || '不限',
      demandTypeText: demandTypeMap[form.demandType] || '短期',
      rewardUnitText: Number(form.rewardAmount) === 0 ? '无悬赏' : '元悬赏',
      skillTags
    })
  }
})
