/**
 * 全局状态管理
 * 提供用户信息、权益、未读数等共享状态
 * 
 * 使用方式：
 *   const store = require('../../store/index.js')
 *   store.getUserInfo().then(info => ...)
 *   store.on('userInfoChanged', callback)
 */
const api = require('../api/index.js')
const request = require('../utils/request.js')

const TOKEN_KEY = 'yljn_token'
const USER_KEY = 'yljn_userinfo'
const USERID_KEY = 'yljn_userId'

const MEMBER_LEVELS = ['普通用户', '白银会员', '黄金会员', '黑金会员']

// tabBar 中「我的」页索引（app.json 顺序：0首页/1抢单/2发布/3订单/4我的）
const MINE_TAB_INDEX = 4

const state = {
  userInfo: null,
  rights: null,
  unreadMessage: 0,
  unreadChat: 0,
  _listeners: {}
}

function emit(event, data) {
  const listeners = state._listeners[event] || []
  listeners.forEach(fn => {
    try { fn(data) } catch (e) {}
  })
}

function on(event, fn) {
  if (!state._listeners[event]) state._listeners[event] = []
  state._listeners[event].push(fn)
}

function off(event, fn) {
  const listeners = state._listeners[event] || []
  state._listeners[event] = listeners.filter(f => f !== fn)
}

function isLoggedIn() {
  return !!wx.getStorageSync(TOKEN_KEY)
}

function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || ''
}

function getUserId() {
  return wx.getStorageSync(USERID_KEY) || ''
}

function setUserInfo(info) {
  state.userInfo = info
  wx.setStorageSync(USER_KEY, info)
  wx.setStorageSync(USERID_KEY, info.userId || info.id)
  emit('userInfoChanged', info)
}

function getUserInfo() {
  if (state.userInfo) return Promise.resolve(state.userInfo)
  const cached = wx.getStorageSync(USER_KEY)
  if (cached) {
    state.userInfo = cached
    return Promise.resolve(cached)
  }
  if (!isLoggedIn()) return Promise.resolve(null)
  // 发起 /api/auth/info 请求，若 401 由 request.js 自动重登 + 重试
  return api.auth.getInfo().then(info => {
    setUserInfo(info)
    return info
  }).catch(() => {
    return wx.getStorageSync(USER_KEY) || null
  })
}

function getMemberLevelText(level) {
  return MEMBER_LEVELS[level] || '普通用户'
}

function getAvatarText(name) {
  return (name || '未').substring(0, 1)
}

function loadRights() {
  return api.sign.getRights().then(rights => {
    state.rights = rights
    emit('rightsChanged', rights)
    return rights
  }).catch(() => state.rights)
}

function getRights() {
  if (state.rights) return Promise.resolve(state.rights)
  return loadRights()
}

function loadUnreadCounts() {
  return Promise.all([
    api.message.getUnreadCount().catch(() => ({ count: 0 })),
    api.chat.getUnreadCount().catch(() => ({ count: 0 }))
  ]).then(([msgRes, chatRes]) => {
    state.unreadMessage = msgRes.count || 0
    state.unreadChat = chatRes.count || 0
    emit('unreadChanged', { message: state.unreadMessage, chat: state.unreadChat })
    syncTabBarBadge()
    return { message: state.unreadMessage, chat: state.unreadChat }
  })
}

// 将未读总数同步到「我的」tabBar 角标；非 tabBar 上下文调用时静默忽略
function syncTabBarBadge() {
  const total = (state.unreadMessage || 0) + (state.unreadChat || 0)
  try {
    if (total > 0) {
      wx.setTabBarBadge({
        index: MINE_TAB_INDEX,
        text: total > 99 ? '99+' : String(total)
      })
    } else {
      wx.removeTabBarBadge({ index: MINE_TAB_INDEX })
    }
  } catch (e) {
    // 非 tabBar 页面调用时 setTabBarBadge 可能抛错，忽略即可
  }
}

function clearAuth() {
  state.userInfo = null
  state.rights = null
  wx.removeStorageSync(TOKEN_KEY)
  wx.removeStorageSync(USER_KEY)
  wx.removeStorageSync(USERID_KEY)
  emit('userInfoChanged', null)
}

async function ensureLogin() {
  if (isLoggedIn()) {
    const info = await getUserInfo()
    if (info) {
      return info
    }
  }
  // 复用 request.js 的并发锁，多页面同时调用只触发一次 wx.login
  return request.ensureReLogin().then(result => {
    setUserInfo(result)
    return result
  })
}

module.exports = {
  on,
  off,
  isLoggedIn,
  getToken,
  getUserId,
  getUserInfo,
  setUserInfo,
  getMemberLevelText,
  getAvatarText,
  loadRights,
  getRights,
  loadUnreadCounts,
  syncTabBarBadge,
  clearAuth,
  ensureLogin,
  get state() { return state }
}
