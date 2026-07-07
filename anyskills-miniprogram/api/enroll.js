/**
 * 报名相关API
 */
const request = require('../utils/request.js')

const enrollApi = {
  apply(data) { return request.post('/api/enroll/apply', data) },
  getByDemand(demandId, params) { return request.get(`/api/enroll/demand/${demandId}`, params) },
  audit(enrollId, auditResult) { return request.post(`/api/enroll/${enrollId}/audit?auditResult=${auditResult}`) },
  unlockContact(enrollId) { return request.post(`/api/enroll/${enrollId}/unlock-contact`) },
  getMyList(params) { return request.get('/api/enroll/my/list', params) },
  cancel(enrollId) { return request.post(`/api/enroll/${enrollId}/cancel`) }
}

module.exports = enrollApi
