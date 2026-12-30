import { useState } from 'react';

const empty = { name: '', roll: '', email: '', department: '', gender: '' };

export function validate(f) {
  const errors = {};
  if (!f.name.trim()) errors.name = 'Name is required';
  if (!/^[A-Z0-9]{6,12}$/i.test(f.roll)) errors.roll = 'Roll number: 6 to 12 letters or digits';
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.email)) errors.email = 'Enter a valid email';
  if (!f.department) errors.department = 'Choose a department';
  if (!f.gender) errors.gender = 'Choose a gender';
  return errors;
}

export default function ControlledForm({ onRegister }) {
  const [form, setForm] = useState(empty);
  const [errors, setErrors] = useState({});
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  function submit(e) {
    e.preventDefault();
    const found = validate(form);
    setErrors(found);
    if (Object.keys(found).length === 0) { onRegister(form); setForm(empty); }
  }
  const error = (k) => errors[k] && <span className="error">{errors[k]}</span>;

  return (
    <form onSubmit={submit} noValidate>
      <h2>Controlled form</h2>
      <div><input name="name" placeholder="Student name" value={form.name} onChange={change} />{error('name')}</div>
      <div><input name="roll" placeholder="Roll number" value={form.roll} onChange={change} />{error('roll')}</div>
      <div><input name="email" placeholder="Email" value={form.email} onChange={change} />{error('email')}</div>
      <div>
        <select name="department" value={form.department} onChange={change}>
          <option value="">Department</option><option>CSE</option><option>ECE</option><option>IT</option>
        </select>{error('department')}
      </div>
      <div>
        {['Female', 'Male', 'Other'].map((g) => (
          <label key={g}><input type="radio" name="gender" value={g} checked={form.gender === g} onChange={change} />{g}</label>
        ))}{error('gender')}
      </div>
      <button>Register</button>
    </form>
  );
}
