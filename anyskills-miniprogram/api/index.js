/**
 * API统一入口
 * 使用示例：
 *   const api = require('../../api/index.js')
 *   api.auth.getInfo().then(...)
 *   api.demand.getList({ page: 1 }).then(...)
 */
const auth = require('./auth.js')
const demand = require('./demand.js')
const enroll = require('./enroll.js')
const service = require('./service.js')
const order = require('./order.js')
const account = require('./account.js')
const sign = require('./sign.js')
const chat = require('./chat.js')
const message = require('./message.js')
const moment = require('./moment.js')
const common = require('./common.js')

module.exports = {
  auth,
  demand,
  enroll,
  service,
  order,
  account,
  sign,
  chat,
  message,
  moment,
  contact: common.contact,
  evaluation: common.evaluation,
  report: common.report,
  block: common.block,
  follow: common.follow,
  search: common.search,
  member: common.member,
  category: common.category,
  banner: common.banner,
  file: common.file
}
