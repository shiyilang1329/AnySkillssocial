/**
 * 签到与权益相关API
 */
const request = require('../utils/request.js')

const signApi = {
  daily() { return request.post('/api/sign/daily') },
  getInfo() { return request.get('/api/sign/info') },
  getRights() { return request.get('/api/sign/rights') },
  buyPackage(packageId) { return request.post(`/api/sign/rights/package?packageId=${packageId}`) },
  getRightsFlow(params) { return request.get('/api/sign/rights/flow', params) },
  getHistory(params) { return request.get('/api/sign/history', params) }
}

module.exports = signApi
