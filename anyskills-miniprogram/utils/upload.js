const request = require('./request.js')

const DEFAULT_DATA_KEY = 'images'
const DEFAULT_UPLOAD_URL = '/api/file/upload'

const getImages = (page, dataKey = DEFAULT_DATA_KEY) => page.data[dataKey] || []

const chooseImages = (page, options = {}) => {
  const dataKey = options.dataKey || DEFAULT_DATA_KEY
  const maxCount = options.maxCount || 6
  const images = getImages(page, dataKey)
  const remaining = maxCount - images.length

  if (remaining <= 0) {
    wx.showToast({ title: options.maxToast || `最多上传${maxCount}张图片`, icon: 'none' })
    return
  }

  wx.chooseImage({
    count: remaining,
    sizeType: options.sizeType || ['compressed'],
    sourceType: options.sourceType || ['album', 'camera'],
    success: (res) => {
      const nextImages = images.concat((res.tempFilePaths || []).map(path => ({
        path,
        url: '',
        uploading: false
      })))
      page.setData({ [dataKey]: nextImages })
    }
  })
}

const previewImage = (page, index, options = {}) => {
  const images = getImages(page, options.dataKey)
  const urls = images.map(item => item.url || item.path).filter(Boolean)
  if (!urls.length) return

  wx.previewImage({
    current: urls[index] || urls[0],
    urls
  })
}

const removeImage = (page, index, options = {}) => {
  const dataKey = options.dataKey || DEFAULT_DATA_KEY
  page.setData({
    [dataKey]: getImages(page, dataKey).filter((_, itemIndex) => itemIndex !== index)
  })
}

const uploadImages = (page, options = {}) => {
  const dataKey = options.dataKey || DEFAULT_DATA_KEY
  const uploadUrl = options.uploadUrl || DEFAULT_UPLOAD_URL
  const images = getImages(page, dataKey)

  if (!images.length) {
    return Promise.resolve([])
  }

  return Promise.all(images.map((item, index) => {
    if (item.url) {
      return Promise.resolve(item.url)
    }

    page.setData({ [`${dataKey}[${index}].uploading`]: true })
    return request.upload(uploadUrl, item.path, options.formData || {}, { name: options.name || 'file' })
      .then(url => {
        page.setData({
          [`${dataKey}[${index}].url`]: url,
          [`${dataKey}[${index}].uploading`]: false
        })
        return url
      })
      .catch(error => {
        page.setData({ [`${dataKey}[${index}].uploading`]: false })
        throw error
      })
  }))
}

module.exports = {
  chooseImages,
  previewImage,
  removeImage,
  uploadImages
}
