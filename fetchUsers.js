const http = require('http');

const data = JSON.stringify({ email: 'admin@clinique-atlas.ma', password: 'Demo@2026LocalOnly!' });

const req = http.request('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'Content-Length': data.length }
}, res => {
  let body = '';
  res.on('data', d => body += d);
  res.on('end', () => {
    console.log("Login Response:", body);
    const parsed = JSON.parse(body);
    if (!parsed.data || !parsed.data.token) return;
    const token = parsed.data.token;
    const req2 = http.request('http://localhost:8080/api/user/findAllUsers', {
      method: 'GET',
      headers: { 'Authorization': 'Bearer ' + token }
    }, res2 => {
      let body2 = '';
      res2.on('data', d => body2 += d);
      res2.on('end', () => {
        console.log("Users Response:", JSON.stringify(JSON.parse(body2).data.users.slice(0, 5), null, 2));
      });
    });
    req2.end();
  });
});
req.write(data);
req.end();
