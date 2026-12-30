import { useEffect, useState } from 'react';
import api from './api.js';
import { validate } from './validate.js';

export default function CrudPage({ title, path, fields, canWrite, canDelete }) {
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({});
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('Loading...');

  async function load() {
    try { setRows((await api.get(path)).data); setMessage(''); }
    catch (e) { setMessage(e.message); }
  }
  useEffect(() => { load(); }, [path]);

  async function save(e) {
    e.preventDefault();
    const found = validate(fields, form);
    setErrors(found);
    if (Object.keys(found).length) return;
    try {
      if (form.id) await api.put(`${path}/${form.id}`, form); else await api.post(path, form);
      setForm({}); load();
    } catch (err) { setMessage(err.message); }
  }
  async function remove(id) {
    try { await api.delete(`${path}/${id}`); load(); } catch (err) { setMessage(err.message); }
  }

  return (
    <>
      <h2>{title}</h2>
      {canWrite && (
        <form onSubmit={save} noValidate>
          {fields.map((f) => (
            <span key={f.name}>
              <input type={f.type || 'text'} placeholder={f.name} value={form[f.name] ?? ''}
                onChange={(e) => setForm({ ...form, [f.name]: e.target.value })} />
              <span className="error">{errors[f.name]}</span>
            </span>
          ))}
          <button>{form.id ? 'Update' : 'Add'}</button>
        </form>
      )}
      {message && <p className="error">{message}</p>}
      <table>
        <thead><tr><th>id</th>{fields.map((f) => <th key={f.name}>{f.name}</th>)}<th /></tr></thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.id}>
              <td>{r.id}</td>{fields.map((f) => <td key={f.name}>{r[f.name]}</td>)}
              <td>
                {canWrite && <button onClick={() => setForm(r)}>Edit</button>}
                {canDelete && <button onClick={() => remove(r.id)}>Delete</button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
