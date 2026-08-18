const config = {
  // 真机调试必须使用电脑的局域网 IP，不能使用 127.0.0.1/localhost。
  baseURL: 'http://192.168.0.37:8080',
  timeout: 10000,
  tokenKey: 'yljn_token',
  userInfoKey: 'yljn_userinfo',
  userIdKey: 'yljn_userId',
  pageSize: 10,
  video: {
    maxSize: 50 * 1024 * 1024,
    maxDuration: 60,
    minDuration: 15
  },
  image: {
    maxSize: 5 * 1024 * 1024,
    maxCount: 9
  }
}

module.exports = config
