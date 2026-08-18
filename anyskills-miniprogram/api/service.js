/**
 * 服务广场相关API
 */
const request = require('../utils/request.js')

const serviceApi = {
  publish(data) { return request.post('/api/service/publish', data) },
  getList(params) { return request.get('/api/service/list', params) },
  getDetail(id) { return request.get(`/api/service/${id}`) },
  unlockContact(id) { return request.post(`/api/service/${id}/unlock-contact`) },
  getMyDetail(id) { return request.get(`/api/service/my/${id}`) },
  order(id, data) { return request.post(`/api/service/${id}/order`, data) },
  getMyPublished(params) { return request.get('/api/service/my/published', params) },
  update(id, data) { return request.put(`/api/service/${id}`, data) },
  updateStatus(id, data) { return request.post(`/api/service/${id}/status`, data) }
}

module.exports = serviceApi
