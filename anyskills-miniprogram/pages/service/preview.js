Page({
  data: {
    form: null,
    images: [],
    categoryName: '',
    priceText: '',
    tags: []
  },

  onLoad() {
    const app = getApp()
    const data = app.globalData.servicePreviewData
    if (!data) {
      wx.showToast({ title: '暂无预览数据', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1500)
      return
    }
    delete app.globalData.servicePreviewData

    const form = data.form || {}
    const tags = form.tagText ? form.tagText.split(/[,，\s]+/).filter(Boolean) : []
    const rawPrice = form.price
    const price = (rawPrice === '' || rawPrice === null || rawPrice === undefined) ? '' : Number(rawPrice)
    this.setData({
      form,
      images: data.images || [],
      categoryName: data.selectedCategoryName || '',
      priceText: price === '' ? '' : (price + (form.priceUnit || '次')),
      tags
    })
  }
})
