const BASE = 'http://192.168.0.37:8080';
(async () => {
  const login = await fetch(BASE + '/api/auth/wx/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ code: 'test' })
  }).then(r => r.json());
  const token = login.data && login.data.token;
  console.log('login.code =', login.code, '| token_len =', (token || '').length);

  const h = { 'Authorization': 'Bearer ' + token };

  const abc = await fetch(BASE + '/api/demand/abc', { headers: h });
  const abcBody = await abc.text();
  console.log('GET /api/demand/abc -> HTTP', abc.status, '| body:', abcBody, '(期望 code=400)');

  const ok = await fetch(BASE + '/api/demand/1', { headers: h });
  console.log('GET /api/demand/1   -> HTTP', ok.status, '(期望 200)');
})().catch(e => console.log('ERR', e.message));
