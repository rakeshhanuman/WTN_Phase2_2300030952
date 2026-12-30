import { useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, Link, Navigate, useNavigate } from 'react-router-dom';
import api from './api.js';
import CrudPage from './CrudPage.jsx';

function Login({ onLogin }) {
  const [error, setError] = useState('');
  const navigate = useNavigate();
  async function submit(e) {
    e.preventDefault();
    try {
      const { data } = await api.post('/auth/login', Object.fromEntries(new FormData(e.target)));
      sessionStorage.setItem('token', data.token);
      sessionStorage.setItem('role', data.role);
      onLogin(data.role);
      navigate('/');
    } catch { setError('Login failed'); }
  }
  return (
    <form onSubmit={submit}>
      <h2>Login</h2>
      <input name="username" placeholder="Username" required />
      <input name="password" type="password" placeholder="Password" required />
      <button>Login</button>
      <p className="error">{error}</p>
    </form>
  );
}

function Dashboard({ role }) {
  const [counts, setCounts] = useState({});
  const [notes, setNotes] = useState([]);
  useEffect(() => {
    for (const k of ['students', 'courses', 'marks']) {
      api.get(`/${k}`).then((r) => setCounts((c) => ({ ...c, [k]: r.data.length }))).catch(() => {});
    }
    api.get('/marks/notifications').then((r) => setNotes(r.data)).catch(() => {});
  }, []);
  return (
    <>
      <h2>Dashboard ({role})</h2>
      <p>Students: {counts.students ?? '-'} | Courses: {counts.courses ?? '-'} | Marks: {counts.marks ?? '-'}</p>
      <h3>Notifications</h3>
      <ul>{notes.map((n) => <li key={n.id}>{n.message}</li>)}</ul>
    </>
  );
}

export default function App() {
  const [role, setRole] = useState(sessionStorage.getItem('role'));
  const admin = role === 'ADMIN';
  const staff = admin || role === 'FACULTY';
  const guard = (page) => (role ? page : <Navigate to="/login" replace />);

  return (
    <BrowserRouter>
      {role && (
        <nav>
          <Link to="/">Dashboard</Link> | <Link to="/students">Students</Link> | <Link to="/courses">Courses</Link> | <Link to="/marks">Marks</Link>
          <button onClick={() => { sessionStorage.clear(); setRole(null); }}>Logout</button>
        </nav>
      )}
      <Routes>
        <Route path="/login" element={<Login onLogin={setRole} />} />
        <Route path="/" element={guard(<Dashboard role={role} />)} />
        <Route path="/students" element={guard(<CrudPage key="s" title="Student Registration" path="/students" canWrite={staff} canDelete={admin}
          fields={[{ name: 'studentName' }, { name: 'department' }, { name: 'email', type: 'email' }, { name: 'courseId', type: 'number' }]} />)} />
        <Route path="/courses" element={guard(<CrudPage key="c" title="Course Management" path="/courses" canWrite={admin} canDelete={admin}
          fields={[{ name: 'title' }, { name: 'instructor' }, { name: 'credits', type: 'number' }]} />)} />
        <Route path="/marks" element={guard(<CrudPage key="m" title="Marks Management" path="/marks" canWrite={staff} canDelete={staff}
          fields={[{ name: 'studentId', type: 'number' }, { name: 'courseId', type: 'number' }, { name: 'score', type: 'number' }]} />)} />
      </Routes>
    </BrowserRouter>
  );
}
