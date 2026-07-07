/**
 * 需求相关API
 */
const request = require('../utils/request.js')

const demandApi = {
  publish(data) { return request.post('/api/demand/publish', data) },
  getList(params) { return request.get('/api/demand/list', params) },
  getDetail(id) { return request.get(`/api/demand/${id}`) },
  getMyPublished(params) { return request.get('/api/demand/my/published', params) },
  getMyFavorites(params) { return request.get('/api/demand/my/favorites', params) },
  getMyDetail(id) { return request.get(`/api/demand/my/${id}`) },
  update(id, data) { return request.put(`/api/demand/${id}`, data) },
  cancel(id, reason = '用户主动取消') {
    return request.post(`/api/demand/${id}/cancel?reason=${encodeURIComponent(reason)}`)
  },
  delete(id) { return request.del(`/api/demand/${id}`) },
  favorite(id) { return request.post(`/api/demand/${id}/favorite`) },
  unfavorite(id) { return request.del(`/api/demand/${id}/favorite`) }
}

module.exports = demandApi
