/**
 * 账户与支付相关API
 */
const request = require('../utils/request.js')

const accountApi = {
  getInfo() { return request.get('/api/account/info') },
  getFlowList(params) { return request.get('/api/account/flow/list', params) },
  getFlowDetail(id) { return request.get(`/api/account/flow/${id}`) },
  getWithdrawList(params) { return request.get('/api/account/withdraw/list', params) },
  recharge(data) { return request.post('/api/account/recharge', data) },
  withdraw(data) { return request.post('/api/account/withdraw', data) }
}

module.exports = accountApi
