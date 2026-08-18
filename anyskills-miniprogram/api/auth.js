/**
 * 认证与用户相关API
 */
const request = require('../utils/request.js')

const authApi = {
  wxLogin(data) { return request.post('/api/auth/wx/login', data) },
  refresh() { return request.post('/api/auth/refresh') },
  logout() { return request.post('/api/auth/logout') },
  getInfo() { return request.get('/api/auth/info') },
  getInviteInfo() { return request.get('/api/auth/invite-info') },
  updateProfile(data) { return request.put('/api/auth/profile', data) },
  submitCertification(data) { return request.post('/api/auth/certification', data) },
  getCertifications() { return request.get('/api/auth/certifications') }
}

module.exports = authApi
