/**
 * 站内消息相关API
 */
const request = require('../utils/request.js')

const messageApi = {
  getList(params) { return request.get('/api/message/list', params) },
  getUnreadCount() { return request.get('/api/message/unread-count') },
  markRead(id) { return request.post(`/api/message/${id}/read`) },
  markAllRead() { return request.post('/api/message/read-all') }
}

module.exports = messageApi
