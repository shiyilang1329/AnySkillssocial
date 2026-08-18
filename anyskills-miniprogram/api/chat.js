/**
 * 私信聊天相关API
 */
const request = require('../utils/request.js')

const chatApi = {
  getConversations(params) { return request.get('/api/chat/conversations', params) },
  getUnreadCount() { return request.get('/api/chat/unread-count') },
  getMessages(peerId, params) { return request.get(`/api/chat/${peerId}/messages`, params) },
  sendMessage(peerId, data) { return request.post(`/api/chat/${peerId}/messages`, data) },
  markRead(peerId) { return request.post(`/api/chat/${peerId}/read`) }
}

module.exports = chatApi
