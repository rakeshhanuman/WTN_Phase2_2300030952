import http from 'node:http';

const students = [{ id: 1, name: 'Asha', department: 'CSE' }, { id: 2, name: 'Ravi', department: 'ECE' }];

http.createServer((req, res) => {
  const send = (code, body) => {
    res.writeHead(code, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify(body));
  };
  if (req.url === '/students') return send(200, students);
  const match = req.url.match(/^\/students\/(\d+)$/);
  const found = match && students.find((s) => s.id === Number(match[1]));
  return found ? send(200, found) : send(404, { error: 'Not found' });
}).listen(3000, () => console.log('http://localhost:3000/students'));
