const config = require('./config.js')

const getBaseURL = () => config.baseURL

// ---- 401 自动重登机制 ----
let _reLoginPromise = null

const clearAuth = () => {
  wx.removeStorageSync(config.tokenKey)
  wx.removeStorageSync(config.userInfoKey)
  wx.removeStorageSync(config.userIdKey)
}

/**
 * 触发重新登录（全局只保持一个 Promise，防止并发多次 wx.login）
 */
const ensureReLogin = () => {
  if (_reLoginPromise) return _reLoginPromise
  _reLoginPromise = new Promise((resolve, reject) => {
    wx.login({
      success: (res) => {
        const cached = wx.getStorageSync(config.userInfoKey) || {}
        wx.request({
          url: getBaseURL() + '/api/auth/wx/login',
          method: 'POST',
          data: {
            code: res.code,
            nickname: cached.nickname || '',
            avatar: cached.avatar || '',
            gender: cached.gender || 0
          },
          header: { 'Content-Type': 'application/json' },
          success: (resp) => {
            const d = resp.data
            if (resp.statusCode === 200 && d && (d.code === 200 || d.code === 0)) {
              const result = d.data
              wx.setStorageSync(config.tokenKey, result.token)
              wx.setStorageSync(config.userInfoKey, result)
              wx.setStorageSync(config.userIdKey, result.userId)
              resolve(result)
            } else {
              reject(d)
            }
          },
          fail: reject
        })
      },
      fail: reject
    })
  }).finally(() => { _reLoginPromise = null })
  return _reLoginPromise
}

// ---- 请求核心 ----

const buildHeader = (header = {}) => {
  const token = wx.getStorageSync(config.tokenKey)
  return {
    'Content-Type': 'application/json',
    ...header,
    ...(token ? { Authorization: `Bearer ${token}` } : {})
  }
}

/**
 * 判断响应是否为 401（HTTP 401 或 data.code 401 均算）
 */
const is401 = (response) => {
  if (response.statusCode === 401) return true
  const d = response.data
  return d && d.code === 401
}

const handleResponse = (response) => {
  const { statusCode, data } = response

  // 401 在调用方统一处理（自动重试），这里只处理非 401 情况
  if (statusCode !== 200) {
    wx.showToast({ title: `请求失败(${statusCode})`, icon: 'none' })
    return Promise.reject(response)
  }

  if (data && (data.code === 200 || data.code === 0)) {
    return Promise.resolve(data.data !== undefined ? data.data : data)
  }

  wx.showToast({ title: (data && (data.msg || data.message)) || '请求失败', icon: 'none' })
  return Promise.reject(data || response)
}

const doRequest = (options) => {
  return new Promise((resolve, reject) => {
    const url = getBaseURL() + options.url
    wx.request({
      url,
      method: options.method || 'GET',
      data: options.data || {},
      header: buildHeader(options.header),
      timeout: options.timeout || config.timeout,
      success: (response) => {
        if (response.statusCode !== 200 || (response.data && response.data.code && response.data.code !== 200 && response.data.code !== 0)) {
          console.warn('[request]', options.method || 'GET', url, response.statusCode, response.data)
        }
        resolve(response)
      },
      fail: (error) => {
        console.error('[request fail]', options.method || 'GET', url, error)
        wx.showToast({ title: '网络连接失败', icon: 'none' })
        reject(error)
      }
    })
  })
}

const request = (options) => {
  return doRequest(options).then(response => {
    // 401 → 清除 token → 重新登录 → 自动重试原请求（仅一次）
    if (is401(response) && !options._retried) {
      clearAuth()
      return ensureReLogin().then(() => {
        return request({ ...options, _retried: true })
      }).catch(() => {
        wx.showToast({ title: '登录失败，请重试', icon: 'none' })
        return Promise.reject(response)
      })
    }
    return handleResponse(response)
  })
}

const get = (url, data = {}, options = {}) => request({ url, method: 'GET', data, ...options })
const post = (url, data = {}, options = {}) => request({ url, method: 'POST', data, ...options })
const put = (url, data = {}, options = {}) => request({ url, method: 'PUT', data, ...options })
const del = (url, data = {}, options = {}) => request({ url, method: 'DELETE', data, ...options })

const doUpload = (url, filePath, formData, options) => {
  const token = wx.getStorageSync(config.tokenKey)
  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: getBaseURL() + url,
      filePath,
      name: options.name || 'file',
      formData,
      header: {
        ...(options.header || {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {})
      },
      success: (res) => {
        try {
          const data = JSON.parse(res.data)
          resolve({ statusCode: res.statusCode, data })
        } catch (error) {
          reject(error)
        }
      },
      fail: (error) => {
        wx.showToast({ title: '上传失败', icon: 'none' })
        reject(error)
      }
    })
  })
}

const upload = (url, filePath, formData = {}, options = {}) => {
  return doUpload(url, filePath, formData, options).then(response => {
    const { statusCode, data } = response
    // 401 自动重登 + 重试
    if ((statusCode === 401 || (data && data.code === 401)) && !options._retried) {
      clearAuth()
      return ensureReLogin().then(() => {
        return upload(url, filePath, formData, { ...options, _retried: true })
      }).catch(() => {
        wx.showToast({ title: '登录失败，请重试', icon: 'none' })
        return Promise.reject(data)
      })
    }
    if (data && (data.code === 200 || data.code === 0)) {
      return data.data
    }
    wx.showToast({ title: (data && data.msg) || '上传失败', icon: 'none' })
    return Promise.reject(data)
  })
}

module.exports = {
  get,
  post,
  put,
  del,
  delete: del,
  upload,
  getBaseURL,
  ensureReLogin
}
