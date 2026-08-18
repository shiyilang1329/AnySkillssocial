/**
 * 通用API（联系方式、评价、举报、拉黑、搜索、会员、类别、文件）
 */
const request = require('../utils/request.js')

const contactApi = {
  getList() { return request.get('/api/contact/list') },
  create(data) { return request.post('/api/contact', data) },
  update(id, data) { return request.put(`/api/contact/${id}`, data) },
  delete(id) { return request.del(`/api/contact/${id}`) }
}

const evaluationApi = {
  submit(data) { return request.post('/api/evaluation/submit', data) }
}

const reportApi = {
  submitAppeal(data) { return request.post('/api/report/order-appeal', data) },
  submitUser(data) { return request.post('/api/report/user', data) },
  getMyList(params) { return request.get('/api/report/my/list', params) }
}

const blockApi = {
  block(blockedId) { return request.post(`/api/block/${blockedId}`) },
  unblock(blockedId) { return request.del(`/api/block/${blockedId}`) },
  getList(params) { return request.get('/api/block/list', params) },
  getStatus(blockedId) { return request.get(`/api/block/${blockedId}/status`) }
}

const followApi = {
  follow(userId) { return request.post(`/api/follow/${userId}`) },
  unfollow(userId) { return request.del(`/api/follow/${userId}`) },
  getStatus(userId) { return request.get(`/api/follow/${userId}/status`) }
}

const searchApi = {
  searchUsers(params) { return request.get('/api/search/users', params) },
  getUserProfile(id) { return request.get(`/api/search/users/${id}/profile`) }
}

const memberApi = {
  getStatus() { return request.get('/api/member/status') },
  open(data) { return request.post('/api/member/open', data) }
}

const categoryApi = {
  getList(params) { return request.get('/api/category/list', params) }
}

const bannerApi = {
  getList() { return request.get('/api/banner/list') }
}

const fileApi = {
  upload(filePath, formData) { return request.upload('/api/file/upload', filePath, formData) },
  uploadBatch(files) { return request.post('/api/file/upload/batch', files) },
  delete(fileUrl) { return request.del(`/api/file/delete?fileUrl=${encodeURIComponent(fileUrl)}`) }
}

module.exports = {
  contact: contactApi,
  evaluation: evaluationApi,
  report: reportApi,
  block: blockApi,
  follow: followApi,
  search: searchApi,
  member: memberApi,
  category: categoryApi,
  banner: bannerApi,
  file: fileApi
}
