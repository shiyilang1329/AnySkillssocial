/**
 * 订单相关API
 */
const request = require('../utils/request.js')

const orderApi = {
  getMyList(params) { return request.get('/api/order/my/list', params) },
  getDetail(id) { return request.get(`/api/order/${id}`) },
  checkin(data) { return request.post('/api/order/checkin', data) },
  confirm(id) { return request.post(`/api/order/${id}/confirm`) },
  cancel(id) { return request.post(`/api/order/${id}/cancel`) }
}

module.exports = orderApi
