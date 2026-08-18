/**
 * 小程序端共享工具函数
 */

/**
 * 格式化时间字符串（去掉 T，截取到分钟）
 * @param {*} value 时间值
 * @param {number} [sliceEnd=16] 截取结束位置，默认到分钟(YYYY-MM-DD HH:mm)
 * @returns {string}
 */
function formatTime(value, sliceEnd) {
  if (!value) return ''
  const text = String(value).replace('T', ' ')
  const end = sliceEnd || 16
  return text.length > end ? text.slice(0, end) : text
}

/**
 * 格式化时间到秒
 */
function formatTimeFull(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

/**
 * Tab 页面路径列表（与 app.json tabBar 保持一致）
 */
const TAB_PAGES = [
  '/pages/index/index',
  '/pages/grab/grab',
  '/pages/demand/demand',
  '/pages/order/order',
  '/pages/mine/mine'
]

/**
 * 智能跳转：Tab 页用 switchTab，其他用 navigateTo
 */
function smartNavigate(link) {
  if (!link) return
  const url = link.startsWith('/') ? link : '/' + link
  const path = url.split('?')[0]
  if (TAB_PAGES.includes(path)) {
    wx.switchTab({ url: path })
  } else {
    wx.navigateTo({ url })
  }
}

const DEMAND_STATUS_MAP = {
  0: '已下架',
  1: '招募中',
  2: '已满员',
  3: '已完成',
  4: '已取消'
}

/**
 * 格式化需求列表项（统一 rewardAmount / statusText / 时间字段）
 */
function formatDemand(item) {
  return {
    ...item,
    rewardAmount: Math.round(Number(item.rewardAmount || 0)),
    statusText: DEMAND_STATUS_MAP[item.status] || '未知',
    serviceTimeText: formatTime(item.serviceTime),
    createTimeText: formatTime(item.createTime)
  }
}

module.exports = {
  formatTime,
  formatTimeFull,
  formatDemand,
  TAB_PAGES,
  smartNavigate,
  DEMAND_STATUS_MAP
}
