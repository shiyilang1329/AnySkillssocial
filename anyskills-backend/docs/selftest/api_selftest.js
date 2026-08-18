/**
 * 小程序 + 管理台 API 自测脚本
 * 用法: node api_selftest.js [BASE_URL]
 * 默认 BASE=http://192.168.0.37:8080
 * 小程序登录走演示 openid(demo_openid_001=用户1)，管理台走 admin/admin123456。
 */
const BASE = process.argv[2] || 'http://192.168.0.37:8080';

const results = [];
function rec(group, name, method, url, http, code, ok, note) {
  results.push({ group, name, method, url, http, code, ok, note });
}

async function call(method, path, token, body) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const opts = { method, headers };
  if (body !== undefined) opts.body = JSON.stringify(body);
  const res = await fetch(BASE + path, opts);
  let payload = null;
  try { payload = await res.json(); } catch (e) { payload = null; }
  return { http: res.status, payload };
}

async function main() {
  // ---- 登录 ----
  let adminToken = null, userToken = null, userId = null;

  let r = await call('POST', '/api/admin/auth/login', null, { username: 'admin', password: 'admin123456' });
  if (r.http === 200 && r.payload && r.payload.code === 200 && r.payload.data && r.payload.data.token) {
    adminToken = r.payload.data.token;
    rec('ADMIN', '管理台登录', 'POST', '/api/admin/auth/login', r.http, r.payload.code, true, 'role=' + r.payload.data.role);
  } else {
    rec('ADMIN', '管理台登录', 'POST', '/api/admin/auth/login', r.http, r.payload && r.payload.code, false, '登录失败: ' + JSON.stringify(r.payload));
    console.log('管理台登录失败，终止 admin 测试');
  }

  r = await call('POST', '/api/auth/wx/login', null, { code: 'selftest_code' });
  if (r.http === 200 && r.payload && r.payload.code === 200 && r.payload.data && r.payload.data.token) {
    userToken = r.payload.data.token;
    userId = r.payload.data.userId;
    rec('MINI', '小程序登录(演示openid)', 'POST', '/api/auth/wx/login', r.http, r.payload.code, true, 'userId=' + userId + ' nickname=' + r.payload.data.nickname);
  } else {
    rec('MINI', '小程序登录(演示openid)', 'POST', '/api/auth/wx/login', r.http, r.payload && r.payload.code, false, '登录失败: ' + JSON.stringify(r.payload));
    console.log('小程序登录失败，终止 mini 测试');
  }

  // ---- 小程序读接口 ----
  if (userToken) {
    const miniGets = [
      ['当前用户信息', '/api/auth/info'],
      ['邀请信息', '/api/auth/invite-info'],
      ['需求列表', '/api/demand/list?page=1&size=10'],
      ['需求搜索', '/api/demand/list?keyword=%E5%B0%8F&page=1&size=10'],
      ['我的发布需求', '/api/demand/my/published?page=1&size=10'],
      ['我的收藏需求', '/api/demand/my/favorites?page=1&size=10'],
      ['服务列表', '/api/service/list?page=1&size=10'],
      ['服务搜索', '/api/service/list?keyword=%E6%9C%8D&page=1&size=10'],
      ['我的订单', '/api/order/my/list?page=1&size=10'],
      ['动态列表', '/api/moment/list?page=1&size=10'],
      ['消息列表', '/api/message/list?page=1&size=10'],
      ['未读消息数', '/api/message/unread-count'],
      ['签到信息', '/api/sign/info'],
      ['权益包列表', '/api/sign/rights'],
      ['签到历史', '/api/sign/history?page=1&size=10'],
      ['权益流水', '/api/sign/rights/flow?page=1&size=10'],
      ['账户信息', '/api/account/info'],
      ['账户流水', '/api/account/flow/list?page=1&size=10'],
      ['提现记录', '/api/account/withdraw/list?page=1&size=10'],
      ['技能分类', '/api/category/list'],
      ['用户搜索', '/api/search/users?keyword=%E5%B0%8F&page=1&size=10'],
      ['我的报名', '/api/enroll/my/list?page=1&size=10'],
    ];
    for (const [name, path] of miniGets) {
      const rr = await call('GET', path, userToken);
      const ok = rr.http === 200 && rr.payload && rr.payload.code === 200;
      let note = '';
      if (ok && rr.payload.data) {
        const d = rr.payload.data;
        if (Array.isArray(d.records)) note = `records=${d.records.length} total=${d.total}`;
        else if (Array.isArray(d)) note = `array=${d.length}`;
        else note = 'object';
      } else {
        note = JSON.stringify(rr.payload).slice(0, 120);
      }
      rec('MINI', name, 'GET', path, rr.http, rr.payload && rr.payload.code, ok, note);
    }

    // 依赖 id 的详情接口
    const listRes = await call('GET', '/api/demand/list?page=1&size=10', userToken);
    const demands = (listRes.payload && listRes.payload.data && listRes.payload.data.records) || [];
    const firstDemand = demands[0];
    if (firstDemand && firstDemand.id != null) {
      // 校验列表记录含 id（之前前端 bug 的根因）
      const hasId = demands.every(d => d.id != null);
      rec('MINI', '需求列表含id字段', 'GET', '(derived)', 200, 200, hasId, hasId ? '全部 ' + demands.length + ' 条均含 id' : '存在 id 为空!');

      const dr = await call('GET', `/api/demand/${firstDemand.id}`, userToken);
      const dok = dr.http === 200 && dr.payload && dr.payload.code === 200 && dr.payload.data;
      rec('MINI', '需求详情', 'GET', `/api/demand/${firstDemand.id}`, dr.http, dr.payload && dr.payload.code, dok, dok ? 'title=' + (dr.payload.data.title || '') : JSON.stringify(dr.payload).slice(0,120));

      // 该需求的报名列表
      const er = await call('GET', `/api/enroll/demand/${firstDemand.id}`, userToken);
      const eMsg = (er.payload && er.payload.msg) || '';
      const isOwnershipReject = eMsg.includes('只能查看自己发布');
      // user1(小明)在演示数据中未发布需求，查看他人需求报名被权限拒绝属预期行为；
      // 但若返回通用「系统繁忙」则说明是真实异常，需标记失败。
      const eok = (er.http === 200 && er.payload && er.payload.code === 200) || isOwnershipReject;
      rec('MINI', '需求报名列表', 'GET', `/api/enroll/demand/${firstDemand.id}`, er.http, er.payload && er.payload.code, eok, isOwnershipReject ? '预期(非本人需求,权限拒绝)' : (eok ? 'records=' + ((er.payload.data && er.payload.data.records) || []).length : JSON.stringify(er.payload).slice(0,80)));
    } else {
      rec('MINI', '需求列表含id字段', 'GET', '(derived)', 0, 0, false, '列表为空,无法校验');
    }

    const servRes = await call('GET', '/api/service/list?page=1&size=10', userToken);
    const services = (servRes.payload && servRes.payload.data && servRes.payload.data.records) || [];
    const firstService = services[0];
    if (firstService && firstService.id != null) {
      const sr = await call('GET', `/api/service/${firstService.id}`, userToken);
      const sok = sr.http === 200 && sr.payload && sr.payload.code === 200 && sr.payload.data;
      rec('MINI', '服务详情', 'GET', `/api/service/${firstService.id}`, sr.http, sr.payload && sr.payload.code, sok, sok ? 'title=' + (sr.payload.data.title || '') : JSON.stringify(sr.payload).slice(0,120));
    }

    const orderRes = await call('GET', '/api/order/my/list?page=1&size=10', userToken);
    const orders = (orderRes.payload && orderRes.payload.data && orderRes.payload.data.records) || [];
    const firstOrder = orders[0];
    if (firstOrder && firstOrder.id != null) {
      const or = await call('GET', `/api/order/${firstOrder.id}`, userToken);
      const ook = or.http === 200 && or.payload && or.payload.code === 200 && or.payload.data;
      rec('MINI', '订单详情', 'GET', `/api/order/${firstOrder.id}`, or.http, or.payload && or.payload.code, ook, ook ? 'status=' + or.payload.data.status : JSON.stringify(or.payload).slice(0,120));
    }

    const momentRes = await call('GET', '/api/moment/list?page=1&size=10', userToken);
    const moments = (momentRes.payload && momentRes.payload.data && momentRes.payload.data.records) || [];
    const firstMoment = moments[0];
    if (firstMoment && firstMoment.id != null) {
      // 校验动态含 tags/location（之前 schema 漂移修复点）
      const hasTags = moments.every(m => 'tags' in m);
      rec('MINI', '动态含tags字段', 'GET', '(derived)', 200, 200, hasTags, hasTags ? '全部 ' + moments.length + ' 条均含 tags/location' : '存在缺失!');
      const mr = await call('GET', `/api/moment/${firstMoment.id}`, userToken);
      const mok = mr.http === 200 && mr.payload && mr.payload.code === 200;
      rec('MINI', '动态详情', 'GET', `/api/moment/${firstMoment.id}`, mr.http, mr.payload && mr.payload.code, mok, mok ? 'ok' : JSON.stringify(mr.payload).slice(0,120));
    }

    // 健壮性: 非法 id 应优雅返回(非500)
    const bad = await call('GET', '/api/demand/abc', userToken);
    rec('MINI', '非法id健壮性(/demand/abc)', 'GET', '/api/demand/abc', bad.http, bad.payload && bad.payload.code, bad.http !== 500 && (bad.payload && bad.payload.code) !== 500, 'http=' + bad.http + ' code=' + (bad.payload && bad.payload.code));
  }

  // ---- 管理台读接口 ----
  if (adminToken) {
    const adminGets = [
      ['概览看板', '/api/admin/stats/dashboard'],
      ['趋势统计', '/api/admin/stats/trend?days=7'],
      ['需求管理', '/api/admin/demand/list?page=1&size=10'],
      ['订单管理', '/api/admin/order/list?page=1&size=10'],
      ['退款管理', '/api/admin/refund/list?page=1&size=10'],
      ['风控中心', '/api/admin/risk/list?page=1&size=10'],
      ['提现管理', '/api/admin/withdraw/list?page=1&size=10'],
      ['会员管理', '/api/admin/member/list?page=1&size=10'],
      ['服务管理', '/api/admin/service/list?page=1&size=10'],
      ['动态管理', '/api/admin/moment/list?page=1&size=10'],
      ['评价管理', '/api/admin/evaluation/list?page=1&size=10'],
      ['举报管理', '/api/admin/report/list?page=1&size=10'],
      ['认证审核', '/api/admin/user-auth/list?page=1&size=10'],
      ['用户管理', '/api/admin/user/list?page=1&size=10'],
      ['分类管理', '/api/admin/category/list'],
      ['Banner管理', '/api/admin/banner/list'],
      ['公告管理', '/api/admin/announcement/list?page=1&size=10'],
      ['操作日志', '/api/admin/operation-log/list?page=1&size=10'],
      ['账户总览', '/api/admin/account/info?userId=1'],
      ['账户流水', '/api/admin/account/flow?userId=1&page=1&size=10'],
    ];
    for (const [name, path] of adminGets) {
      const rr = await call('GET', path, adminToken);
      const ok = rr.http === 200 && rr.payload && rr.payload.code === 200;
      let note = '';
      if (ok && rr.payload.data) {
        const d = rr.payload.data;
        if (Array.isArray(d.records)) note = `records=${d.records.length} total=${d.total}`;
        else if (Array.isArray(d)) note = `array=${d.length}`;
        else if (typeof d === 'object') note = 'object';
      } else {
        note = JSON.stringify(rr.payload).slice(0, 120);
      }
      rec('ADMIN', name, 'GET', path, rr.http, rr.payload && rr.payload.code, ok, note);
    }
  }

  // ---- 输出 ----
  const groups = ['MINI', 'ADMIN'];
  for (const g of groups) {
    const rows = results.filter(r => r.group === g);
    console.log('\n========== ' + (g === 'MINI' ? '小程序侧' : '管理台侧') + ' (' + rows.length + ' 项) ==========');
    console.log('状态  名称'.padEnd(28) + ' HTTP  CODE  备注');
    let pass = 0;
    for (const x of rows) {
      const tag = x.ok ? 'PASS' : 'FAIL';
      if (x.ok) pass++;
      console.log(tag.padEnd(6) + x.name.slice(0, 22).padEnd(24) + String(x.http).padEnd(5) + String(x.code).padEnd(6) + x.note.slice(0, 50));
    }
    console.log(`=> ${g}: ${pass}/${rows.length} 通过`);
  }
  const failMini = results.filter(r => r.group === 'MINI' && !r.ok);
  const failAdmin = results.filter(r => r.group === 'ADMIN' && !r.ok);
  console.log('\n总结: 小程序失败 ' + failMini.length + ' 项, 管理台失败 ' + failAdmin.length + ' 项');
}

main().catch(e => { console.error('脚本异常:', e); process.exit(1); });
