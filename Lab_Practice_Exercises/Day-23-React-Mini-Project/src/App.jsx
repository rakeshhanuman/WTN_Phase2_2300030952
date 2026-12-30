import { useEffect, useState } from 'react';
import axios from 'axios';

const api = axios.create({ baseURL: '/api/students' });
const empty = { studentName: '', department: '', email: '', marks: '' };

export default function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(empty);
  const [editId, setEditId] = useState(null);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function run(action) {
    setLoading(true); setError('');
    try {
      await action();
      setStudents((await api.get('')).data);
    } catch (e) {
      const detail = e.response?.data?.error;
      setError(detail ? JSON.stringify(detail) : e.message);
    } finally {
      setLoading(false);
    }
  }
  useEffect(() => { run(async () => {}); }, []);

  function submit(e) {
    e.preventDefault();
    const body = { ...form, marks: Number(form.marks) };
    run(async () => {
      if (editId) await api.put(`/${editId}`, body); else await api.post('', body);
      setForm(empty); setEditId(null);
    });
  }

  const shown = students.filter((s) => s.studentName.toLowerCase().includes(query.toLowerCase()));

  return (
    <>
      <h1>Student Management</h1>
      <form onSubmit={submit}>
        {Object.keys(empty).map((k) => (
          <input key={k} placeholder={k} type={k === 'marks' ? 'number' : k === 'email' ? 'email' : 'text'}
            value={form[k]} onChange={(e) => setForm({ ...form, [k]: e.target.value })} required />
        ))}
        <button>{editId ? 'Update' : 'Register'}</button>
      </form>
      <p>Total: {students.length} | Average marks: {students.length ? (students.reduce((t, s) => t + s.marks, 0) / students.length).toFixed(1) : '-'}</p>
      <input placeholder="Search by name" value={query} onChange={(e) => setQuery(e.target.value)} />
      {loading && <p>Loading...</p>}
      {error && <p className="error">{error}</p>}
      <table>
        <thead><tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
        <tbody>
          {shown.map((s) => (
            <tr key={s.studentId}>
              <td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
              <td>
                <button onClick={() => { setEditId(s.studentId); setForm({ studentName: s.studentName, department: s.department, email: s.email, marks: s.marks }); }}>Edit</button>
                <button onClick={() => run(() => api.delete(`/${s.studentId}`))}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
