const request = require('../utils/request.js')

const momentApi = {
  publish(data) { return request.post('/api/moment/publish', data) },
  getList(params) { return request.get('/api/moment/list', params) },
  getDetail(id) { return request.get(`/api/moment/${id}`) },
  toggleLike(id) { return request.post(`/api/moment/${id}/like`) },
  comment(id, data) { return request.post(`/api/moment/${id}/comment`, data) },
  reward(id, data) { return request.post(`/api/moment/${id}/reward`, data) },
  delete(id) { return request.del(`/api/moment/${id}`) }
}

module.exports = momentApi
